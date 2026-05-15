package com.example.emurge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.emurge.ui.journaling.JournalTabsViewModel
import com.example.emurge.ui.main.JournalingEditorScreen
import com.example.emurge.ui.main.MainScreen
import com.example.emurge.ui.main.MainViewModel
import com.example.emurge.ui.main.SidePanelScreen
import com.example.emurge.ui.theme.ImmurgeTheme
import com.example.emurge.ui.urge.UrgeFlowScreen
import com.example.emurge.ui.urge.UrgeFlowViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    private val urgeFlowViewModel: UrgeFlowViewModel by viewModels()
    private val journalTabsViewModel: JournalTabsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ImmurgeTheme {
                val uiState by mainViewModel.uiState.collectAsState()
                val urgeFlowState by urgeFlowViewModel.uiState.collectAsState()
                var showUrgeFlow by remember { mutableStateOf(false) }
                val pagerState = rememberPagerState(
                    initialPage = 1,
                    pageCount = { 3 }
                )

                LaunchedEffect(showUrgeFlow) {
                    if (!showUrgeFlow) urgeFlowViewModel.reset()
                }

                val density = LocalDensity.current

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    val screenWidthDp = maxWidth
                    // Gutter total = espaço que não é ocupado pela página.
                    // contentPadding horizontal = halfGutter de cada lado → centra a página.
                    val gutterDp = 64.dp
                    val halfGutterDp = gutterDp / 2  // 24dp
                    val pageWidthDp = screenWidthDp - gutterDp
                    val halfGutterPx = with(density) { halfGutterDp.toPx() }

                    HorizontalPager(
                        state = pagerState,
                        pageSize = PageSize.Fixed(pageWidthDp),
                        contentPadding = PaddingValues(horizontal = halfGutterDp),
                        pageSpacing = 0.dp,
                        beyondViewportPageCount = 1
                    ) { page ->
                        // Posição contínua do scroll: 0 = pág 0, 1 = pág 1, 2 = pág 2
                        val scrollPos = pagerState.currentPage +
                                pagerState.currentPageOffsetFraction

                        // Deslocamento global: TODAS as páginas deslocam-se juntas.
                        //   scroll=0 (pág 0): tudo -halfGutter → pág 0 flush left
                        //   scroll=1 (pág 1): tudo centrado (0)
                        //   scroll=2 (pág 2): tudo +halfGutter → pág 2 flush right
                        // Deslocamento global: evita gap entre páginas adjacentes
                        val tx = halfGutterPx * (scrollPos - 1f).coerceIn(-1f, 1f)

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { translationX = tx }
                        ) {
                            when (page) {
                                0 -> SidePanelScreen(
                                    selectedDate = uiState.selectedDate,
                                    journalTabsViewModel = journalTabsViewModel
                                )
                                1 -> MainScreen(
                                    uiState = uiState,
                                    onPreviousMonth = mainViewModel::goToPreviousMonth,
                                    onNextMonth = mainViewModel::goToNextMonth,
                                    onSelectDate = mainViewModel::selectDate,
                                    onUrgeClick = { showUrgeFlow = true }
                                )
                                else -> JournalingEditorScreen(
                                    isActive = pagerState.currentPage == 2
                                )
                            }
                        }
                    }
                }

                if (showUrgeFlow) {
                    UrgeFlowScreen(
                        uiState = urgeFlowState,
                        onNext = urgeFlowViewModel::nextStep,
                        onClose = { showUrgeFlow = false },
                        onFeelingSelect = urgeFlowViewModel::setFeeling,
                        onToggleBored = urgeFlowViewModel::toggleBored,
                        onToggleLowEnergy = urgeFlowViewModel::toggleLowEnergy,
                        onToggleStress = urgeFlowViewModel::toggleStress,
                        onToggleOther = urgeFlowViewModel::toggleOther,
                        onOtherTextChange = urgeFlowViewModel::setOtherText,
                        onBoredIntensityChange = urgeFlowViewModel::setBoredIntensity,
                        onLowEnergyIntensityChange = urgeFlowViewModel::setLowEnergyIntensity,
                        onStressIntensityChange = urgeFlowViewModel::setStressIntensity,
                        onOtherIntensityChange = urgeFlowViewModel::setOtherIntensity,
                        onVisualTriggerSelect = urgeFlowViewModel::setVisualTrigger,
                        onTriggerDescriptionChange = urgeFlowViewModel::setTriggerDescription,
                        onMathOptionSelect = urgeFlowViewModel::chooseMathOption,
                        onRefreshDistraction = urgeFlowViewModel::refreshDistraction,
                        onJournalBeforeChange = urgeFlowViewModel::setJournalBefore,
                        onJournalAvoidingChange = urgeFlowViewModel::setJournalAvoiding,
                        onIdentityAnswerChange = urgeFlowViewModel::setIdentityAnswer,
                        onEditIdentity = { urgeFlowViewModel.setIdentityEditing(true) }
                    )
                }
            }
        }
    }
}
