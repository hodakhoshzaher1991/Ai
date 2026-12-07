package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.LeitnerCardEntity
import com.example.data.model.LeitnerOption
import com.example.data.model.SentenceSlide
import com.example.data.model.SlidePhase
import com.example.data.model.StudyMode
import com.example.ui.theme.DarkNavyText
import com.example.ui.theme.LeitnerBlue1
import com.example.ui.theme.LeitnerBlue2
import com.example.ui.theme.LeitnerGreen
import com.example.ui.theme.LeitnerOrange
import com.example.ui.theme.LeitnerRed
import com.example.ui.theme.LeitnerYellow
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.NavNextBlue
import com.example.ui.theme.NavPrevRed
import com.example.ui.theme.VazirmatnFontFamily

@Composable
fun EnglishSentenceCard(
  slide: SentenceSlide,
  cardEntity: LeitnerCardEntity?,
  fontSizeSp: Int,
  fontColor: Color,
  showReviewCount: Boolean,
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAppPalette.current
  val shape = RoundedCornerShape(22.dp)
  val effectiveFontSize = if (compact) (fontSizeSp - 1).coerceAtLeast(12) else fontSizeSp

  Box(
    modifier =
      modifier
        .shadow(10.dp, shape)
        .clip(shape)
        .background(palette.englishCardBg)
        .border(
          width = 2.5.dp,
          brush =
            Brush.linearGradient(
              listOf(
                palette.englishCardBorderStart,
                palette.englishCardBorderEnd,
                palette.englishCardBorderStart,
              )
            ),
          shape = shape,
        )
        .padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 16.dp)
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier = Modifier.fillMaxWidth().weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SentenceNumberBadge(number = slide.displayNumber)
          Box(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.CenterStart,
          ) {
            Text(
              text = "${slide.displayNumber}. ${slide.englishText}",
              color = fontColor,
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = effectiveFontSize.sp,
              lineHeight = (effectiveFontSize * 1.48f).sp,
              textAlign = TextAlign.Start,
            )
          }
        }
        if (showReviewCount && cardEntity != null && cardEntity.reviewCount > 0) {
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            Text(
              text = "مرور: ${cardEntity.reviewCount} بار",
              color = palette.sheetMutedText,
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 11.sp,
            )
          }
        }
      }
    }
  }
}

