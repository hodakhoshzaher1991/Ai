package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppThemeStyle
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.VazirmatnFontFamily

@Composable
fun SlideBackdrop(
  isLandscape: Boolean,
  useArtwork: Boolean,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAppPalette.current
  Box(modifier = modifier.fillMaxSize()) {
    if (useArtwork) {
      Image(
        painter =
          painterResource(
            id = if (isLandscape) R.drawable.img_slide_landscape else R.drawable.img_slide_portrait
          ),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      // Subtle theme harmonization tint when user chooses another theme
      when (palette.style) {
        AppThemeStyle.ROYAL_BLUE -> Unit
        AppThemeStyle.DARK_MIDNIGHT ->
          Box(modifier = Modifier.fillMaxSize().background(Color(0x99060A14)))
        AppThemeStyle.CLEAN_LIGHT ->
          Box(modifier = Modifier.fillMaxSize().background(Color(0xC8EAF1FF)))
        AppThemeStyle.EMERALD_TECH ->
          Box(modifier = Modifier.fillMaxSize().background(Color(0x99023A2E)))
      }
    } else {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
          brush = Brush.verticalGradient(listOf(palette.bgTop, palette.bgMid, palette.bgBottom))
        )
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(palette.glowAccent.copy(alpha = 0.25f), Color.Transparent),
              center = Offset(w * 0.85f, h * 0.14f),
              radius = w * 0.55f,
            ),
          center = Offset(w * 0.85f, h * 0.14f),
          radius = w * 0.55f,
        )
        val topWave =
          Path().apply {
            moveTo(0f, h * 0.12f)
            cubicTo(w * 0.35f, h * 0.07f, w * 0.65f, h * 0.16f, w, h * 0.10f)
          }
        drawPath(
          path = topWave,
          brush = Brush.horizontalGradient(listOf(palette.secondaryAccent, palette.glowAccent)),
          style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
        )
        val bottomWave =
          Path().apply {
            moveTo(0f, h * 0.90f)
            cubicTo(w * 0.32f, h * 0.85f, w * 0.68f, h * 0.95f, w, h * 0.89f)
          }
        drawPath(
          path = bottomWave,
          brush = Brush.horizontalGradient(listOf(palette.glowAccent, palette.secondaryAccent)),
          style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
        )
      }
    }
  }
}

@Composable
fun OpenBookDividerBadge(modifier: Modifier = Modifier) {
  val palette = LocalAppPalette.current
  Box(
    modifier =
      modifier
        .shadow(6.dp, RoundedCornerShape(50))
        .width(74.dp)
        .height(40.dp)
        .clip(RoundedCornerShape(50))
        .background(Brush.verticalGradient(listOf(palette.primaryAccent, palette.bgTop)))
        .border(
          width = 2.dp,
          brush =
            Brush.horizontalGradient(
              listOf(palette.englishCardBorderStart, palette.secondaryAccent, palette.englishCardBorderStart)
            ),
          shape = RoundedCornerShape(50),
        ),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.MenuBook,
      contentDescription = stringResource(R.string.cd_open_book),
      tint = Color.White,
      modifier = Modifier.size(22.dp),
    )
  }
}

@Composable
fun SentenceNumberBadge(
  number: Int,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAppPalette.current
  Box(
    modifier =
      modifier
        .shadow(4.dp, CircleShape)
        .size(44.dp)
        .clip(CircleShape)
        .background(Brush.verticalGradient(listOf(palette.primaryAccent, palette.bgMid, palette.bgTop)))
        .border(
          width = 2.dp,
          brush = Brush.linearGradient(listOf(palette.secondaryAccent, palette.englishCardBorderStart)),
          shape = CircleShape,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = "$number.",
      color = Color.White,
      fontFamily = VazirmatnFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = if (number >= 1000) 12.sp else if (number >= 100) 13.sp else 16.sp,
      maxLines = 1,
    )
  }
}
