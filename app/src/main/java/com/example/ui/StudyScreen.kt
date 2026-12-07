package com.example.ui

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StudyMode
import com.example.ui.components.EnglishSentenceCard
import com.example.ui.components.OpenBookDividerBadge
import com.example.ui.components.PersianTranslationCard
import com.example.ui.components.ReviewControlsSection
import com.example.ui.components.SlideBackdrop
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.NavPrevRed
import com.example.ui.theme.VazirmatnFontFamily

@Composable
fun StudyScreen(
  uiState: StudyUiState,
  onBackHome: () -> Unit,
  onSelectMode: (StudyMode) -> Unit,
  onSlideshowSurfaceTap: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onToggleReviewTranslation: () -> Unit,
  onRevealNowInSlideshow: () -> Unit,
  onLeitnerSelect: (com.example.data.model.LeitnerOption) -> Unit,
  onDeleteCurrentSlide: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenStats: () -> Unit,
  onResetLeitner: () -> Unit,
) {
  BackHandler { onBackHome() }

  val palette = LocalAppPalette.current
  val configuration = LocalConfiguration.current
  var showDeleteConfirm by remember { mutableStateOf(false) }

  val englishColor = Color(uiState.settings.englishFontColorHex)
  val persianColor = Color(uiState.settings.persianFontColorHex)
  val isSlideshow = uiState.studyMode == StudyMode.SLIDESHOW

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isLandscape =
      configuration.orientation == Configuration.ORIENTATION_LANDSCAPE || maxWidth > maxHeight

    // Orientation-aware slide backdrop (02 landscape / 03 portrait)
    SlideBackdrop(
      isLandscape = isLandscape,
      useArtwork = uiState.settings.useSlideBackdropArt,
    )

    val rootTapModifier =
      if (isSlideshow) {
        Modifier.clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onSlideshowSurfaceTap,
        )
      } else {
        Modifier
      }

    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .then(rootTapModifier)
          .statusBarsPadding()
          .navigationBarsPadding()
          .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // In Slideshow mode, ALL options/buttons are completely hidden!
        if (!isSlideshow) {
          ReviewTopBar(
            positionInDeck = uiState.currentPositionInDeck,
            deckSize = uiState.activeDeckSize,
            canDelete = uiState.currentSlide != null,
            compact = isLandscape,
            onBackHome = onBackHome,
            onSwitchToSlideshow = { onSelectMode(StudyMode.SLIDESHOW) },
            onDeleteCurrent = { showDeleteConfirm = true },
            onOpenStats = onOpenStats,
            onOpenSettings = onOpenSettings,
          )
        }

        val slide = uiState.currentSlide
        if (slide == null) {
          EmptyDeckState(
            onResetLeitner = onResetLeitner,
            onBackHome = onBackHome,
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
        } else {
          if (!isLandscape) {
            // PORTRAIT SLIDE LAYOUT (03 style)
            Column(
              modifier =
                Modifier
                  .weight(1f)
                  .fillMaxWidth()
                  .padding(
                    horizontal = 16.dp,
                    vertical = if (isSlideshow) 28.dp else 8.dp,
                  ),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              EnglishSentenceCard(
                slide = slide,
                cardEntity = uiState.currentCardEntity,
                fontSizeSp = uiState.settings.fontSizeSp,
                fontColor = englishColor,
                showReviewCount = !isSlideshow,
                compact = false,
                modifier = Modifier.weight(1f).fillMaxWidth(),
              )

              Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                OpenBookDividerBadge()
              }

              PersianTranslationCard(
                slide = slide,
                studyMode = uiState.studyMode,
                slidePhase = uiState.slidePhase,
                phaseRemainingSec = uiState.phaseRemainingSec,
                phaseTotalSec = uiState.phaseTotalSec,
                isReviewTranslationVisible = uiState.isReviewTranslationVisible,
                fontSizeSp = uiState.settings.fontSizeSp,
                fontColor = persianColor,
                onToggleReviewTranslation = onToggleReviewTranslation,
                onRevealNowInSlideshow = onRevealNowInSlideshow,
                compact = false,
                modifier = Modifier.weight(1f).fillMaxWidth(),
              )
            }
          } else {
            // LANDSCAPE SLIDE LAYOUT (02 style - automatic rotation switch!)
            Row(
              modifier =
                Modifier
                  .weight(1f)
                  .fillMaxWidth()
                  .padding(
                    horizontal = if (isSlideshow) 24.dp else 14.dp,
                    vertical = if (isSlideshow) 20.dp else 6.dp,
                  ),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                  modifier = Modifier.fillMaxSize(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  EnglishSentenceCard(
                    slide = slide,
                    cardEntity = uiState.currentCardEntity,
                    fontSizeSp = uiState.settings.fontSizeSp,
                    fontColor = englishColor,
                    showReviewCount = !isSlideshow,
                    compact = true,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                  )
                  OpenBookDividerBadge()
                  PersianTranslationCard(
                    slide = slide,
                    studyMode = uiState.studyMode,
                    slidePhase = uiState.slidePhase,
                    phaseRemainingSec = uiState.phaseRemainingSec,
                    phaseTotalSec = uiState.phaseTotalSec,
                    isReviewTranslationVisible = uiState.isReviewTranslationVisible,
                    fontSizeSp = uiState.settings.fontSizeSp,
                    fontColor = persianColor,
                    onToggleReviewTranslation = onToggleReviewTranslation,
                    onRevealNowInSlideshow = onRevealNowInSlideshow,
                    compact = true,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                  )
                }
              }
            }
          }
        }

        // Leitner & Navigation controls ONLY shown in Review Mode
        ReviewControlsSection(
          visible = !isSlideshow && uiState.currentSlide != null,
          onNext = onNext,
          onPrevious = onPrevious,
          onSelectLeitner = onLeitnerSelect,
          compactLandscape = isLandscape,
        )
      }

      // Ephemeral floating overlay in Slideshow mode ONLY when user taps the screen
      AnimatedVisibility(
        visible = isSlideshow && uiState.showSlideshowOverlayControls,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp),
      ) {
        SlideshowFloatingBar(
          isPaused = uiState.isSlideshowPaused,
          position = uiState.currentPositionInDeck,
          total = uiState.activeDeckSize,
          onBackHome = onBackHome,
          onPrevious = onPrevious,
          onTogglePlayPause = onTogglePlayPause,
          onNext = onNext,
          onSwitchToReview = { onSelectMode(StudyMode.REVIEW) },
          onOpenSettings = onOpenSettings,
        )
      }
    }
  }

  if (showDeleteConfirm && uiState.currentSlide != null) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      title = {
        Text(
          text = "حذف دائمی جمله #${uiState.currentSlide.displayNumber}؟",
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Text(
          text = "این جمله برای همیشه از حافظه برنامه حذف خواهد شد و در مرورهای بعدی نمایش داده نمی‌شود.",
          fontFamily = VazirmatnFontFamily,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirm = false
            onDeleteCurrentSlide()
          },
          colors = ButtonDefaults.buttonColors(containerColor = NavPrevRed),
          modifier = Modifier.testTag("confirm_permanent_delete_button"),
        ) {
          Text("حذف دائمی", fontFamily = VazirmatnFontFamily)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) {
          Text("انصراف", fontFamily = VazirmatnFontFamily)
        }
      },
    )
  }
}

