package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.LeitnerCardEntity
import com.example.data.model.AppScreen
import com.example.data.model.AppThemeStyle
import com.example.data.model.LeitnerOption
import com.example.data.model.SentenceSlide
import com.example.data.model.SlidePhase
import com.example.data.model.SlideSettings
import com.example.data.model.StudyMode
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.SentenceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LeitnerStats(
  val totalSentences: Int = 0,
  val removedCount: Int = 0,
  val dueNowCount: Int = 0,
  val activeReviewedCount: Int = 0,
  val boxCounts: Map<Int, Int> = emptyMap(),
)

data class StudyUiState(
  val isLoading: Boolean = true,
  val currentScreen: AppScreen = AppScreen.HOME,
  val studyMode: StudyMode = StudyMode.SLIDESHOW,
  val currentSlide: SentenceSlide? = null,
  val currentCardEntity: LeitnerCardEntity? = null,
  val currentPositionInDeck: Int = 0,
  val activeDeckSize: Int = 0,
  val slidePhase: SlidePhase = SlidePhase.ENGLISH,
  val phaseRemainingSec: Int = 10,
  val phaseTotalSec: Int = 10,
  val isSlideshowPaused: Boolean = false,
  val showSlideshowOverlayControls: Boolean = false,
  val isReviewTranslationVisible: Boolean = true,
  val settings: SlideSettings = SlideSettings(),
  val categories: List<Pair<String, String>> = emptyList(),
  val stats: LeitnerStats = LeitnerStats(),
  val removedFromLeitner: List<SentenceSlide> = emptyList(),
  val allSentences: List<SentenceSlide> = emptyList(),
)

class StudyViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: SentenceRepository
  private val _uiState = MutableStateFlow(StudyUiState())
  val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 6)
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  private var allSentences: List<SentenceSlide> = emptyList()
  private var activeDeck: List<SentenceSlide> = emptyList()
  private var currentDeckIndex: Int = 0
  private var latestCardsMap: Map<Int, LeitnerCardEntity> = emptyMap()
  private var latestSettings: SlideSettings = SlideSettings()
  private var timerJob: Job? = null
  private var overlayHideJob: Job? = null
  private var initializedIndexFromSettings = false

  init {
    val db = AppDatabase.getInstance(application)
    val prefs = SettingsDataStore(application)
    repository = SentenceRepository(application, db.sentenceDao(), db.leitnerDao(), prefs)

    viewModelScope.launch {
      repository.ensureSeededFromAssets()
      combine(
          repository.sentencesFlow,
          repository.leitnerCardsFlow,
          repository.settingsFlow,
        ) { sentences, cards, settings ->
          Triple(sentences, cards, settings)
        }
        .collect { (sentences, cards, settings) ->
          allSentences = sentences
          latestCardsMap = cards.associateBy { it.sentenceId }
          val previousCategory = latestSettings.selectedCategoryEn
          latestSettings = settings

          val categories =
            sentences.distinctBy { it.categoryEn }.map { it.categoryEn to it.categoryFa }

          _uiState.update { it.copy(categories = categories, allSentences = sentences) }

          val preserveId =
            if (!initializedIndexFromSettings) {
              initializedIndexFromSettings = true
              settings.lastSentenceId.takeIf { it > 0 }
            } else if (previousCategory != settings.selectedCategoryEn) {
              null
            } else {
              _uiState.value.currentSlide?.id
            }

          rebuildDeck(preserveSentenceId = preserveId)
        }
    }
  }

  private fun rebuildDeck(preserveSentenceId: Int?) {
    val now = System.currentTimeMillis()
    val filtered =
      if (latestSettings.selectedCategoryEn == SlideSettings.ALL_CATEGORIES) {
        allSentences
      } else {
        allSentences.filter { it.categoryEn == latestSettings.selectedCategoryEn }
      }

    val removedIds =
      latestCardsMap.values.filter { it.isRemoved }.map { it.sentenceId }.toSet()

    val removedSentences = allSentences.filter { it.id in removedIds }
    val available = filtered.filter { it.id !in removedIds }

    activeDeck =
      if (_uiState.value.studyMode == StudyMode.REVIEW) {
        val due =
          available.filter { slide ->
            val card = latestCardsMap[slide.id]
            card != null && card.nextReviewAtMillis <= now
          }
        val unseen = available.filter { latestCardsMap[it.id] == null }
        val scheduledLater =
          available
            .filter { slide ->
              val card = latestCardsMap[slide.id]
              card != null && card.nextReviewAtMillis > now
            }
            .sortedBy { latestCardsMap[it.id]?.nextReviewAtMillis ?: Long.MAX_VALUE }
        due + unseen + scheduledLater
      } else {
        available
      }

    currentDeckIndex =
      if (activeDeck.isEmpty()) {
        0
      } else if (preserveSentenceId != null) {
        val idx = activeDeck.indexOfFirst { it.id == preserveSentenceId }
        if (idx >= 0) idx else currentDeckIndex.coerceIn(0, activeDeck.lastIndex)
      } else {
        currentDeckIndex.coerceIn(0, activeDeck.lastIndex)
      }

    val boxCounts =
      LeitnerOption.entries.associate { option ->
        option.boxLevel to latestCardsMap.values.count { it.boxLevel == option.boxLevel }
      }

    val dueNowCount =
      allSentences.count { slide ->
        val card = latestCardsMap[slide.id]
        card != null && !card.isRemoved && card.nextReviewAtMillis <= now
      }
    val activeReviewedCount =
      latestCardsMap.values.count { !it.isRemoved && it.reviewCount > 0 }

    val current = activeDeck.getOrNull(currentDeckIndex)

    _uiState.update { state ->
      state.copy(
        isLoading = false,
        currentSlide = current,
        currentCardEntity = current?.let { latestCardsMap[it.id] },
        currentPositionInDeck = if (activeDeck.isEmpty()) 0 else currentDeckIndex + 1,
        activeDeckSize = activeDeck.size,
        settings = latestSettings,
        removedFromLeitner = removedSentences,
        stats =
          LeitnerStats(
            totalSentences = allSentences.size,
            removedCount = removedIds.size,
            dueNowCount = dueNowCount,
            activeReviewedCount = activeReviewedCount,
            boxCounts = boxCounts,
          ),
      )
    }
  }

  fun openHome() {
    timerJob?.cancel()
    timerJob = null
    overlayHideJob?.cancel()
    _uiState.update {
      it.copy(
        currentScreen = AppScreen.HOME,
        showSlideshowOverlayControls = false,
      )
    }
  }

  fun openStudy(mode: StudyMode) {
    val currentId = _uiState.value.currentSlide?.id
    _uiState.update {
      it.copy(
        currentScreen = AppScreen.STUDY,
        studyMode = mode,
        isSlideshowPaused = false,
        showSlideshowOverlayControls = false,
        isReviewTranslationVisible = true,
      )
    }
    rebuildDeck(preserveSentenceId = currentId)
    if (mode == StudyMode.SLIDESHOW && activeDeck.isNotEmpty()) {
      startSlidePhase(SlidePhase.ENGLISH)
    } else {
      timerJob?.cancel()
      timerJob = null
    }
  }

  fun openTxtPromptScreen() {
    timerJob?.cancel()
    timerJob = null
    _uiState.update { it.copy(currentScreen = AppScreen.TXT_PROMPT) }
  }

  fun setStudyMode(mode: StudyMode) {
    if (_uiState.value.studyMode == mode) return
    val currentId = _uiState.value.currentSlide?.id
    _uiState.update {
      it.copy(
        studyMode = mode,
        isSlideshowPaused = false,
        showSlideshowOverlayControls = false,
        isReviewTranslationVisible = true,
      )
    }
    rebuildDeck(preserveSentenceId = currentId)
    if (mode == StudyMode.SLIDESHOW && activeDeck.isNotEmpty()) {
      startSlidePhase(SlidePhase.ENGLISH)
    } else {
      timerJob?.cancel()
      timerJob = null
    }
  }

  fun onSlideshowSurfaceTap() {
    if (_uiState.value.studyMode != StudyMode.SLIDESHOW) return
    val currentlyVisible = _uiState.value.showSlideshowOverlayControls
    _uiState.update { it.copy(showSlideshowOverlayControls = !currentlyVisible) }
    overlayHideJob?.cancel()
    if (!currentlyVisible) {
      overlayHideJob =
        viewModelScope.launch {
          delay(3500L)
          _uiState.update { it.copy(showSlideshowOverlayControls = false) }
        }
    }
  }

  fun togglePlayPause() {
    val newPaused = !_uiState.value.isSlideshowPaused
    _uiState.update { it.copy(isSlideshowPaused = newPaused) }
    if (!newPaused && _uiState.value.studyMode == StudyMode.SLIDESHOW) {
      resumeOrTickTimer()
    } else {
      timerJob?.cancel()
      timerJob = null
    }
  }

  fun toggleReviewTranslationVisibility() {
    _uiState.update { it.copy(isReviewTranslationVisible = !it.isReviewTranslationVisible) }
  }

  fun revealPersianNowInSlideshow() {
    if (_uiState.value.studyMode != StudyMode.SLIDESHOW) return
    if (_uiState.value.slidePhase != SlidePhase.PERSIAN) {
      startSlidePhase(SlidePhase.PERSIAN)
    }
  }

  fun nextSlide() {
    if (activeDeck.isEmpty()) return
    currentDeckIndex = (currentDeckIndex + 1) % activeDeck.size
    updateCurrentSlide()
    if (_uiState.value.studyMode == StudyMode.SLIDESHOW) {
      startSlidePhase(SlidePhase.ENGLISH)
    }
  }

  fun previousSlide() {
    if (activeDeck.isEmpty()) return
    currentDeckIndex = if (currentDeckIndex - 1 < 0) activeDeck.lastIndex else currentDeckIndex - 1
    updateCurrentSlide()
    if (_uiState.value.studyMode == StudyMode.SLIDESHOW) {
      startSlidePhase(SlidePhase.ENGLISH)
    }
  }

  fun jumpToSentenceNumber(number: Int) {
    val targetIdx = activeDeck.indexOfFirst { it.displayNumber == number }
    val fallbackIdx = if (targetIdx >= 0) targetIdx else (number - 1).takeIf { it in activeDeck.indices } ?: -1
    if (fallbackIdx >= 0) {
      currentDeckIndex = fallbackIdx
      updateCurrentSlide()
      if (_uiState.value.studyMode == StudyMode.SLIDESHOW) {
        startSlidePhase(SlidePhase.ENGLISH)
      }
      _snackbarEvents.tryEmit("رفتن به جمله شماره $number")
    } else {
      _snackbarEvents.tryEmit("جمله شماره $number در فهرست فعال یافت نشد")
    }
  }

  fun onLeitnerSelect(option: LeitnerOption) {
    val slide = _uiState.value.currentSlide ?: return
    val now = System.currentTimeMillis()
    viewModelScope.launch {
      val nextIdAfterChoice =
        if (activeDeck.size > 1) {
          activeDeck[(currentDeckIndex + 1) % activeDeck.size].id
        } else {
          null
        }
      repository.recordLeitnerChoice(slide.id, option, now)
      val msg =
        if (option.removesCard) {
          "جمله #${slide.displayNumber} در جعبه ۳۰ روز تمام شد و از مرور کنار گذاشته شد"
        } else {
          "جمله #${slide.displayNumber}: ${option.labelFa} (${option.intervalLabelFa})"
        }
      _snackbarEvents.tryEmit(msg)
      if (nextIdAfterChoice != null && !option.removesCard) {
        val nextIdx = activeDeck.indexOfFirst { it.id == nextIdAfterChoice }
        if (nextIdx >= 0) {
          currentDeckIndex = nextIdx
          updateCurrentSlide()
        }
      }
    }
  }

  fun permanentlyDeleteCurrentSlide() {
    val slide = _uiState.value.currentSlide ?: return
    permanentlyDeleteSentence(slide)
  }

  fun permanentlyDeleteSentence(slide: SentenceSlide) {
    viewModelScope.launch {
      repository.permanentlyDeleteSentence(slide.id)
      _snackbarEvents.tryEmit("جمله #${slide.displayNumber} برای همیشه حذف شد")
    }
  }

  fun restoreRemovedSentence(sentenceId: Int) {
    viewModelScope.launch {
      repository.restoreSentenceFromLeitner(sentenceId)
      _snackbarEvents.tryEmit("جمله به چرخه مرور بازگردانده شد")
    }
  }

  fun resetAllLeitner() {
    viewModelScope.launch {
      repository.resetAllLeitner()
      _snackbarEvents.tryEmit("تمام پیشرفت جعبه لایتنر بازنشانی شد")
    }
  }

  fun importTxtFromUri(uri: Uri, replaceExisting: Boolean) {
    viewModelScope.launch {
      val result = repository.importTxtFromUri(uri, replaceExisting)
      if (result.importedCount > 0) {
        currentDeckIndex = 0
        _snackbarEvents.tryEmit(
          "${result.importedCount} جمله از فایل «${result.fileName}» با موفقیت وارد شد"
        )
      } else {
        _snackbarEvents.tryEmit(
          "جمله‌ای در فایل یافت نشد. فرمت جملات را مطابق راهنما بررسی کنید."
        )
      }
    }
  }

  fun importRawText(rawText: String, sourceName: String, replaceExisting: Boolean) {
    viewModelScope.launch {
      val count = repository.importRawText(rawText, sourceName, replaceExisting)
      if (count > 0) {
        currentDeckIndex = 0
        _snackbarEvents.tryEmit("$count جمله جدید با موفقیت در برنامه ذخیره شد")
      } else {
        _snackbarEvents.tryEmit("متن وارد شده معتبر نبود. یک خط انگلیسی و خط بعدی فارسی بنویسید.")
      }
    }
  }

  fun exportCurrentSentencesToUri(uri: Uri) {
    viewModelScope.launch {
      val ok = repository.exportTxtToUri(uri, allSentences)
      _snackbarEvents.tryEmit(
        if (ok) "فایل جملات با فرمت TXT ذخیره شد" else "خطا در ذخیره فایل TXT"
      )
    }
  }

  fun exportTemplateToUri(uri: Uri, content: String) {
    viewModelScope.launch {
      val ok = repository.writeRawTxtToUri(uri, content)
      _snackbarEvents.tryEmit(
        if (ok) "فایل نمونه TXT با موفقیت ذخیره شد" else "خطا در ذخیره فایل نمونه"
      )
    }
  }

  fun resetToBundledSentences() {
    viewModelScope.launch {
      val count = repository.resetToBundledSentences()
      currentDeckIndex = 0
      _snackbarEvents.tryEmit("$count جمله پیش‌فرض مهندسی کامپیوتر بازگردانی شد")
    }
  }

  fun updateTimers(englishSec: Int, gapSec: Int, persianSec: Int) {
    viewModelScope.launch {
      repository.updateTimers(englishSec, gapSec, persianSec)
      _snackbarEvents.tryEmit("زمان‌بندی اسلایدها ذخیره شد")
      if (_uiState.value.currentScreen == AppScreen.STUDY && _uiState.value.studyMode == StudyMode.SLIDESHOW) {
        startSlidePhase(SlidePhase.ENGLISH)
      }
    }
  }

  fun updateCategory(categoryEn: String) {
    viewModelScope.launch { repository.updateCategory(categoryEn) }
  }

  fun updateTheme(themeStyle: AppThemeStyle) {
    viewModelScope.launch { repository.updateTheme(themeStyle) }
  }

  fun updateFontSize(sizeSp: Int) {
    viewModelScope.launch { repository.updateFontSize(sizeSp) }
  }

  fun updateEnglishFontColor(colorHex: Long) {
    viewModelScope.launch { repository.updateEnglishFontColor(colorHex) }
  }

  fun updatePersianFontColor(colorHex: Long) {
    viewModelScope.launch { repository.updatePersianFontColor(colorHex) }
  }

  fun updateUseSlideBackdropArt(useArt: Boolean) {
    viewModelScope.launch { repository.updateUseSlideBackdropArt(useArt) }
  }

  private fun updateCurrentSlide() {
    val current = activeDeck.getOrNull(currentDeckIndex)
    _uiState.update {
      it.copy(
        currentSlide = current,
        currentCardEntity = current?.let { slide -> latestCardsMap[slide.id] },
        currentPositionInDeck = if (activeDeck.isEmpty()) 0 else currentDeckIndex + 1,
        activeDeckSize = activeDeck.size,
      )
    }
    if (current != null) {
      viewModelScope.launch { repository.updateLastSentenceId(current.id) }
    }
  }

  private fun startSlidePhase(phase: SlidePhase) {
    val totalSec =
      when (phase) {
        SlidePhase.ENGLISH -> latestSettings.englishDurationSec
        SlidePhase.GAP -> latestSettings.gapDurationSec
        SlidePhase.PERSIAN -> latestSettings.persianDurationSec
      }
    _uiState.update {
      it.copy(
        slidePhase = phase,
        phaseRemainingSec = totalSec,
        phaseTotalSec = totalSec,
      )
    }
    if (!_uiState.value.isSlideshowPaused) {
      resumeOrTickTimer()
    }
  }

  private fun resumeOrTickTimer() {
    timerJob?.cancel()
    timerJob =
      viewModelScope.launch {
        while (true) {
          delay(1000L)
          val state = _uiState.value
          if (
            state.currentScreen != AppScreen.STUDY ||
            state.studyMode != StudyMode.SLIDESHOW ||
            state.isSlideshowPaused ||
            activeDeck.isEmpty()
          ) {
            break
          }
          val nextRemaining = state.phaseRemainingSec - 1
          if (nextRemaining > 0) {
            _uiState.update { it.copy(phaseRemainingSec = nextRemaining) }
          } else {
            when (state.slidePhase) {
              SlidePhase.ENGLISH -> startSlidePhase(SlidePhase.GAP)
              SlidePhase.GAP -> startSlidePhase(SlidePhase.PERSIAN)
              SlidePhase.PERSIAN -> {
                currentDeckIndex = (currentDeckIndex + 1) % activeDeck.size
                updateCurrentSlide()
                startSlidePhase(SlidePhase.ENGLISH)
              }
            }
            break
          }
        }
      }
  }

  override fun onCleared() {
    timerJob?.cancel()
    overlayHideJob?.cancel()
    super.onCleared()
  }
}
