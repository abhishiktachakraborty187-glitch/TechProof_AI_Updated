package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CvSection
import com.example.data.SectionProgress
import com.example.data.SectionStatus
import com.example.ui.components.AtsScoreGauge
import com.example.ui.components.SectionStatusBadge
import com.example.ui.components.TechProofBrandMark
import com.example.ui.components.TechProofCard
import com.example.ui.components.TechProofPrimaryButton
import com.example.ui.components.TechProofProgressBar
import com.example.ui.components.TechProofSecondaryButton
import com.example.ui.components.sectionIcon
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DarkNavyTeal
import com.example.ui.theme.DeepTealPrimary
import com.example.ui.theme.HeaderTealGradient
import com.example.ui.theme.MainBackground
import com.example.ui.theme.SecondaryBackground
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.ValidationError
import com.example.viewmodel.CvUiState
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    state: CvUiState,
    onOpenSection: (CvSection) -> Unit,
    onOpenPreview: () -> Unit,
    onOpenAts: () -> Unit,
    onOpenWelcome: () -> Unit,
    onClearDraft: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showClearDialog by remember { mutableStateOf(false) }

    val completedCount = state.sectionProgress.count { it.status == SectionStatus.COMPLETED }
    val totalSections = state.sectionProgress.size.coerceAtLeast(1)
    val completionPercent = (state.overallCompletion * 100f).roundToInt()
    val displayName = state.cvData.personalInfo.fullName.trim().takeIf { it.isNotEmpty() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MainBackground),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Deep-Teal Gradient Dashboard Header Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(HeaderTealGradient)
                        .padding(20.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                TechProofBrandMark(size = 40.dp)
                                Column {
                                    Text(
                                        text = if (displayName != null) {
                                            "Welcome, $displayName"
                                        } else {
                                            stringResource(R.string.dashboard_header_title)
                                        },
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = stringResource(R.string.dashboard_header_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.82f),
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = onOpenWelcome,
                                    modifier = Modifier.testTag("dashboard_welcome_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Home,
                                        contentDescription = stringResource(R.string.cd_back_welcome),
                                        tint = Color.White.copy(alpha = 0.9f),
                                    )
                                }
                                if (state.cvData.hasAnyContent) {
                                    IconButton(
                                        onClick = { showClearDialog = true },
                                        modifier = Modifier.testTag("dashboard_clear_draft_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = stringResource(R.string.action_clear_draft),
                                            tint = Color.White.copy(alpha = 0.9f),
                                        )
                                    }
                                }
                            }
                        }

                        // Completion Progress inside Header
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stringResource(R.string.dashboard_completion_label),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = "$completionPercent%  •  $completedCount/$totalSections sections",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.9f),
                                    )
                                }
                                TechProofProgressBar(
                                    progress = state.overallCompletion,
                                    height = 9.dp,
                                    trackColor = Color.White.copy(alpha = 0.22f),
                                    fillColor = Color.White,
                                    accentColor = AccentBlue,
                                )
                            }
                        }
                    }
                }
            }

            // Attractive ATS Score Dashboard Card
            item {
                TechProofCard(
                    onClick = onOpenAts,
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.testTag("dashboard_ats_card"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        AtsScoreGauge(
                            score = state.atsReport.totalScore,
                            size = 100.dp,
                            strokeWidth = 9.dp,
                            trackColor = SecondaryBackground,
                            arcColor = if (state.atsReport.totalScore >= 65) DeepTealPrimary else AccentBlue,
                            numberColor = DarkNavyTeal,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Analytics,
                                    contentDescription = null,
                                    tint = DeepTealPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "ATS Readiness Score",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepTealPrimary,
                                )
                            }
                            Text(
                                text = state.atsReport.tierLabel,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = state.atsReport.tierDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open ATS feedback",
                            tint = DeepTealPrimary,
                        )
                    }
                }
            }

            // Quick Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val nextSection = state.sectionProgress
                        .firstOrNull { it.status != SectionStatus.COMPLETED }
                        ?.section ?: CvSection.PERSONAL
                    TechProofPrimaryButton(
                        text = stringResource(R.string.dashboard_continue_cta),
                        onClick = { onOpenSection(nextSection) },
                        leadingIcon = Icons.Outlined.EditNote,
                        modifier = Modifier.weight(1f),
                        testTag = "dashboard_continue_button",
                    )
                    TechProofSecondaryButton(
                        text = stringResource(R.string.dashboard_preview_cta),
                        onClick = onOpenPreview,
                        leadingIcon = Icons.Outlined.Visibility,
                        modifier = Modifier.weight(1f),
                        testTag = "dashboard_preview_button",
                    )
                }
            }

            // Section Checklist Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.dashboard_sections_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "$completedCount of $totalSections complete",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                    )
                }
            }

            // Section Cards with clear Completed vs Incomplete visual distinction
            items(state.sectionProgress, key = { it.section.name }) { item ->
                DashboardSectionCard(
                    progress = item,
                    onClick = { onOpenSection(item.section) },
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = CardSurface,
            title = {
                Text(
                    text = "Clear CV draft?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            },
            text = {
                Text(
                    text = "This removes all saved CV fields from this device so you can start fresh.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearDraft()
                    },
                ) {
                    Text(
                        text = "Clear All",
                        color = ValidationError,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = DeepTealPrimary,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            },
        )
    }
}

@Composable
private fun DashboardSectionCard(
    progress: SectionProgress,
    onClick: () -> Unit,
) {
    val isCompleted = progress.status == SectionStatus.COMPLETED
    val borderColor = if (isCompleted) DeepTealPrimary.copy(alpha = 0.35f) else BorderSlate
    val iconContainer = if (isCompleted) DeepTealPrimary else SecondaryBackground
    val iconTint = if (isCompleted) Color.White else DeepTealPrimary

    TechProofCard(
        onClick = onClick,
        borderColor = borderColor,
        containerColor = CardSurface,
        shadowElevation = if (isCompleted) 2.dp else 1.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.testTag("section_card_${progress.section.name.lowercase()}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(13.dp),
                color = iconContainer,
                border = if (!isCompleted) BorderStroke(1.dp, BorderSlate) else null,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = sectionIcon(progress.section),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = progress.section.fullTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = progress.summaryHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                )
            }
            SectionStatusBadge(status = progress.status)
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open ${progress.section.fullTitle}",
                tint = SecondaryText,
                modifier = Modifier.size(20.dp),
            )
        }
        if (progress.status != SectionStatus.INCOMPLETE) {
            Spacer(modifier = Modifier.height(12.dp))
            TechProofProgressBar(
                progress = progress.fraction,
                height = 5.dp,
                trackColor = SecondaryBackground,
                fillColor = DeepTealPrimary,
                accentColor = AccentBlue,
            )
        }
    }
}