@Composable
private fun ReviewTopBar(
  positionInDeck: Int,
  deckSize: Int,
  canDelete: Boolean,
  compact: Boolean,
  onBackHome: () -> Unit,
  onSwitchToSlideshow: () -> Unit,
  onDeleteCurrent: () -> Unit,
  onOpenStats: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val palette = LocalAppPalette.current
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = if (compact) 2.dp else 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onBackHome,
          modifier = Modifier.size(48.dp).testTag("back_home_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_back_home),
            tint = palette.topBarText,
          )
        }
        Surface(
          onClick = onSwitchToSlideshow,
          color = palette.topBarContainer,
          shape = RoundedCornerShape(18.dp),
          modifier =
            Modifier
              .border(1.dp, palette.secondaryAccent.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
              .testTag("switch_to_slideshow_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = palette.secondaryAccent,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(R.string.mode_slideshow),
              color = palette.topBarText,
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
            )
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "$positionInDeck/$deckSize",
          color = palette.secondaryAccent,
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
        if (canDelete) {
          IconButton(
            onClick = onDeleteCurrent,
            modifier = Modifier.size(48.dp).testTag("delete_slide_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteForever,
              contentDescription = stringResource(R.string.cd_delete_slide),
              tint = Color(0xFFF87171),
            )
          }
        }
        IconButton(
          onClick = onOpenStats,
          modifier = Modifier.size(48.dp).testTag("stats_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.BarChart,
            contentDescription = stringResource(R.string.cd_stats),
            tint = palette.glowAccent,
          )
        }
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier.size(48.dp).testTag("settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = stringResource(R.string.cd_settings),
            tint = palette.secondaryAccent,
          )
        }
      }
    }
  }
}

