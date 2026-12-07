package com.example.data.model

data class SentenceSlide(
  val id: Int,
  val displayNumber: Int,
  val categoryEn: String,
  val categoryFa: String,
  val englishText: String,
  val persianText: String,
  val sourceName: String = DEFAULT_SOURCE,
) {
  companion object {
    const val DEFAULT_SOURCE = "educational_sentences_3000.txt"
  }
}

enum class StudyMode {
  SLIDESHOW,
  REVIEW,
}

enum class AppScreen {
  HOME,
  STUDY,
  TXT_PROMPT,
}

enum class SlidePhase {
  ENGLISH,
  GAP,
  PERSIAN,
}

enum class AppThemeStyle(
  val id: String,
  val labelFa: String,
) {
  ROYAL_BLUE("royal_blue", "آبی سلطنتی و طلایی"),
  DARK_MIDNIGHT("dark_midnight", "شب تیره حرفه‌ای"),
  CLEAN_LIGHT("clean_light", "روشن مینیمال"),
  EMERALD_TECH("emerald_tech", "سبز زمردی مهندسی"),
  ;

  companion object {
    fun fromId(id: String?): AppThemeStyle =
      entries.firstOrNull { it.id == id } ?: ROYAL_BLUE
  }
}

data class FontColorPreset(
  val nameFa: String,
  val colorHex: Long,
)

object FontColorPresets {
  val all: List<FontColorPreset> =
    listOf(
      FontColorPreset("سرمه‌ای تیره", 0xFF0A1633),
      FontColorPreset("مشکی کلاسیک", 0xFF111827),
      FontColorPreset("آبی سلطنتی", 0xFF0B3EA8),
      FontColorPreset("سبز زمردی", 0xFF065F46),
      FontColorPreset("زرشکی", 0xFF991B1B),
      FontColorPreset("بنفش تیره", 0xFF5B21B6),
      FontColorPreset("طلایی تیره", 0xFF92400E),
      FontColorPreset("سفید روشن", 0xFFF8FAFC),
      FontColorPreset("فیروزه‌ای روشن", 0xFF67E8F9),
      FontColorPreset("طلایی روشن", 0xFFFDE68A),
    )
}

/**
 * Ordered from Right-to-Left:
 * 1. Blue   - خیلی سخت   - ۱ دقیقه
 * 2. Red    - سخت        - ۵ دقیقه
 * 3. Yellow - نیمه سخت   - ۱ روز
 * 4. Green  - آسان       - ۳ روز
 * 5. Blue   - خیلی آسان  - ۱ هفته
 * 6. Orange - تمام       - ۳۰ روز (حذف از مرور فعال)
 */
enum class LeitnerOption(
  val boxLevel: Int,
  val labelFa: String,
  val intervalLabelFa: String,
  val intervalMillis: Long,
  val removesCard: Boolean,
) {
  VERY_HARD(
    boxLevel = 1,
    labelFa = "خیلی سخت",
    intervalLabelFa = "۱ دقیقه",
    intervalMillis = 60_000L,
    removesCard = false,
  ),
  HARD(
    boxLevel = 2,
    labelFa = "سخت",
    intervalLabelFa = "۵ دقیقه",
    intervalMillis = 5 * 60_000L,
    removesCard = false,
  ),
  MEDIUM(
    boxLevel = 3,
    labelFa = "نیمه سخت",
    intervalLabelFa = "۱ روز",
    intervalMillis = 24 * 60 * 60_000L,
    removesCard = false,
  ),
  EASY(
    boxLevel = 4,
    labelFa = "آسان",
    intervalLabelFa = "۳ روز",
    intervalMillis = 3 * 24 * 60 * 60_000L,
    removesCard = false,
  ),
  VERY_EASY(
    boxLevel = 5,
    labelFa = "خیلی آسان",
    intervalLabelFa = "۱ هفته",
    intervalMillis = 7 * 24 * 60 * 60_000L,
    removesCard = false,
  ),
  DONE(
    boxLevel = 6,
    labelFa = "تمام",
    intervalLabelFa = "۳۰ روز",
    intervalMillis = 30L * 24 * 60 * 60_000L,
    removesCard = true,
  ),
}

data class SlideSettings(
  val englishDurationSec: Int = 10,
  val gapDurationSec: Int = 5,
  val persianDurationSec: Int = 10,
  val selectedCategoryEn: String = ALL_CATEGORIES,
  val lastSentenceId: Int = -1,
  val themeStyle: AppThemeStyle = AppThemeStyle.ROYAL_BLUE,
  val fontSizeSp: Int = DEFAULT_FONT_SIZE_SP,
  val englishFontColorHex: Long = DEFAULT_TEXT_COLOR_HEX,
  val persianFontColorHex: Long = DEFAULT_TEXT_COLOR_HEX,
  val useSlideBackdropArt: Boolean = true,
  val activeFileName: String = SentenceSlide.DEFAULT_SOURCE,
) {
  companion object {
    const val ALL_CATEGORIES = "All"
    const val MIN_SENTENCE_SEC = 3
    const val MAX_SENTENCE_SEC = 100
    const val MIN_GAP_SEC = 1
    const val MAX_GAP_SEC = 30
    const val MIN_FONT_SIZE_SP = 12
    const val MAX_FONT_SIZE_SP = 32
    const val DEFAULT_FONT_SIZE_SP = 18
    const val DEFAULT_TEXT_COLOR_HEX = 0xFF0A1633L
  }
}
