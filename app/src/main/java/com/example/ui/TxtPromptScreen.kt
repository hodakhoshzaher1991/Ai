package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.VazirmatnFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TxtPromptScreen(
  onBackHome: () -> Unit,
  onCopySuccess: (String) -> Unit,
  onImportRawText: (rawText: String, sourceName: String, replaceExisting: Boolean) -> Unit,
  onSaveTemplateFile: (content: String) -> Unit,
  onPickTxtFile: () -> Unit,
) {
  BackHandler { onBackHome() }

  val palette = LocalAppPalette.current
  val clipboardManager = LocalClipboardManager.current

  var topic by remember { mutableStateOf("مهندسی کامپیوتر، الگوریتم و شبکه") }
  var sentenceCount by remember { mutableStateOf("100") }
  var level by remember { mutableStateOf("متوسط و دانشگاهی") }
  var pastedText by remember { mutableStateOf("") }

  val generatedPrompt =
    remember(topic, sentenceCount, level) {
      val cleanTopic = topic.ifBlank { "مهندسی کامپیوتر" }
      val cleanCount = sentenceCount.ifBlank { "100" }
      """
      لطفاً یک فایل متنی (.txt) استاندارد با کدگذاری UTF-8 شامل $cleanCount جمله آموزشی دوزبانه (انگلیسی + ترجمه روان فارسی) در موضوع «$cleanTopic» در سطح «$level» تولید کن.

      قوانین دقیق قالب‌بندی برای ورود به اپلیکیشن مهندسی کامپیوتر:
      1. در ابتدای هر بخش عنوان دسته را دقیقاً با فرمت زیر بنویس:
      # Category 1: English Category Name / نام دسته به فارسی

      2. هر جمله را در دو خط متوالی بنویس؛ خط اول شماره و جمله انگلیسی، خط دوم ترجمه فارسی دقیق و فنی:
      1. Binary search locates a target value in a sorted array in logarithmic time.
         جستجوی دودویی مقدار هدف را در یک آرایه مرتب‌شده در زمان لگاریتمی پیدا می‌کند.

      3. بدون توضیحات اضافه، فقط خروجی را داخل یک بلاک متنی آماده ذخیره به نام educational_sentences_3000.txt ارائه بده.
      """.trimIndent()
    }

  val sampleTemplate =
    """
    ======================================================================
    Computer Engineering Educational Sentences
    Format: English line + Persian translation line
    ======================================================================

    # Category 1: Software Engineering / مهندسی نرم‌افزار

    1. Clean architecture separates business logic from UI and database layers.
       معماری تمیز منطق تجاری را از لایه‌های رابط کاربری و پایگاه‌داده جدا می‌کند.

    2. Dependency injection improves modularity and makes unit testing straightforward.
       تزریق وابستگی پودمان‌پذیری را بهبود داده و تست واحد را ساده می‌کند.
    """.trimIndent()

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
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Header Bar
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.size(48.dp).testTag("txt_prompt_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back_home),
              tint = palette.topBarText,
            )
          }
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "پرامپت و راهنمای ساخت فایل TXT",
            color = palette.topBarText,
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
          )
        }

        Column(
          modifier =
            Modifier
              .weight(1f)
              .widthIn(max = 620.dp)
              .fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Guide Card
          Surface(
            color = palette.englishCardBg,
            shape = RoundedCornerShape(18.dp),
            modifier =
              Modifier
                .fillMaxWidth()
                .border(1.5.dp, palette.englishCardBorderStart, RoundedCornerShape(18.dp)),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "توضیحات ساخت فایل جملات (.txt)",
                color = palette.sheetText,
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
              )
              Text(
                text =
                  "برنامه از سه فرمت در فایل‌های .txt پشتیبانی می‌کند:\n" +
                    "• فرمت استاندارد دوخطی (مانند educational_sentences_3000.txt): خط اول جمله انگلیسی شماره‌دار و خط دوم ترجمه فارسی.\n" +
                    "• فرمت تک‌خطی با جداکننده: جمله انگلیسی | ترجمه فارسی\n" +
                    "• دسته‌بندی اختیاری با # Category 1: English / فارسی",
                color = palette.sheetMutedText,
                fontFamily = VazirmatnFontFamily,
                fontSize = 12.sp,
                lineHeight = 20.sp,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  onClick = { onSaveTemplateFile(sampleTemplate) },
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                  Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("ذخیره فایل نمونه", fontFamily = VazirmatnFontFamily, fontSize = 12.sp)
                }
                OutlinedButton(
                  onClick = onPickTxtFile,
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                  Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("انتخاب فایل TXT", fontFamily = VazirmatnFontFamily, fontSize = 12.sp)
                }
              }
            }
          }

          // Prompt Builder Card
          Surface(
            color = palette.persianCardBg,
            shape = RoundedCornerShape(18.dp),
            modifier =
              Modifier
                .fillMaxWidth()
                .border(1.5.dp, palette.persianCardBorderStart, RoundedCornerShape(18.dp)),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = palette.primaryAccent,
                )
                Text(
                  text = "سازنده پرامپت تولید فایل TXT",
                  color = palette.sheetText,
                  fontFamily = VazirmatnFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                )
              }

              OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("موضوع جملات", fontFamily = VazirmatnFontFamily, fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = sentenceCount,
                  onValueChange = { v -> sentenceCount = v.filter { it.isDigit() } },
                  label = { Text("تعداد جملات", fontFamily = VazirmatnFontFamily, fontSize = 12.sp) },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
              }

              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                listOf("مبتدی", "متوسط و دانشگاهی", "پیشرفته و تخصصی").forEach { item ->
                  FilterChip(
                    selected = level == item,
                    onClick = { level = item },
                    label = { Text(item, fontFamily = VazirmatnFontFamily, fontSize = 11.sp) },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.primaryAccent,
                        selectedLabelColor = Color.White,
                      ),
                  )
                }
              }

              Surface(
                color = palette.sheetBg,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.sheetMutedText.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
              ) {
                Text(
                  text = generatedPrompt,
                  color = palette.sheetText,
                  fontFamily = VazirmatnFontFamily,
                  fontSize = 12.sp,
                  lineHeight = 19.sp,
                  modifier = Modifier.padding(12.dp),
                )
              }

              Button(
                onClick = {
                  clipboardManager.setText(AnnotatedString(generatedPrompt))
                  onCopySuccess("پرامپت ساخت فایل TXT در حافظه کپی شد")
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("copy_prompt_button"),
              ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("کپی پرامپت آماده", fontFamily = VazirmatnFontFamily, fontWeight = FontWeight.Bold)
              }
            }
          }

          // Direct Paste & Import Card
          Surface(
            color = palette.englishCardBg,
            shape = RoundedCornerShape(18.dp),
            modifier =
              Modifier
                .fillMaxWidth()
                .border(1.5.dp, palette.englishCardBorderStart, RoundedCornerShape(18.dp)),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "چسباندن مستقیم متن یا ساخت فایل TXT جدید",
                color = palette.sheetText,
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
              )
              OutlinedTextField(
                value = pastedText,
                onValueChange = { pastedText = it },
                placeholder = {
                  Text(
                    "مثال:\n1. Stack follows LIFO order.\nپشته از ترتیب آخرین ورودی-اولین خروجی پیروی می‌کند.",
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 12.sp,
                  )
                },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth().testTag("paste_txt_input"),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = {
                    if (pastedText.isNotBlank()) {
                      onImportRawText(pastedText, "custom_pasted.txt", false)
                      pastedText = ""
                    }
                  },
                  enabled = pastedText.isNotBlank(),
                  colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("append_pasted_button"),
                ) {
                  Icon(Icons.Rounded.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("افزودن به اسلایدها", fontFamily = VazirmatnFontFamily, fontSize = 12.sp)
                }
                OutlinedButton(
                  onClick = {
                    if (pastedText.isNotBlank()) {
                      onSaveTemplateFile(pastedText)
                    }
                  },
                  enabled = pastedText.isNotBlank(),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                  Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("ذخیره فایل .txt", fontFamily = VazirmatnFontFamily, fontSize = 12.sp)
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}
