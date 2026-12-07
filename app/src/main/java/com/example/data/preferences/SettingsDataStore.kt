package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppThemeStyle
import com.example.data.model.SentenceSlide
import com.example.data.model.SlideSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ce_slide_settings")

class SettingsDataStore(private val context: Context) {
  private object Keys {
    val ENGLISH_DURATION_SEC = intPreferencesKey("english_duration_sec")
    val GAP_DURATION_SEC = intPreferencesKey("gap_duration_sec")
    val PERSIAN_DURATION_SEC = intPreferencesKey("persian_duration_sec")
    val SELECTED_CATEGORY_EN = stringPreferencesKey("selected_category_en")
    val LAST_SENTENCE_ID = intPreferencesKey("last_sentence_id")
    val THEME_STYLE = stringPreferencesKey("theme_style")
    val FONT_SIZE_SP = intPreferencesKey("font_size_sp")
    val ENGLISH_FONT_COLOR = longPreferencesKey("english_font_color")
    val PERSIAN_FONT_COLOR = longPreferencesKey("persian_font_color")
    val USE_SLIDE_BACKDROP_ART = booleanPreferencesKey("use_slide_backdrop_art")
    val ACTIVE_FILE_NAME = stringPreferencesKey("active_file_name")
    val HAS_INITIAL_SEED = booleanPreferencesKey("has_initial_seed")
  }

  val settingsFlow: Flow<SlideSettings> =
    context.dataStore.data.map { prefs ->
      SlideSettings(
        englishDurationSec =
          (prefs[Keys.ENGLISH_DURATION_SEC] ?: 10).coerceIn(
            SlideSettings.MIN_SENTENCE_SEC,
            SlideSettings.MAX_SENTENCE_SEC,
          ),
        gapDurationSec =
          (prefs[Keys.GAP_DURATION_SEC] ?: 5).coerceIn(
            SlideSettings.MIN_GAP_SEC,
            SlideSettings.MAX_GAP_SEC,
          ),
        persianDurationSec =
          (prefs[Keys.PERSIAN_DURATION_SEC] ?: 10).coerceIn(
            SlideSettings.MIN_SENTENCE_SEC,
            SlideSettings.MAX_SENTENCE_SEC,
          ),
        selectedCategoryEn =
          prefs[Keys.SELECTED_CATEGORY_EN] ?: SlideSettings.ALL_CATEGORIES,
        lastSentenceId = prefs[Keys.LAST_SENTENCE_ID] ?: -1,
        themeStyle = AppThemeStyle.fromId(prefs[Keys.THEME_STYLE]),
        fontSizeSp =
          (prefs[Keys.FONT_SIZE_SP] ?: SlideSettings.DEFAULT_FONT_SIZE_SP).coerceIn(
            SlideSettings.MIN_FONT_SIZE_SP,
            SlideSettings.MAX_FONT_SIZE_SP,
          ),
        englishFontColorHex =
          prefs[Keys.ENGLISH_FONT_COLOR] ?: SlideSettings.DEFAULT_TEXT_COLOR_HEX,
        persianFontColorHex =
          prefs[Keys.PERSIAN_FONT_COLOR] ?: SlideSettings.DEFAULT_TEXT_COLOR_HEX,
        useSlideBackdropArt = prefs[Keys.USE_SLIDE_BACKDROP_ART] ?: true,
        activeFileName = prefs[Keys.ACTIVE_FILE_NAME] ?: SentenceSlide.DEFAULT_SOURCE,
      )
    }

  suspend fun hasInitialSeed(): Boolean =
    context.dataStore.data.map { it[Keys.HAS_INITIAL_SEED] ?: false }.first()

  suspend fun markInitialSeedDone() {
    context.dataStore.edit { it[Keys.HAS_INITIAL_SEED] = true }
  }

  suspend fun updateTimers(englishSec: Int, gapSec: Int, persianSec: Int) {
    context.dataStore.edit { prefs ->
      prefs[Keys.ENGLISH_DURATION_SEC] =
        englishSec.coerceIn(SlideSettings.MIN_SENTENCE_SEC, SlideSettings.MAX_SENTENCE_SEC)
      prefs[Keys.GAP_DURATION_SEC] =
        gapSec.coerceIn(SlideSettings.MIN_GAP_SEC, SlideSettings.MAX_GAP_SEC)
      prefs[Keys.PERSIAN_DURATION_SEC] =
        persianSec.coerceIn(SlideSettings.MIN_SENTENCE_SEC, SlideSettings.MAX_SENTENCE_SEC)
    }
  }

  suspend fun updateCategory(categoryEn: String) {
    context.dataStore.edit { prefs -> prefs[Keys.SELECTED_CATEGORY_EN] = categoryEn }
  }

  suspend fun updateLastSentenceId(sentenceId: Int) {
    context.dataStore.edit { prefs -> prefs[Keys.LAST_SENTENCE_ID] = sentenceId }
  }

  suspend fun updateTheme(themeStyle: AppThemeStyle) {
    context.dataStore.edit { prefs ->
      prefs[Keys.THEME_STYLE] = themeStyle.id
      // Auto-pick readable font color when switching between dark and light themes
      if (themeStyle == AppThemeStyle.DARK_MIDNIGHT) {
        if ((prefs[Keys.ENGLISH_FONT_COLOR] ?: SlideSettings.DEFAULT_TEXT_COLOR_HEX) == 0xFF0A1633L) {
          prefs[Keys.ENGLISH_FONT_COLOR] = 0xFFF8FAFC
        }
        if ((prefs[Keys.PERSIAN_FONT_COLOR] ?: SlideSettings.DEFAULT_TEXT_COLOR_HEX) == 0xFF0A1633L) {
          prefs[Keys.PERSIAN_FONT_COLOR] = 0xFFF8FAFC
        }
      } else {
        if (prefs[Keys.ENGLISH_FONT_COLOR] == 0xFFF8FAFC) {
          prefs[Keys.ENGLISH_FONT_COLOR] = 0xFF0A1633L
        }
        if (prefs[Keys.PERSIAN_FONT_COLOR] == 0xFFF8FAFC) {
          prefs[Keys.PERSIAN_FONT_COLOR] = 0xFF0A1633L
        }
      }
    }
  }

  suspend fun updateFontSize(sizeSp: Int) {
    context.dataStore.edit { prefs ->
      prefs[Keys.FONT_SIZE_SP] =
        sizeSp.coerceIn(SlideSettings.MIN_FONT_SIZE_SP, SlideSettings.MAX_FONT_SIZE_SP)
    }
  }

  suspend fun updateEnglishFontColor(colorHex: Long) {
    context.dataStore.edit { prefs -> prefs[Keys.ENGLISH_FONT_COLOR] = colorHex }
  }

  suspend fun updatePersianFontColor(colorHex: Long) {
    context.dataStore.edit { prefs -> prefs[Keys.PERSIAN_FONT_COLOR] = colorHex }
  }

  suspend fun updateUseSlideBackdropArt(useArt: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.USE_SLIDE_BACKDROP_ART] = useArt }
  }

  suspend fun updateActiveFileName(fileName: String) {
    context.dataStore.edit { prefs -> prefs[Keys.ACTIVE_FILE_NAME] = fileName }
  }
}
