package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppThemeStyle
import com.example.data.model.FontColorPresets
import com.example.data.model.LeitnerOption
import com.example.data.model.SentenceSlide
import com.example.data.model.SlideSettings
import com.example.ui.LeitnerStats
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.NavPrevRed
import com.example.ui.theme.VazirmatnFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SlideSettingsBottomSheet(
  settings: SlideSettings,
  categories: List<Pair<String, String>>,
  onDismiss: () -> Unit,
  onSelectTheme: (AppThemeStyle) -> Unit,
  onFontSizeChange: (Int) -> Unit,
  onEnglishColorChange: (Long) -> Unit,
  onPersianColorChange: (Long) -> Unit,
  onUseSlideArtworkChange: (Boolean) -> Unit,
  onSaveTimers: (englishSec: Int, gapSec: Int, persianSec: Int) -> Unit,
  onSelectCategory: (String) -> Unit,
  onJumpToSentence: (Int) -> Unit,
) {
  val palette = LocalAppPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var englishSec by remember(settings.englishDurationSec) {
    mutableFloatStateOf(settings.englishDurationSec.toFloat())
  }
  var gapSec by remember(settings.gapDurationSec) {
    mutableFloatStateOf(settings.gapDurationSec.toFloat())
  }
  var persianSec by remember(settings.persianDurationSec) {
    mutableFloatStateOf(settings.persianDurationSec.toFloat())
  }
  var fontSizeSlider by remember(settings.fontSizeSp) {
    mutableFloatStateOf(settings.fontSizeSp.toFloat())
  }
  var jumpInput by remember { mutableStateOf("") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.sheetBg,
    contentColor = palette.sheetText,
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Palette,
            contentDescription = null,
            tint = palette.primaryAccent,
          )
          Text(
            text = stringResource(R.string.settings_title),
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = palette.sheetText,
          )
        }

        // Theme Selector
        Text(
          text = stringResource(R.string.settings_theme),
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          color = palette.sheetText,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          AppThemeStyle.entries.forEach { style ->
            val selected = settings.themeStyle == style
            FilterChip(
              selected = selected,
              onClick = { onSelectTheme(style) },
              label = {
                Text(
                  text = style.labelFa,
                  fontFamily = VazirmatnFontFamily,
                  fontSize = 12.sp,
                )
              },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = palette.primaryAccent,
                  selectedLabelColor = Color.White,
                ),
              modifier = Modifier.testTag("theme_chip_${style.id}"),
            )
          }
        }

        // Slide Artwork Background Toggle
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "استفاده از تصاویر پس‌زمینه اسلاید (افقی/عمودی)",
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              color = palette.sheetText,
            )
            Text(
              text = "در صورت غیرفعال‌سازی، پس‌زمینه ساده تم نمایش داده می‌شود",
              fontFamily = VazirmatnFontFamily,
              fontSize = 11.sp,
              color = palette.sheetMutedText,
            )
          }
          Switch(
            checked = settings.useSlideBackdropArt,
            onCheckedChange = onUseSlideArtworkChange,
            modifier = Modifier.testTag("toggle_slide_art_switch"),
          )
        }

        HorizontalDivider()

        // Font Size Slider
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.FormatSize,
              contentDescription = null,
              tint = palette.primaryAccent,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.settings_font_size),
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = palette.sheetText,
            )
          }
          Surface(
            color = palette.primaryAccent,
            contentColor = Color.White,
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(
              text = "${fontSizeSlider.roundToInt()} sp",
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
        Slider(
          value = fontSizeSlider,
          onValueChange = { fontSizeSlider = it },
          onValueChangeFinished = { onFontSizeChange(fontSizeSlider.roundToInt()) },
          valueRange =
            SlideSettings.MIN_FONT_SIZE_SP.toFloat()..SlideSettings.MAX_FONT_SIZE_SP.toFloat(),
          colors =
            SliderDefaults.colors(
              thumbColor = palette.primaryAccent,
              activeTrackColor = palette.primaryAccent,
            ),
          modifier = Modifier.testTag("slider_font_size"),
        )

        // Font Color Pickers
        FontColorRow(
          label = stringResource(R.string.settings_en_font_color),
          selectedHex = settings.englishFontColorHex,
          onSelectColor = onEnglishColorChange,
          tagPrefix = "en_color",
        )
        FontColorRow(
          label = stringResource(R.string.settings_fa_font_color),
          selectedHex = settings.persianFontColorHex,
          onSelectColor = onPersianColorChange,
          tagPrefix = "fa_color",
        )

        // Live Preview Box
        Surface(
          color = palette.englishCardBg,
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier
              .fillMaxWidth()
              .border(1.dp, palette.englishCardBorderStart, RoundedCornerShape(14.dp)),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = "1. Binary search runs in O(log n) time.",
                color = Color(settings.englishFontColorHex),
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSizeSlider.roundToInt().sp,
              )
            }
            Text(
              text = "جستجوی دودویی در زمان O(log n) اجرا می‌شود.",
              color = Color(settings.persianFontColorHex),
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = fontSizeSlider.roundToInt().sp,
            )
          }
        }

        HorizontalDivider()

        // Slide Timer Settings
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = null,
            tint = palette.primaryAccent,
          )
          Text(
            text = "تنظیم زمان‌بندی اسلایدها",
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = palette.sheetText,
          )
        }

        TimerSliderRow(
          label = stringResource(R.string.settings_english_duration),
          valueSec = englishSec.roundToInt(),
          minSec = SlideSettings.MIN_SENTENCE_SEC,
          maxSec = SlideSettings.MAX_SENTENCE_SEC,
          onValueChange = { englishSec = it },
          testTag = "slider_english_duration",
        )
        TimerSliderRow(
          label = stringResource(R.string.settings_gap_duration),
          valueSec = gapSec.roundToInt(),
          minSec = SlideSettings.MIN_GAP_SEC,
          maxSec = SlideSettings.MAX_GAP_SEC,
          onValueChange = { gapSec = it },
          testTag = "slider_gap_duration",
        )
        TimerSliderRow(
          label = stringResource(R.string.settings_persian_duration),
          valueSec = persianSec.roundToInt(),
          minSec = SlideSettings.MIN_SENTENCE_SEC,
          maxSec = SlideSettings.MAX_SENTENCE_SEC,
          onValueChange = { persianSec = it },
          testTag = "slider_persian_duration",
        )

        Button(
          onClick = {
            onSaveTimers(
              englishSec.roundToInt(),
              gapSec.roundToInt(),
              persianSec.roundToInt(),
            )
          },
          colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("save_timers_button"),
        ) {
          Text("ذخیره زمان‌بندی اسلاید", fontFamily = VazirmatnFontFamily, fontWeight = FontWeight.Bold)
        }

        HorizontalDivider()

        // Jump to Number
        Text(
          text = stringResource(R.string.settings_jump_to),
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          color = palette.sheetText,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = jumpInput,
            onValueChange = { value -> jumpInput = value.filter { it.isDigit() } },
            placeholder = {
              Text("شماره جمله", fontFamily = VazirmatnFontFamily, fontSize = 13.sp)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f).testTag("jump_input"),
          )
          Button(
            onClick = {
              val target = jumpInput.toIntOrNull()
              if (target != null && target > 0) {
                onJumpToSentence(target)
                onDismiss()
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.secondaryAccent, contentColor = Color(0xFF0A1633)),
            modifier = Modifier.heightIn(min = 48.dp).testTag("jump_go_button"),
          ) {
            Text("برو", fontFamily = VazirmatnFontFamily, fontWeight = FontWeight.Bold)
          }
        }

        HorizontalDivider()

        // Category Filter
        Text(
          text = stringResource(R.string.settings_category_filter),
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          color = palette.sheetText,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          FilterChip(
            selected = settings.selectedCategoryEn == SlideSettings.ALL_CATEGORIES,
            onClick = { onSelectCategory(SlideSettings.ALL_CATEGORIES) },
            label = {
              Text("همه جملات", fontFamily = VazirmatnFontFamily, fontSize = 12.sp)
            },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = palette.primaryAccent,
                selectedLabelColor = Color.White,
              ),
          )
          categories.forEach { (catEn, catFa) ->
            FilterChip(
              selected = settings.selectedCategoryEn == catEn,
              onClick = { onSelectCategory(catEn) },
              label = {
                Text(catFa, fontFamily = VazirmatnFontFamily, fontSize = 12.sp)
              },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = palette.primaryAccent,
                  selectedLabelColor = Color.White,
                ),
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun FontColorRow(
  label: String,
  selectedHex: Long,
  onSelectColor: (Long) -> Unit,
  tagPrefix: String,
) {
  val palette = LocalAppPalette.current
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.FormatColorText,
        contentDescription = null,
        tint = palette.primaryAccent,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        color = palette.sheetText,
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FontColorPresets.all.forEachIndexed { idx, preset ->
        val isSelected = selectedHex == preset.colorHex
        Box(
          modifier =
            Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(Color(preset.colorHex))
              .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) palette.primaryAccent else Color.Gray.copy(alpha = 0.5f),
                shape = CircleShape,
              )
              .clickable { onSelectColor(preset.colorHex) }
              .testTag("${tagPrefix}_$idx"),
          contentAlignment = Alignment.Center,
        ) {
          if (isSelected) {
            val checkTint =
              if (preset.colorHex == 0xFFF8FAFC || preset.colorHex == 0xFFFDE68A || preset.colorHex == 0xFF67E8F9) {
                Color.Black
              } else {
                Color.White
              }
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = preset.nameFa,
              tint = checkTint,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TimerSliderRow(
  label: String,
  valueSec: Int,
  minSec: Int,
  maxSec: Int,
  onValueChange: (Float) -> Unit,
  testTag: String,
) {
  val palette = LocalAppPalette.current
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        color = palette.sheetText,
      )
      Surface(
        color = palette.primaryAccent,
        contentColor = Color.White,
        shape = RoundedCornerShape(10.dp),
      ) {
        Text(
          text = "$valueSec ثانیه",
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }
    Slider(
      value = valueSec.toFloat(),
      onValueChange = onValueChange,
      valueRange = minSec.toFloat()..maxSec.toFloat(),
      colors =
        SliderDefaults.colors(
          thumbColor = palette.primaryAccent,
          activeTrackColor = palette.primaryAccent,
        ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeitnerStatsBottomSheet(
  stats: LeitnerStats,
  removedFromLeitner: List<SentenceSlide>,
  allSentences: List<SentenceSlide>,
  onDismiss: () -> Unit,
  onRestoreSentence: (Int) -> Unit,
  onPermanentlyDeleteSentence: (SentenceSlide) -> Unit,
  onResetAllLeitner: () -> Unit,
  onExportTxt: () -> Unit,
  onResetBundledSentences: () -> Unit,
) {
  val palette = LocalAppPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTab by remember { mutableIntStateOf(0) }
  var searchQuery by remember { mutableStateOf("") }
  var showResetConfirm by remember { mutableStateOf(false) }
  var showRestoreBundledConfirm by remember { mutableStateOf(false) }
  var pendingDeleteSentence by remember { mutableStateOf<SentenceSlide?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.sheetBg,
    contentColor = palette.sheetText,
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(R.string.stats_title),
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = palette.sheetText,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StatPill("کل جملات", stats.totalSentences.toString(), palette.primaryAccent, Modifier.weight(1f))
          StatPill("سررسید مرور", stats.dueNowCount.toString(), palette.glowAccent, Modifier.weight(1f))
          StatPill("تکمیل‌شده", stats.removedCount.toString(), palette.secondaryAccent, Modifier.weight(1f))
        }

        TabRow(selectedTabIndex = selectedTab, containerColor = Color.Transparent) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            text = {
              Text("آمار لایتنر", fontFamily = VazirmatnFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            },
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = {
              Text("حذف دائمی / فهرست (${allSentences.size})", fontFamily = VazirmatnFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            },
          )
        }

        if (selectedTab == 0) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LeitnerOption.entries.forEach { option ->
              val (bg, _) = leitnerColors(option)
              val count = stats.boxCounts[option.boxLevel] ?: 0
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(bg))
                  Text(
                    text = "${option.labelFa} (${option.intervalLabelFa})",
                    fontFamily = VazirmatnFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                  )
                }
                Text(
                  text = "$count جمله",
                  fontFamily = VazirmatnFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                )
              }
            }
          }

          HorizontalDivider()

          Text(
            text = "جملات تکمیل‌شده (جعبه ۳۰ روز): ${removedFromLeitner.size}",
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
          )

          if (removedFromLeitner.isEmpty()) {
            Text(
              text = "هنوز جمله‌ای به مرحله تمام (۳۰ روز) نرسیده است.",
              fontFamily = VazirmatnFontFamily,
              fontSize = 12.sp,
              color = palette.sheetMutedText,
            )
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxWidth().heightIn(max = 170.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              items(removedFromLeitner, key = { it.id }) { slide ->
                Surface(
                  color = palette.persianCardBg,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = "#${slide.displayNumber} • ${slide.persianText}",
                        fontFamily = VazirmatnFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = slide.englishText,
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 11.sp,
                        color = palette.sheetMutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    TextButton(onClick = { onRestoreSentence(slide.id) }) {
                      Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = "بازگردانی",
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("بازگردانی", fontFamily = VazirmatnFontFamily, fontSize = 12.sp)
                    }
                  }
                }
              }
            }
          }

          OutlinedButton(
            onClick = { showResetConfirm = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NavPrevRed),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
          ) {
            Text(
              text = stringResource(R.string.settings_reset_leitner),
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.Bold,
            )
          }
        } else {
          // Tab 1: Manage sentences, Permanent Delete, Export TXT, Restore Bundled
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = {
              Text("جستجو در جملات...", fontFamily = VazirmatnFontFamily, fontSize = 13.sp)
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )

          val filteredSentences =
            remember(allSentences, searchQuery) {
              val q = searchQuery.trim()
              if (q.isEmpty()) allSentences
              else {
                allSentences.filter {
                  it.englishText.contains(q, ignoreCase = true) ||
                    it.persianText.contains(q) ||
                    it.displayNumber.toString() == q
                }
              }
            }

          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(filteredSentences, key = { it.id }) { slide ->
              Surface(
                color = palette.persianCardBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "${slide.displayNumber}. ${slide.englishText}",
                      fontFamily = VazirmatnFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 12.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = slide.persianText,
                      fontFamily = VazirmatnFontFamily,
                      fontSize = 11.sp,
                      color = palette.sheetMutedText,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  IconButton(
                    onClick = { pendingDeleteSentence = slide },
                    modifier = Modifier.size(48.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteForever,
                      contentDescription = stringResource(R.string.cd_delete_slide),
                      tint = NavPrevRed,
                    )
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onExportTxt,
              modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
              Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("خروجی TXT", fontFamily = VazirmatnFontFamily, fontSize = 12.sp)
            }
            OutlinedButton(
              onClick = { showRestoreBundledConfirm = true },
              modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
              Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("فایل پیش‌فرض", fontFamily = VazirmatnFontFamily, fontSize = 12.sp)
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      title = {
        Text("بازنشانی جعبه لایتنر؟", fontFamily = VazirmatnFontFamily, fontWeight = FontWeight.Bold)
      },
      text = {
        Text("تمام سوابق مرور لایتنر به حالت اولیه بازمی‌گردند.", fontFamily = VazirmatnFontFamily)
      },
      confirmButton = {
        Button(
          onClick = {
            showResetConfirm = false
            onResetAllLeitner()
          },
          colors = ButtonDefaults.buttonColors(containerColor = NavPrevRed),
        ) {
          Text("بازنشانی", fontFamily = VazirmatnFontFamily)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirm = false }) {
          Text("انصراف", fontFamily = VazirmatnFontFamily)
        }
      },
    )
  }

  if (showRestoreBundledConfirm) {
    AlertDialog(
      onDismissRequest = { showRestoreBundledConfirm = false },
      title = {
        Text("بازگردانی فایل پیش‌فرض؟", fontFamily = VazirmatnFontFamily, fontWeight = FontWeight.Bold)
      },
      text = {
        Text(
          "فهرست جملات مهندسی کامپیوتر پیش‌فرض جایگزین فهرست فعلی خواهد شد.",
          fontFamily = VazirmatnFontFamily,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showRestoreBundledConfirm = false
            onResetBundledSentences()
          },
        ) {
          Text("تایید", fontFamily = VazirmatnFontFamily)
        }
      },
      dismissButton = {
        TextButton(onClick = { showRestoreBundledConfirm = false }) {
          Text("انصراف", fontFamily = VazirmatnFontFamily)
        }
      },
    )
  }

  pendingDeleteSentence?.let { target ->
    AlertDialog(
      onDismissRequest = { pendingDeleteSentence = null },
      title = {
        Text(
          "حذف دائمی جمله #${target.displayNumber}؟",
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Text(
          "آیا مطمئن هستید که می‌خواهید این جمله را برای همیشه حذف کنید؟",
          fontFamily = VazirmatnFontFamily,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onPermanentlyDeleteSentence(target)
            pendingDeleteSentence = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = NavPrevRed),
        ) {
          Text("حذف دائمی", fontFamily = VazirmatnFontFamily)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteSentence = null }) {
          Text("انصراف", fontFamily = VazirmatnFontFamily)
        }
      },
    )
  }
}

@Composable
private fun StatPill(
  label: String,
  value: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAppPalette.current
  Surface(
    color = color.copy(alpha = 0.14f),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        color = color,
      )
      Text(
        text = label,
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        color = palette.sheetText,
        maxLines = 1,
      )
    }
  }
}
