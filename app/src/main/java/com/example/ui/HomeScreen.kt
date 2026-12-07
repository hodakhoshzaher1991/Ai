package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StudyMode
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.VazirmatnFontFamily

@Composable
fun HomeScreen(
  uiState: StudyUiState,
  onStartSlideshow: () -> Unit,
  onStartReview: () -> Unit,
  onPickTxtFile: (replaceExisting: Boolean) -> Unit,
  onOpenTxtPrompt: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenStats: () -> Unit,
) {
  val palette = LocalAppPalette.current
  var showImportModeDialog by remember { mutableStateOf(false) }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgMid, palette.bgBottom)))
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Cover Image Card (04)
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .shadow(14.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .border(
                  width = 2.dp,
                  brush = Brush.linearGradient(listOf(GoldDeep, GoldBright, palette.glowAccent)),
                  shape = RoundedCornerShape(26.dp),
                )
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_home_cover),
              contentDescription = stringResource(R.string.cd_cover_image),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxWidth().aspectRatio(16f / 10f),
            )
            Box(
              modifier =
                Modifier
                  .matchParentSize()
                  .background(
                    Brush.verticalGradient(
                      colors = listOf(Color.Transparent, Color(0xCC03123A))
                    )
                  )
            )
            Column(
              modifier =
                Modifier
                  .align(Alignment.BottomStart)
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 14.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = stringResource(R.string.app_name),
                color = Color.White,
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
              )
              Text(
                text = stringResource(R.string.home_subtitle),
                color = GoldBright,
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
              )
            }
          }

          // Quick Metrics Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            HomeMetricChip(
              label = "کل جملات",
              value = uiState.stats.totalSentences.toString(),
              modifier = Modifier.weight(1f),
            )
            HomeMetricChip(
              label = "سررسید مرور",
              value = uiState.stats.dueNowCount.toString(),
              modifier = Modifier.weight(1f),
            )
            HomeMetricChip(
              label = "تکمیل‌شده",
              value = uiState.stats.removedCount.toString(),
              modifier = Modifier.weight(1f),
            )
          }

          // Active File Info Pill
          Surface(
            color = palette.topBarContainer,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier
                .fillMaxWidth()
                .border(1.dp, palette.secondaryAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Description,
                contentDescription = null,
                tint = palette.secondaryAccent,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "فایل فعال: ${uiState.settings.activeFileName}",
                color = palette.topBarText,
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
            }
          }

          // Primary Study Actions
          Button(
            onClick = onStartSlideshow,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = palette.primaryAccent,
                contentColor = Color.White,
              ),
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            modifier =
              Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .testTag("home_start_slideshow_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.PlayCircleFilled,
              contentDescription = null,
              modifier = Modifier.size(26.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.btn_start_slideshow),
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
              )
              Text(
                text = "نمایش تمام‌صفحه بدون هیچ دکمه و منو (افقی و عمودی)",
                color = Color.White.copy(alpha = 0.85f),
                fontFamily = VazirmatnFontFamily,
                fontSize = 11.sp,
              )
            }
          }

          Button(
            onClick = onStartReview,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = palette.secondaryAccent,
                contentColor = Color(0xFF0A1633),
              ),
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            modifier =
              Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .testTag("home_start_review_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.School,
              contentDescription = null,
              modifier = Modifier.size(26.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.btn_start_review),
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
              )
              Text(
                text = "مرور دوزبانه با دکمه‌های لایتنر و امکان حذف دائمی",
                color = Color(0xFF0A1633).copy(alpha = 0.82f),
                fontFamily = VazirmatnFontFamily,
                fontSize = 11.sp,
              )
            }
          }

          // Secondary Action Grid
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HomeToolCard(
              title = stringResource(R.string.btn_import_txt),
              subtitle = "انتخاب از حافظه",
              icon = Icons.Rounded.UploadFile,
              onClick = { showImportModeDialog = true },
              testTag = "home_import_txt_button",
              modifier = Modifier.weight(1f),
            )
            HomeToolCard(
              title = stringResource(R.string.btn_txt_prompt),
              subtitle = "پرامپت و راهنمای TXT",
              icon = Icons.Rounded.AutoAwesome,
              onClick = onOpenTxtPrompt,
              testTag = "home_txt_prompt_button",
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HomeToolCard(
              title = stringResource(R.string.btn_settings),
              subtitle = "تم، اندازه و رنگ فونت",
              icon = Icons.Rounded.Palette,
              onClick = onOpenSettings,
              testTag = "home_settings_button",
              modifier = Modifier.weight(1f),
            )
            HomeToolCard(
              title = stringResource(R.string.btn_stats),
              subtitle = "آمار و حذف/بازگردانی",
              icon = Icons.Rounded.BarChart,
              onClick = onOpenStats,
              testTag = "home_stats_button",
              modifier = Modifier.weight(1f),
            )
          }

          Spacer(modifier = Modifier.height(8.dp))
        }
      }
    }
  }

  if (showImportModeDialog) {
    AlertDialog(
      onDismissRequest = { showImportModeDialog = false },
      title = {
        Text(
          text = "نحوه ورود فایل جملات (.txt)",
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Text(
          text = "می‌خواهید جملات فایل جدید جایگزین جملات فعلی شوند یا به انتهای فهرست فعلی اضافه گردند؟",
          fontFamily = VazirmatnFontFamily,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showImportModeDialog = false
            onPickTxtFile(true)
          },
          modifier = Modifier.testTag("import_replace_button"),
        ) {
          Text("جایگزینی جملات", fontFamily = VazirmatnFontFamily)
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = {
            showImportModeDialog = false
            onPickTxtFile(false)
          },
          modifier = Modifier.testTag("import_append_button"),
        ) {
          Text("افزودن به فهرست", fontFamily = VazirmatnFontFamily)
        }
      },
    )
  }
}

@Composable
private fun HomeMetricChip(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAppPalette.current
  Surface(
    color = palette.topBarContainer,
    shape = RoundedCornerShape(16.dp),
    modifier =
      modifier.border(1.dp, palette.glowAccent.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        color = palette.secondaryAccent,
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
      )
      Text(
        text = label,
        color = palette.topBarText.copy(alpha = 0.9f),
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun HomeToolCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAppPalette.current
  Surface(
    onClick = onClick,
    color = palette.englishCardBg,
    contentColor = palette.sheetText,
    shape = RoundedCornerShape(18.dp),
    shadowElevation = 4.dp,
    modifier =
      modifier
        .heightIn(min = 94.dp)
        .border(
          width = 1.5.dp,
          color = palette.englishCardBorderStart.copy(alpha = 0.55f),
          shape = RoundedCornerShape(18.dp),
        )
        .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = palette.primaryAccent,
        modifier = Modifier.size(24.dp),
      )
      Text(
        text = title,
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        color = palette.sheetMutedText,
        fontFamily = VazirmatnFontFamily,
        fontSize = 11.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
