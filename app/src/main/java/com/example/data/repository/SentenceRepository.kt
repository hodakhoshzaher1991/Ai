package com.example.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.LeitnerCardEntity
import com.example.data.local.LeitnerDao
import com.example.data.local.SentenceDao
import com.example.data.local.SentenceEntity
import com.example.data.model.AppThemeStyle
import com.example.data.model.LeitnerOption
import com.example.data.model.SentenceSlide
import com.example.data.model.SlideSettings
import com.example.data.parser.SentenceParser
import com.example.data.preferences.SettingsDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class TxtImportResult(
  val importedCount: Int,
  val fileName: String,
)

class SentenceRepository(
  private val context: Context,
  private val sentenceDao: SentenceDao,
  private val leitnerDao: LeitnerDao,
  private val settingsDataStore: SettingsDataStore,
) {
  val sentencesFlow: Flow<List<SentenceSlide>> =
    sentenceDao.observeAllSentences().map { entities ->
      entities.map { entity ->
        SentenceSlide(
          id = entity.id,
          displayNumber = entity.displayNumber,
          categoryEn = entity.categoryEn,
          categoryFa = entity.categoryFa,
          englishText = entity.englishText,
          persianText = entity.persianText,
          sourceName = entity.sourceName,
        )
      }
    }

  val leitnerCardsFlow: Flow<List<LeitnerCardEntity>> = leitnerDao.observeAllCards()
  val settingsFlow: Flow<SlideSettings> = settingsDataStore.settingsFlow

  suspend fun ensureSeededFromAssets() {
    withContext(Dispatchers.IO) {
      val alreadySeeded = settingsDataStore.hasInitialSeed()
      val count = sentenceDao.getCount()
      if (!alreadySeeded && count == 0) {
        seedBundledFileInternal()
        settingsDataStore.markInitialSeedDone()
      }
    }
  }

  suspend fun resetToBundledSentences(): Int =
    withContext(Dispatchers.IO) {
      leitnerDao.clearAll()
      val count = seedBundledFileInternal()
      settingsDataStore.updateCategory(SlideSettings.ALL_CATEGORIES)
      settingsDataStore.updateActiveFileName(SentenceSlide.DEFAULT_SOURCE)
      settingsDataStore.markInitialSeedDone()
      count
    }

  private suspend fun seedBundledFileInternal(): Int {
    val parsed =
      context.assets.open(SentenceSlide.DEFAULT_SOURCE).use { stream ->
        SentenceParser.parse(stream, SentenceSlide.DEFAULT_SOURCE)
      }
    val entities =
      parsed.map { slide ->
        SentenceEntity(
          displayNumber = slide.displayNumber,
          categoryEn = slide.categoryEn,
          categoryFa = slide.categoryFa,
          englishText = slide.englishText,
          persianText = slide.persianText,
          sourceName = SentenceSlide.DEFAULT_SOURCE,
        )
      }
    sentenceDao.replaceAll(entities)
    return entities.size
  }

  suspend fun importTxtFromUri(uri: Uri, replaceExisting: Boolean): TxtImportResult =
    withContext(Dispatchers.IO) {
      val fileName = resolveFileName(uri) ?: "imported_sentences.txt"
      val parsed =
        context.contentResolver.openInputStream(uri)?.use { stream ->
          SentenceParser.parse(stream, fileName)
        } ?: emptyList()

      if (parsed.isEmpty()) {
        return@withContext TxtImportResult(importedCount = 0, fileName = fileName)
      }

      val existingMaxNum =
        if (replaceExisting) 0 else sentenceDao.getCount()

      val entities =
        parsed.mapIndexed { idx, slide ->
          SentenceEntity(
            displayNumber = if (replaceExisting) slide.displayNumber else existingMaxNum + idx + 1,
            categoryEn = slide.categoryEn,
            categoryFa = slide.categoryFa,
            englishText = slide.englishText,
            persianText = slide.persianText,
            sourceName = fileName,
          )
        }

      if (replaceExisting) {
        leitnerDao.clearAll()
        sentenceDao.replaceAll(entities)
        settingsDataStore.updateCategory(SlideSettings.ALL_CATEGORIES)
        settingsDataStore.updateActiveFileName(fileName)
      } else {
        sentenceDao.insertAll(entities)
      }

      TxtImportResult(importedCount = entities.size, fileName = fileName)
    }

  suspend fun importRawText(
    rawText: String,
    sourceName: String,
    replaceExisting: Boolean,
  ): Int =
    withContext(Dispatchers.IO) {
      val parsed = SentenceParser.parse(rawText, sourceName)
      if (parsed.isEmpty()) return@withContext 0

      val existingMaxNum = if (replaceExisting) 0 else sentenceDao.getCount()
      val entities =
        parsed.mapIndexed { idx, slide ->
          SentenceEntity(
            displayNumber = if (replaceExisting) slide.displayNumber else existingMaxNum + idx + 1,
            categoryEn = slide.categoryEn,
            categoryFa = slide.categoryFa,
            englishText = slide.englishText,
            persianText = slide.persianText,
            sourceName = sourceName,
          )
        }

      if (replaceExisting) {
        leitnerDao.clearAll()
        sentenceDao.replaceAll(entities)
        settingsDataStore.updateCategory(SlideSettings.ALL_CATEGORIES)
        settingsDataStore.updateActiveFileName(sourceName)
      } else {
        sentenceDao.insertAll(entities)
      }
      entities.size
    }

  suspend fun exportTxtToUri(uri: Uri, slides: List<SentenceSlide>): Boolean =
    withContext(Dispatchers.IO) {
      val content = SentenceParser.formatAsTxt(slides)
      context.contentResolver.openOutputStream(uri)?.use { out ->
        out.write(content.toByteArray(Charsets.UTF_8))
        out.flush()
        true
      } ?: false
    }

  suspend fun writeRawTxtToUri(uri: Uri, content: String): Boolean =
    withContext(Dispatchers.IO) {
      context.contentResolver.openOutputStream(uri)?.use { out ->
        out.write(content.toByteArray(Charsets.UTF_8))
        out.flush()
        true
      } ?: false
    }

  suspend fun permanentlyDeleteSentence(sentenceId: Int) {
    withContext(Dispatchers.IO) {
      sentenceDao.deleteById(sentenceId)
      leitnerDao.deleteBySentenceId(sentenceId)
    }
  }

  suspend fun recordLeitnerChoice(sentenceId: Int, option: LeitnerOption, nowMillis: Long) {
    val existing = leitnerDao.getCard(sentenceId)
    val updated =
      LeitnerCardEntity(
        sentenceId = sentenceId,
        boxLevel = option.boxLevel,
        nextReviewAtMillis = nowMillis + option.intervalMillis,
        lastReviewedAtMillis = nowMillis,
        reviewCount = (existing?.reviewCount ?: 0) + 1,
        isRemoved = option.removesCard,
      )
    leitnerDao.upsertCard(updated)
  }

  suspend fun restoreSentenceFromLeitner(sentenceId: Int) {
    leitnerDao.restoreCard(sentenceId)
  }

  suspend fun resetAllLeitner() {
    leitnerDao.clearAll()
  }

  suspend fun updateTimers(englishSec: Int, gapSec: Int, persianSec: Int) {
    settingsDataStore.updateTimers(englishSec, gapSec, persianSec)
  }

  suspend fun updateCategory(categoryEn: String) {
    settingsDataStore.updateCategory(categoryEn)
  }

  suspend fun updateLastSentenceId(sentenceId: Int) {
    settingsDataStore.updateLastSentenceId(sentenceId)
  }

  suspend fun updateTheme(themeStyle: AppThemeStyle) {
    settingsDataStore.updateTheme(themeStyle)
  }

  suspend fun updateFontSize(sizeSp: Int) {
    settingsDataStore.updateFontSize(sizeSp)
  }

  suspend fun updateEnglishFontColor(colorHex: Long) {
    settingsDataStore.updateEnglishFontColor(colorHex)
  }

  suspend fun updatePersianFontColor(colorHex: Long) {
    settingsDataStore.updatePersianFontColor(colorHex)
  }

  suspend fun updateUseSlideBackdropArt(useArt: Boolean) {
    settingsDataStore.updateUseSlideBackdropArt(useArt)
  }

  private fun resolveFileName(uri: Uri): String? {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
      val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
      if (nameIndex >= 0 && cursor.moveToFirst()) {
        return cursor.getString(nameIndex)
      }
    }
    return uri.lastPathSegment
  }
}
