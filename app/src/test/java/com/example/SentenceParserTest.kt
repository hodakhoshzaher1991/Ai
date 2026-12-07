package com.example

import com.example.data.parser.SentenceParser
import org.junit.Assert.assertEquals
import org.junit.Test

class SentenceParserTest {

  @Test
  fun parseStandardTwoLineFormatWithCategories() {
    val input =
      """
      ======================================================================
      Computer Engineering Bilingual Educational Sentences
      Format: English line + Persian translation line
      ======================================================================

      # Category 1: Algorithms / الگوریتم‌ها
      1. Binary search runs in logarithmic time.
         جستجوی دودویی در زمان لگاریتمی اجرا می‌شود.
      2. Hash tables provide fast lookup.
         جداول درهم‌سازی جستجوی سریع فراهم می‌کنند.
      """.trimIndent()

    val parsed = SentenceParser.parse(input, "educational_sentences_3000.txt")
    assertEquals(2, parsed.size)
    assertEquals(1, parsed[0].displayNumber)
    assertEquals("Algorithms", parsed[0].categoryEn)
    assertEquals("الگوریتم‌ها", parsed[0].categoryFa)
    assertEquals("Binary search runs in logarithmic time.", parsed[0].englishText)
    assertEquals("جستجوی دودویی در زمان لگاریتمی اجرا می‌شود.", parsed[0].persianText)
    assertEquals(2, parsed[1].displayNumber)
  }

  @Test
  fun parsePipeSeparatedAndUnnumberedAlternatingFormats() {
    val input =
      """
      # Category 2: Networks / شبکه‌ها
      3. DNS resolves domain names. | سامانه نام دامنه نام‌ها را ترجمه می‌کند.
      TCP guarantees reliable delivery.
      پروتکل TCP تحویل مطمئن را تضمین می‌کند.
      """.trimIndent()

    val parsed = SentenceParser.parse(input, "custom.txt")
    assertEquals(2, parsed.size)
    assertEquals("DNS resolves domain names.", parsed[0].englishText)
    assertEquals("سامانه نام دامنه نام‌ها را ترجمه می‌کند.", parsed[0].persianText)
    assertEquals("TCP guarantees reliable delivery.", parsed[1].englishText)
    assertEquals("پروتکل TCP تحویل مطمئن را تضمین می‌کند.", parsed[1].persianText)
  }

  @Test
  fun formatAsTxtRoundTripPreservesAllSentences() {
    val input =
      """
      # Category 1: OS / سیستم‌عامل
      1. Threads share process memory.
         نخ‌ها حافظه فرایند را به اشتراک می‌گذارند.
      """.trimIndent()
    val firstPass = SentenceParser.parse(input)
    val exported = SentenceParser.formatAsTxt(firstPass)
    val secondPass = SentenceParser.parse(exported)
    assertEquals(firstPass.size, secondPass.size)
    assertEquals(firstPass[0].englishText, secondPass[0].englishText)
    assertEquals(firstPass[0].persianText, secondPass[0].persianText)
  }
}