@Composable
private fun SlideshowFloatingBar(
  isPaused: Boolean,
  position: Int,
  total: Int,
  onBackHome: () -> Unit,
  onPrevious: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onSwitchToReview: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val palette = LocalAppPalette.current
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Surface(
      color = palette.topBarContainer,
      shape = RoundedCornerShape(28.dp),
      shadowElevation = 8.dp,
      modifier =
        Modifier
          .padding(horizontal = 12.dp)
          .border(1.dp, palette.secondaryAccent.copy(alpha = 0.65f), RoundedCornerShape(28.dp)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBackHome,
          modifier = Modifier.size(48.dp).testTag("slideshow_back_home"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_back_home),
            tint = palette.topBarText,
          )
        }
        IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Rounded.SkipPrevious,
            contentDescription = stringResource(R.string.btn_previous),
            tint = palette.topBarText,
          )
        }
        IconButton(
          onClick = onTogglePlayPause,
          modifier = Modifier.size(48.dp).testTag("play_pause_button"),
        ) {
          Icon(
            imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
            contentDescription = stringResource(R.string.cd_play_pause),
            tint = palette.secondaryAccent,
          )
        }
        IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Rounded.SkipNext,
            contentDescription = stringResource(R.string.btn_next),
            tint = palette.topBarText,
          )
        }
        Text(
          text = "$position/$total",
          color = palette.topBarText,
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
        IconButton(
          onClick = onSwitchToReview,
          modifier = Modifier.size(48.dp).testTag("slideshow_to_review_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.School,
            contentDescription = stringResource(R.string.mode_review),
            tint = palette.glowAccent,
          )
        }
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier.size(48.dp).testTag("slideshow_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = stringResource(R.string.cd_settings),
            tint = palette.secondaryAccent,
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyDeckState(
  onResetLeitner: () -> Unit,
  onBackHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAppPalette.current
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Box(modifier = modifier.padding(24.dp), contentAlignment = Alignment.Center) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoStories,
          contentDescription = null,
          tint = palette.secondaryAccent,
          modifier = Modifier.size(56.dp),
        )
        Text(
          text = "جمله‌ای برای نمایش در این دسته باقی نمانده است!",
          color = palette.topBarText,
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp,
          textAlign = TextAlign.Center,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = onResetLeitner,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
          ) {
            Text("بازنشانی جعبه لایتنر", fontFamily = VazirmatnFontFamily)
          }
          Button(
            onClick = onBackHome,
            colors = ButtonDefaults.buttonColors(containerColor = palette.secondaryAccent, contentColor = Color(0xFF0A1633)),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
          ) {
            Text("صفحه اصلی", fontFamily = VazirmatnFontFamily)
          }
        }
      }
    }
  }
}
