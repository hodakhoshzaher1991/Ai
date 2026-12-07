package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppScreen
import com.example.data.model.StudyMode
import com.example.ui.HomeScreen
import com.example.ui.StudyScreen
import com.example.ui.StudyViewModel
import com.example.ui.TxtPromptScreen
import com.example.ui.components.LeitnerStatsBottomSheet
import com.example.ui.components.SlideSettingsBottomSheet
import com.example.ui.theme.ComputerEngineeringTheme
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.VazirmatnFontFamily
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      val vm: StudyViewModel = viewModel()
      ComputerEngineeringApp(viewModel = vm)
    }
  }
}

@Composable
private fun ComputerEngineeringApp(viewModel: StudyViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var showSettingsSheet by remember { mutableStateOf(false) }
  var showStatsSheet by remember { mutableStateOf(false) }
  var pendingImportReplace by remember { mutableStateOf(true) }
  var pendingTemplateExportContent by remember { mutableStateOf<String?>(null) }

  val openTxtLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        viewModel.importTxtFromUri(uri, replaceExisting = pendingImportReplace)
      }
    }

  val exportTxtLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
      if (uri != null) {
        val template = pendingTemplateExportContent
        if (template != null) {
          viewModel.exportTemplateToUri(uri, template)
          pendingTemplateExportContent = null
        } else {
          viewModel.exportCurrentSentencesToUri(uri)
        }
      } else {
        pendingTemplateExportContent = null
      }
    }

  LaunchedEffect(Unit) {
    viewModel.snackbarEvents.collect { message ->
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message)
    }
  }

  ComputerEngineeringTheme(themeStyle = uiState.settings.themeStyle) {
    val palette = LocalAppPalette.current
    Scaffold(
      containerColor = palette.bgTop,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (uiState.isLoading) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularProgressIndicator(color = GoldBright)
              Text(
                text = "در حال بارگذاری جملات مهندسی کامپیوتر...",
                color = Color.White,
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        } else {
          when (uiState.currentScreen) {
            AppScreen.HOME ->
              HomeScreen(
                uiState = uiState,
                onStartSlideshow = { viewModel.openStudy(StudyMode.SLIDESHOW) },
                onStartReview = { viewModel.openStudy(StudyMode.REVIEW) },
                onPickTxtFile = { replaceExisting ->
                  pendingImportReplace = replaceExisting
                  openTxtLauncher.launch(arrayOf("text/plain", "text/*", "*/*"))
                },
                onOpenTxtPrompt = viewModel::openTxtPromptScreen,
                onOpenSettings = { showSettingsSheet = true },
                onOpenStats = { showStatsSheet = true },
              )

            AppScreen.STUDY ->
              StudyScreen(
                uiState = uiState,
                onBackHome = viewModel::openHome,
                onSelectMode = viewModel::setStudyMode,
                onSlideshowSurfaceTap = viewModel::onSlideshowSurfaceTap,
                onTogglePlayPause = viewModel::togglePlayPause,
                onNext = viewModel::nextSlide,
                onPrevious = viewModel::previousSlide,
                onToggleReviewTranslation = viewModel::toggleReviewTranslationVisibility,
                onRevealNowInSlideshow = viewModel::revealPersianNowInSlideshow,
                onLeitnerSelect = viewModel::onLeitnerSelect,
                onDeleteCurrentSlide = viewModel::permanentlyDeleteCurrentSlide,
                onOpenSettings = { showSettingsSheet = true },
                onOpenStats = { showStatsSheet = true },
                onResetLeitner = viewModel::resetAllLeitner,
              )

            AppScreen.TXT_PROMPT ->
              TxtPromptScreen(
                onBackHome = viewModel::openHome,
                onCopySuccess = { msg ->
                  scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(msg)
                  }
                },
                onImportRawText = viewModel::importRawText,
                onSaveTemplateFile = { content ->
                  pendingTemplateExportContent = content
                  exportTxtLauncher.launch("educational_sentences_template.txt")
                },
                onPickTxtFile = {
                  pendingImportReplace = false
                  openTxtLauncher.launch(arrayOf("text/plain", "text/*", "*/*"))
                },
              )
          }
        }
      }
    }

    if (showSettingsSheet) {
      SlideSettingsBottomSheet(
        settings = uiState.settings,
        categories = uiState.categories,
        onDismiss = { showSettingsSheet = false },
        onSelectTheme = viewModel::updateTheme,
        onFontSizeChange = viewModel::updateFontSize,
        onEnglishColorChange = viewModel::updateEnglishFontColor,
        onPersianColorChange = viewModel::updatePersianFontColor,
        onUseSlideArtworkChange = viewModel::updateUseSlideBackdropArt,
        onSaveTimers = viewModel::updateTimers,
        onSelectCategory = viewModel::updateCategory,
        onJumpToSentence = viewModel::jumpToSentenceNumber,
      )
    }

    if (showStatsSheet) {
      LeitnerStatsBottomSheet(
        stats = uiState.stats,
        removedFromLeitner = uiState.removedFromLeitner,
        allSentences = uiState.allSentences,
        onDismiss = { showStatsSheet = false },
        onRestoreSentence = viewModel::restoreRemovedSentence,
        onPermanentlyDeleteSentence = viewModel::permanentlyDeleteSentence,
        onResetAllLeitner = viewModel::resetAllLeitner,
        onExportTxt = {
          pendingTemplateExportContent = null
          exportTxtLauncher.launch("educational_sentences_export.txt")
        },
        onResetBundledSentences = viewModel::resetToBundledSentences,
      )
    }
  }
}
