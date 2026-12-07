package com.example.data.parser

import com.example.data.model.SentenceSlide
import java.io.BufferedReader
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.InputStreamReader

object SentenceParser {
  private val categorySlashRegex = Regex("""^#*\s*Category\s+\d*\s*:?\s*(.+?)\s*/\s*(.+?)\s*$""", RegexOption.IGNORE_CASE)
  private val simpleCategoryRegex = Regex("""^#\s*(?:دسته|Category|Topic)?\s*:?\s*(.+)$""", RegexOption.IGNORE_CASE)
  private val numberedLineRegex = Regex("""^\s*(\d+)[.)-]\s+(.+)$""")
  private val separatorTokens = listOf(" | ", "\t", " :: ", " ; ")

  fun parse(text: String, sourceName: String = SentenceSlide.DEFAULT_SOURCE): List<SentenceSlide> =
    ByteArrayInputStream(text.toByteArray(Charsets.UTF_8)).use { stream ->
      parse(stream, sourceName)
    }

  fun parse(inputStream: InputStream, sourceName: String = SentenceSlide.DEFAULT_SOURCE): List<SentenceSlide> {
    val slides = ArrayList<SentenceSlide>(256)
    BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
      var currentCategoryEn = "Computer Engineering"
      var currentCategoryFa = "مهندسی کامپیوتر"
      var pendingNumber: Int? = null
      var pendingEnglish: String? = null
      var autoCounter = 1

      reader.forEachLine { rawLine ->
        val line = rawLine.trim().removePrefix("\uFEFF")
        if (line.isEmpty()) return@forEachLine

        if (isDecorativeBorder(line)) return@forEachLine

        val categoryMatch = categorySlashRegex.matchEntire(line)
        if (categoryMatch != null) {
          currentCategoryEn = categoryMatch.groupValues[1].trim()
          currentCategoryFa = categoryMatch.groupValues[2].trim()
          pendingNumber = null
          pendingEnglish = null
          return@forEachLine
        }

        if (line.startsWith("#")) {
          val simpleMatch = simpleCategoryRegex.matchEntire(line)
          val catLabel = simpleMatch?.groupValues?.get(1)?.trim().orEmpty()
          if (catLabel.isNotEmpty() && !catLabel.all { it == '#' }) {
            currentCategoryEn = catLabel
            currentCategoryFa = catLabel
          }
          pendingNumber = null
          pendingEnglish = null
          return@forEachLine
        }

        // Skip file preamble headers like "Format: ..." or "فرمت: ..."
        if (
          line.startsWith("Format:", ignoreCase = true) ||
          line.startsWith("فرمت:") ||
          line.startsWith("Computer Engineering Bilingual") ||
          line.startsWith("Computer Engineering Educational") ||
          line.startsWith("جملات آموزشی دوزبانه") ||
          line.startsWith("جملات آموزشی مهندسی کامپیوتر") ||
          line.startsWith("3000 Prompts") ||
          line.startsWith("۳۰۰۰ پرامپت")
        ) {
          return@forEachLine
        }

        // Check single-line delimiter formats: "1. English | Persian" or "English\tPersian"
        val numberedMatch = numberedLineRegex.matchEntire(line)
        val parsedNum = numberedMatch?.groupValues?.get(1)?.toIntOrNull()
        val bodyText = numberedMatch?.groupValues?.get(2)?.trim() ?: line

        val inlinePair = splitInlinePair(bodyText)
        if (inlinePair != null) {
          val num = parsedNum ?: autoCounter
          autoCounter = maxOf(autoCounter + 1, num + 1)
          slides.add(
            SentenceSlide(
              id = 0,
              displayNumber = num,
              categoryEn = currentCategoryEn,
              categoryFa = currentCategoryFa,
              englishText = inlinePair.first,
              persianText = inlinePair.second,
              sourceName = sourceName,
            )
          )
          pendingNumber = null
          pendingEnglish = null
          return@forEachLine
        }

        if (numberedMatch != null && parsedNum != null && bodyText.isNotEmpty()) {
          // If there was a previous numbered English line without translation, drop or pair safely
          pendingNumber = parsedNum
          pendingEnglish = bodyText
          return@forEachLine
        }

        val activeEnglish = pendingEnglish
        if (activeEnglish != null) {
          val num = pendingNumber ?: autoCounter
          autoCounter = maxOf(autoCounter + 1, num + 1)
          slides.add(
            SentenceSlide(
              id = 0,
              displayNumber = num,
              categoryEn = currentCategoryEn,
              categoryFa = currentCategoryFa,
              englishText = activeEnglish,
              persianText = line,
              sourceName = sourceName,
            )
          )
          pendingNumber = null
          pendingEnglish = null
        } else {
          // Unnumbered alternating format: English line first, Persian line second
          if (!containsPersian(line)) {
            pendingNumber = autoCounter
            pendingEnglish = line
          }
        }
      }
    }
    return slides
  }

  private fun isDecorativeBorder(line: String): Boolean {
    return line.length >= 3 && line.all { it == '=' || it == '-' || it == '#' || it == '*' }
  }

  private fun splitInlinePair(text: String): Pair<String, String>? {
    for (sep in separatorTokens) {
      val idx = text.indexOf(sep)
      if (idx > 0) {
        val left = text.substring(0, idx).trim()
        val right = text.substring(idx + sep.length).trim()
        if (left.isNotEmpty() && right.isNotEmpty()) {
          return left to right
        }
      }
    }
    return null
  }

  private fun containsPersian(text: String): Boolean =
    text.any { ch -> ch in '\u0600'..'\u06FF' }

  fun formatAsTxt(slides: List<SentenceSlide>): String {
    val sb = StringBuilder()
    sb.appendLine("======================================================================")
    sb.appendLine("Computer Engineering Educational Sentences")
    sb.appendLine("جملات آموزشی مهندسی کامپیوتر")
    sb.appendLine("Format: English line + Persian translation line")
    sb.appendLine("======================================================================")
    sb.appendLine()

    var lastCategory = ""
    var categoryIndex = 1
    slides.forEachIndexed { idx, slide ->
      val catKey = "${slide.categoryEn} / ${slide.categoryFa}"
      if (catKey != lastCategory) {
        lastCategory = catKey
        sb.appendLine("######################################################################")
        sb.appendLine("# Category $categoryIndex: ${slide.categoryEn} / ${slide.categoryFa}")
        sb.appendLine("######################################################################")
        sb.appendLine()
        categoryIndex++
      }
      val num = if (slide.displayNumber > 0) slide.displayNumber else idx + 1
      sb.appendLine("$num. ${slide.englishText}")
      sb.appendLine("   ${slide.persianText}")
      sb.appendLine()
    }
    return sb.toString()
  }
}
