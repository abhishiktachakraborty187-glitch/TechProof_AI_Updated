package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CvSection
import com.example.data.SectionStatus
import com.example.ui.components.TechProofPrimaryButton
import com.example.ui.components.TechProofProgressBar
import com.example.ui.components.TechProofSecondaryButton
import com.example.ui.components.sectionIcon
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DeepTealPrimary
import com.example.ui.theme.MainBackground
import com.example.ui.theme.SecondaryBackground
import com.example.ui.theme.SecondaryText
import com.example.viewmodel.CvUiState
import com.example.viewmodel.CvViewModel
import kotlin.math.roundToInt

@Composable
fun BuilderScreen(
    state: CvUiState,
    viewModel: CvViewModel,
    modifier: Modifier = Modifier,
) {
    val sections = CvSection.entries
    val currentIndex = sections.indexOf(state.activeBuilderSection)
    val activeProgress = state.sectionProgress.firstOrNull { it.section == state.activeBuilderSection }
    val completionPercent = (state.overallCompletion * 100f).roundToInt()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MainBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Builder Header Strip (white with subtle bottom border)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = CardSurface,
            shadowElevation = 1.dp,
            border = BorderStroke(1.dp, BorderSlate),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 14.dp, bottom = 12.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "CV Builder",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Step ${currentIndex + 1} of ${sections.size} • $completionPercent% complete",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                        )
                    }
                    AnimatedVisibility(
                        visible = state.isDraftSavedHintVisible,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SecondaryBackground,
                            border = BorderStroke(1.dp, BorderSlate),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudDone,
                                    contentDescription = null,
                                    tint = DeepTealPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Saved locally",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepTealPrimary,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    TechProofProgressBar(
                        progress = state.overallCompletion,
                        height = 5.dp,
                        trackColor = SecondaryBackground,
                        fillColor = DeepTealPrimary,
                        accentColor = AccentBlue,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                // Scrollable Section Pill Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    sections.forEach { section ->
                        val isSelected = section == state.activeBuilderSection
                        val secStatus = state.sectionProgress
                            .firstOrNull { it.section == section }
                            ?.status ?: SectionStatus.INCOMPLETE
                        val isComplete = secStatus == SectionStatus.COMPLETED

                        Surface(
                            onClick = { viewModel.selectBuilderSection(section) },
                            modifier = Modifier.testTag("builder_tab_${section.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isSelected -> DeepTealPrimary
                                isComplete -> SecondaryBackground
                                else -> MainBackground
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = when {
                                    isSelected -> DeepTealPrimary
                                    isComplete -> DeepTealPrimary.copy(alpha = 0.35f)
                                    else -> BorderSlate
                                },
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (isComplete && !isSelected) {
                                        Icons.Outlined.CheckCircle
                                    } else {
                                        sectionIcon(section)
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else DeepTealPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = section.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Scrollable Section Form Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            AnimatedContent(
                targetState = state.activeBuilderSection,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "builderSectionTransition",
            ) { section ->
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    val status = state.sectionProgress
                        .firstOrNull { it.section == section }
                        ?.status ?: SectionStatus.INCOMPLETE

                    when (section) {
                        CvSection.PERSONAL -> PersonalInfoSection(
                            info = state.cvData.personalInfo,
                            errors = state.personalErrors,
                            status = status,
                            onUpdate = viewModel::updatePersonalInfo,
                            onUpdateDob = viewModel::updateDateOfBirth,
                        )
                        CvSection.EDUCATION -> EducationSection(
                            entries = state.cvData.educationList,
                            status = status,
                            onSave = viewModel::upsertEducation,
                            onDelete = viewModel::deleteEducation,
                        )
                        CvSection.SKILLS -> SkillsSection(
                            skills = state.cvData.skillsList,
                            status = status,
                            onAddSkill = viewModel::addSkill,
                            onDeleteSkill = viewModel::deleteSkill,
                        )
                        CvSection.PROJECTS -> ProjectsSection(
                            entries = state.cvData.projectsList,
                            status = status,
                            onSave = viewModel::upsertProject,
                            onDelete = viewModel::deleteProject,
                        )
                        CvSection.EXPERIENCE -> ExperienceSection(
                            entries = state.cvData.experienceList,
                            status = status,
                            onSave = viewModel::upsertExperience,
                            onDelete = viewModel::deleteExperience,
                        )
                        CvSection.ACHIEVEMENTS -> AchievementsSection(
                            entries = state.cvData.achievementsList,
                            status = status,
                            onSave = viewModel::upsertAchievement,
                            onDelete = viewModel::deleteAchievement,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // Bottom Stepper Navigation Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = CardSurface,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, BorderSlate),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (currentIndex > 0) {
                    TechProofSecondaryButton(
                        text = stringResource(R.string.action_previous),
                        onClick = viewModel::goToPreviousSection,
                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                        modifier = Modifier.weight(1f),
                        testTag = "builder_prev_button",
                    )
                } else {
                    Spacer(modifier = Modifier.width(0.dp))
                }

                val isLast = currentIndex == sections.lastIndex
                TechProofPrimaryButton(
                    text = if (isLast) "Preview CV" else "Next: ${sections[currentIndex + 1].label}",
                    onClick = viewModel::goToNextSection,
                    leadingIcon = if (isLast) Icons.Outlined.Visibility else Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier.weight(if (currentIndex > 0) 1.35f else 1f),
                    testTag = "builder_next_button",
                )
            }
        }
    }
}
