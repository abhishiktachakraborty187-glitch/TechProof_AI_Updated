package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.ui.components.TechProofBrandMark
import com.example.ui.screens.AtsFeedbackScreen
import com.example.ui.screens.BuilderScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PreviewScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DeepTealPrimary
import com.example.ui.theme.MainBackground
import com.example.ui.theme.SecondaryBackground
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TechProofTheme
import com.example.viewmodel.CvViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.Transparent.toArgb(),
                Color.Transparent.toArgb(),
            ),
            navigationBarStyle = SystemBarStyle.light(
                CardSurface.toArgb(),
                CardSurface.toArgb(),
            ),
        )
        setContent {
            TechProofTheme {
                TechProofApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(AppTab.DASHBOARD, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavDestination(AppTab.BUILDER, Icons.Rounded.EditNote, Icons.Outlined.EditNote),
    NavDestination(AppTab.PREVIEW, Icons.Rounded.Description, Icons.Outlined.Description),
    NavDestination(AppTab.ATS, Icons.Rounded.Analytics, Icons.Outlined.Analytics),
)

@Composable
private fun TechProofApp(
    viewModel: CvViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MainBackground),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                color = DeepTealPrimary,
                trackColor = SecondaryBackground,
                modifier = Modifier.size(36.dp),
            )
        }
        return
    }

    if (state.showWelcome) {
        WelcomeScreen(
            onStartBuilding = viewModel::startBuilding,
            onOpenDashboard = viewModel::openDashboard,
            hasExistingDraft = state.cvData.hasAnyContent,
        )
        return
    }

    BackHandler(enabled = state.currentTab != AppTab.DASHBOARD) {
        viewModel.selectTab(AppTab.DASHBOARD)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MainBackground),
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                Surface(
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSlate),
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    NavigationRail(
                        containerColor = CardSurface,
                        header = {
                            Box(modifier = Modifier.padding(vertical = 12.dp)) {
                                TechProofBrandMark(
                                    containerColor = DeepTealPrimary,
                                    iconTint = Color.White,
                                    size = 40.dp,
                                )
                            }
                        },
                    ) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = dest.tab == state.currentTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DeepTealPrimary,
                                    selectedTextColor = DeepTealPrimary,
                                    indicatorColor = SecondaryBackground,
                                    unselectedIconColor = SecondaryText,
                                    unselectedTextColor = SecondaryText,
                                ),
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                            )
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    TabContent(state = state, viewModel = viewModel)
                }
            }
        } else {
            Scaffold(
                containerColor = MainBackground,
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    Surface(
                        color = CardSurface,
                        border = BorderStroke(1.dp, BorderSlate),
                        shadowElevation = 4.dp,
                    ) {
                        NavigationBar(
                            containerColor = CardSurface,
                            tonalElevation = 0.dp,
                        ) {
                            NAV_DESTINATIONS.forEach { dest ->
                                val selected = dest.tab == state.currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = DeepTealPrimary,
                                        selectedTextColor = DeepTealPrimary,
                                        indicatorColor = SecondaryBackground,
                                        unselectedIconColor = SecondaryText,
                                        unselectedTextColor = SecondaryText,
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    TabContent(state = state, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    state: com.example.viewmodel.CvUiState,
    viewModel: CvViewModel,
) {
    AnimatedContent(
        targetState = state.currentTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "mainTabTransition",
    ) { tab ->
        when (tab) {
            AppTab.DASHBOARD -> DashboardScreen(
                state = state,
                onOpenSection = viewModel::navigateToSection,
                onOpenPreview = { viewModel.selectTab(AppTab.PREVIEW) },
                onOpenAts = { viewModel.selectTab(AppTab.ATS) },
                onOpenWelcome = viewModel::openWelcome,
                onClearDraft = viewModel::clearAllDraftData,
            )
            AppTab.BUILDER -> BuilderScreen(
                state = state,
                viewModel = viewModel,
            )
            AppTab.PREVIEW -> PreviewScreen(
                state = state,
                onSelectTemplate = viewModel::selectTemplateStyle,
                onEditSection = viewModel::navigateToSection,
            )
            AppTab.ATS -> AtsFeedbackScreen(
                state = state,
                onJumpToSection = viewModel::navigateToSection,
            )
        }
    }
}
