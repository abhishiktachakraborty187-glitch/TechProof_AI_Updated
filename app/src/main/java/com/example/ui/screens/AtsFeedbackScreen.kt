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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AtsFeedbackItem
import com.example.data.AtsPillarScore
import com.example.data.CvSection
import com.example.ui.components.AtsScoreGauge
import com.example.ui.components.TechProofCard
import com.example.ui.components.TechProofProgressBar
import com.example.ui.components.sectionIcon
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DeepTealPrimary
import com.example.ui.theme.HeaderTealGradient
import com.example.ui.theme.MainBackground
import com.example.ui.theme.SecondaryBackground
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.StatusCompletedContainer
import com.example.ui.theme.StatusCompletedContent
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.viewmodel.CvUiState

@Composable
fun AtsFeedbackScreen(
    state: CvUiState,
    onJumpToSection: (CvSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val report = state.atsReport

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
            // Gradient ATS Hero Dashboard Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(HeaderTealGradient)
                        .padding(22.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        AtsScoreGauge(
                            score = report.totalScore,
                            size = 118.dp,
                            strokeWidth = 11.dp,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            arcColor = Color.White,
                            numberColor = Color.White,
                            labelColor = Color.White.copy(alpha = 0.78f),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.45f)),
                            ) {
                                Text(
                                    text = "ATS READINESS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Text(
                                text = report.tierLabel,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                            Text(
                                text = report.tierDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.86f),
                            )
                        }
                    }
                }
            }

            // Methodology Note
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SecondaryBackground,
                    border = BorderStroke(1.dp, BorderSlate),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = DeepTealPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "This local readiness score evaluates structure, completeness, keyword coverage, and measurable impact from the details you enter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                        )
                    }
                }
            }

            // Section Pillar Breakdown
            item {
                Text(
                    text = "Score Breakdown",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            item {
                TechProofCard(contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        report.pillars.forEach { pillar ->
                            PillarRow(
                                pillar = pillar,
                                onClick = { onJumpToSection(pillar.section) },
                            )
                        }
                    }
                }
            }

            // Actionable Feedback
            item {
                Text(
                    text = "Feedback & Next Steps",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            items(report.feedback, key = { it.id }) { item ->
                FeedbackCard(
                    item = item,
                    onImprove = { onJumpToSection(item.section) },
                )
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun PillarRow(
    pillar: AtsPillarScore,
    onClick: () -> Unit,
) {
    val fraction = if (pillar.maxScore > 0) pillar.score / pillar.maxScore.toFloat() else 0f
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(10.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = sectionIcon(pillar.section),
                        contentDescription = null,
                        tint = DeepTealPrimary,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        text = pillar.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Text(
                    text = "${pillar.score} / ${pillar.maxScore}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (fraction >= 0.7f) DeepTealPrimary else SecondaryText,
                )
            }
            TechProofProgressBar(
                progress = fraction,
                height = 7.dp,
                trackColor = SecondaryBackground,
                fillColor = DeepTealPrimary,
                accentColor = AccentBlue,
            )
            Text(
                text = pillar.note,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
            )
        }
    }
}

@Composable
private fun FeedbackCard(
    item: AtsFeedbackItem,
    onImprove: () -> Unit,
) {
    val chipBg = if (item.isPositive) StatusCompletedContainer else WarningAmberContainer
    val chipFg = if (item.isPositive) StatusCompletedContent else WarningAmber

    TechProofCard(
        containerColor = CardSurface,
        borderColor = if (item.isPositive) DeepTealPrimary.copy(alpha = 0.25f) else BorderSlate,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (item.isPositive) StatusCompletedContainer else SecondaryBackground,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (item.isPositive) Icons.Outlined.CheckCircle else Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = if (item.isPositive) DeepTealPrimary else AccentBlue,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = chipBg,
                    ) {
                        Text(
                            text = item.priorityLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = chipFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = item.suggestion,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                )
                if (!item.isPositive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(
                            onClick = onImprove,
                            modifier = Modifier.testTag("ats_fix_${item.id}"),
                        ) {
                            Text(
                                text = stringResource(R.string.action_fix_section),
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepTealPrimary,
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = DeepTealPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