@Composable
fun PersianTranslationCard(
  slide: SentenceSlide,
  studyMode: StudyMode,
  slidePhase: SlidePhase,
  phaseRemainingSec: Int,
  phaseTotalSec: Int,
  isReviewTranslationVisible: Boolean,
  fontSizeSp: Int,
  fontColor: Color,
  onToggleReviewTranslation: () -> Unit,
  onRevealNowInSlideshow: () -> Unit,
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAppPalette.current
  val shape = RoundedCornerShape(22.dp)
  val effectiveFontSize = if (compact) (fontSizeSp - 1).coerceAtLeast(12) else fontSizeSp

  val showTranslation =
    when (studyMode) {
      StudyMode.SLIDESHOW -> slidePhase == SlidePhase.PERSIAN
      StudyMode.REVIEW -> isReviewTranslationVisible
    }

  Box(
    modifier =
      modifier
        .shadow(10.dp, shape)
        .clip(shape)
        .background(palette.persianCardBg)
        .border(
          width = 2.5.dp,
          brush =
            Brush.linearGradient(
              listOf(
                palette.persianCardBorderStart,
                palette.primaryAccent,
                palette.persianCardBorderEnd,
                palette.persianCardBorderStart,
              )
            ),
          shape = shape,
        )
        .clickable(
          onClick = {
            if (studyMode == StudyMode.REVIEW) {
              onToggleReviewTranslation()
            } else {
              onRevealNowInSlideshow()
            }
          }
        )
        .padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 16.dp)
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        if (studyMode == StudyMode.REVIEW) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = onToggleReviewTranslation,
              modifier = Modifier.size(48.dp).testTag("toggle_translation_button"),
            ) {
              Icon(
                imageVector =
                  if (isReviewTranslationVisible) Icons.Rounded.Visibility
                  else Icons.Rounded.VisibilityOff,
                contentDescription = stringResource(R.string.cd_reveal),
                tint = palette.primaryAccent,
              )
            }
          }
        }

        if (showTranslation) {
          Box(
            modifier =
              Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = slide.persianText,
              color = fontColor,
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = effectiveFontSize.sp,
              lineHeight = (effectiveFontSize * 1.55f).sp,
              textAlign = TextAlign.Center,
            )
          }
        } else {
          val progress =
            if (phaseTotalSec > 0) phaseRemainingSec.toFloat() / phaseTotalSec.toFloat() else 0f
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.HourglassBottom,
              contentDescription = null,
              tint = palette.primaryAccent,
              modifier = Modifier.size(28.dp),
            )
            val statusMessage =
              when {
                studyMode == StudyMode.REVIEW -> "برای مشاهده ترجمه فارسی لمس کنید"
                slidePhase == SlidePhase.ENGLISH ->
                  "در حال مطالعه جمله انگلیسی ($phaseRemainingSec ثانیه)"
                else -> "وقفه تفکر... نمایش ترجمه تا $phaseRemainingSec ثانیه دیگر"
              }
            Text(
              text = statusMessage,
              color = palette.sheetMutedText,
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 14.sp,
              textAlign = TextAlign.Center,
            )
            if (studyMode == StudyMode.SLIDESHOW) {
              LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(0.72f).height(6.dp).clip(RoundedCornerShape(4.dp)),
                color = if (slidePhase == SlidePhase.GAP) palette.secondaryAccent else palette.primaryAccent,
                trackColor = palette.sheetMutedText.copy(alpha = 0.22f),
              )
              Text(
                text = "برای نمایش فوری ترجمه لمس کنید",
                color = palette.primaryAccent,
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun ReviewControlsSection(
  visible: Boolean,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onSelectLeitner: (LeitnerOption) -> Unit,
  compactLandscape: Boolean = false,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(220)) + expandVertically(tween(220)),
    exit = fadeOut(tween(180)) + shrinkVertically(tween(180)),
    modifier = modifier,
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(
              horizontal = 12.dp,
              vertical = if (compactLandscape) 4.dp else 8.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(if (compactLandscape) 6.dp else 8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = NavNextBlue, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier =
              Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("next_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.btn_next),
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
            )
          }

          Button(
            onClick = onPrevious,
            colors = ButtonDefaults.buttonColors(containerColor = NavPrevRed, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier =
              Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("previous_button"),
          ) {
            Text(
              text = stringResource(R.string.btn_previous),
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LeitnerOption.entries.forEach { option ->
            val (bgColor, fgColor) = leitnerColors(option)
            Surface(
              onClick = { onSelectLeitner(option) },
              color = bgColor,
              contentColor = fgColor,
              shape = RoundedCornerShape(11.dp),
              shadowElevation = 3.dp,
              modifier =
                Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("leitner_btn_${option.name.lowercase()}"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 2.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Text(
                  text = option.labelFa,
                  fontFamily = VazirmatnFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 9.5.sp,
                  lineHeight = 12.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = option.intervalLabelFa,
                  fontFamily = VazirmatnFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 9.sp,
                  lineHeight = 11.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }
      }
    }
  }
}

fun leitnerColors(option: LeitnerOption): Pair<Color, Color> =
  when (option) {
    LeitnerOption.VERY_HARD -> LeitnerBlue1 to Color.White
    LeitnerOption.HARD -> LeitnerRed to Color.White
    LeitnerOption.MEDIUM -> LeitnerYellow to DarkNavyText
    LeitnerOption.EASY -> LeitnerGreen to Color.White
    LeitnerOption.VERY_EASY -> LeitnerBlue2 to Color.White
    LeitnerOption.DONE -> LeitnerOrange to Color.White
  }
