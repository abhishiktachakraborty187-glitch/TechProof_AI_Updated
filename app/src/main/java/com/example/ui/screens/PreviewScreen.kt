package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CvData
import com.example.data.CvSection
import com.example.data.CvTemplateStyle
import com.example.data.SkillCategory
import com.example.data.formatCvAsPlainText
import com.example.ui.components.TechProofCard
import com.example.ui.components.TechProofPrimaryButton
import com.example.ui.components.TechProofSecondaryButton
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DarkNavyTeal
import com.example.ui.theme.DeepTealPrimary
import com.example.ui.theme.HeaderTealGradient
import com.example.ui.theme.MainText
import com.example.ui.theme.SecondaryBackground
import com.example.ui.theme.SecondaryText
import com.example.viewmodel.CvUiState

@Composable
fun PreviewScreen(
    state: CvUiState,
    onSelectTemplate: (CvTemplateStyle) -> Unit,
    onEditSection: (CvSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val hasContent = state.cvData.hasAnyContent

    fun shareCv() {
        val text = formatCvAsPlainText(state.cvData)
        if (text.isBlank()) return
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_SUBJECT, "${state.cvData.personalInfo.fullName.ifBlank { "My" }} CV")
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share CV"))
    }

    fun copyCv() {
        val text = formatCvAsPlainText(state.cvData)
        if (text.isBlank()) return
        clipboard.setText(AnnotatedString(text))
        Toast.makeText(context, "CV copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SecondaryBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header & Template Selector
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = CardSurface,
            border = BorderStroke(1.dp, BorderSlate),
            shadowElevation = 1.dp,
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
                            text = "CV Preview",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Live preview of your entered details only",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SecondaryBackground,
                        border = BorderStroke(1.dp, BorderSlate),
                    ) {
                        Text(
                            text = "ATS ${state.atsReport.totalScore}",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepTealPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CvTemplateStyle.entries.forEach { style ->
                        val selected = style == state.templateStyle
                        Surface(
                            onClick = { onSelectTemplate(style) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) DeepTealPrimary else SecondaryBackground,
                            border = BorderStroke(1.dp, if (selected) DeepTealPrimary else BorderSlate),
                            modifier = Modifier.testTag("template_${style.name.lowercase()}"),
                        ) {
                            Text(
                                text = style.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else DeepTealPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
            }
        }

        // Scrollable Sheet Canvas
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!hasContent) {
                EmptyPreviewState(onStartEditing = { onEditSection(CvSection.PERSONAL) })
            } else {
                // Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TechProofSecondaryButton(
                        text = stringResource(R.string.action_copy_cv),
                        onClick = ::copyCv,
                        leadingIcon = Icons.Outlined.ContentCopy,
                        modifier = Modifier.weight(1f),
                        testTag = "preview_copy_button",
                    )
                    TechProofPrimaryButton(
                        text = stringResource(R.string.action_share_cv),
                        onClick = ::shareCv,
                        leadingIcon = Icons.Outlined.Share,
                        modifier = Modifier.weight(1f),
                        testTag = "preview_share_button",
                    )
                }

                // Floating White Resume Document Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSlate),
                    shadowElevation = 4.dp,
                ) {
                    when (state.templateStyle) {
                        CvTemplateStyle.EXECUTIVE_TEAL -> ExecutiveTealTemplate(state.cvData)
                        CvTemplateStyle.CORPORATE_MINIMAL -> CorporateMinimalTemplate(state.cvData)
                        CvTemplateStyle.MODERN_SPLIT -> ModernSplitTemplate(state.cvData)
                    }
                }

                TechProofSecondaryButton(
                    text = "Edit Sections",
                    onClick = { onEditSection(CvSection.PERSONAL) },
                    leadingIcon = Icons.Outlined.EditNote,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun EmptyPreviewState(
    onStartEditing: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_cv_art)
    } else {
        null
    }

    TechProofCard(
        containerColor = CardSurface,
        contentPadding = PaddingValues(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AsyncImage(
                model = R.drawable.img_empty_cv_art,
                contentDescription = stringResource(R.string.cd_empty_cv),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Your CV canvas is ready",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No placeholder details are shown here. Start adding your personal details, education, and projects to generate a live executive preview.",
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(20.dp))
            TechProofPrimaryButton(
                text = "Add Personal Info",
                onClick = onStartEditing,
                leadingIcon = Icons.Outlined.EditNote,
                modifier = Modifier.fillMaxWidth(),
                testTag = "preview_empty_cta",
            )
        }
    }
}

@Composable
private fun ExecutiveTealTemplate(cv: CvData) {
    val p = cv.personalInfo
    Column(modifier = Modifier.fillMaxWidth()) {
        // Deep-teal header band
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderTealGradient)
                .padding(horizontal = 22.dp, vertical = 22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = p.fullName.ifBlank { "Your Name" },
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
                if (p.professionalTitle.isNotBlank()) {
                    Text(
                        text = p.professionalTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = AccentBlue.copy(alpha = 0.95f),
                    )
                }
                ContactItemsRow(cv = cv, tint = Color.White.copy(alpha = 0.88f))
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CvBodySections(cv = cv)
        }
    }
}

@Composable
private fun CorporateMinimalTemplate(cv: CvData) {
    val p = cv.personalInfo
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = p.fullName.ifBlank { "Your Name" },
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = DarkNavyTeal,
            )
            if (p.professionalTitle.isNotBlank()) {
                Text(
                    text = p.professionalTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepTealPrimary,
                )
            }
            ContactItemsRow(cv = cv, tint = SecondaryText)
        }
        HorizontalDivider(thickness = 2.dp, color = DeepTealPrimary)
        CvBodySections(cv = cv)
    }
}

@Composable
private fun ModernSplitTemplate(cv: CvData) {
    val p = cv.personalInfo
    Column(modifier = Modifier.fillMaxWidth()) {
        // Soft blue tinted top split band
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SecondaryBackground,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(54.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(DeepTealPrimary),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = p.fullName.ifBlank { "Your Name" },
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = DarkNavyTeal,
                    )
                    if (p.professionalTitle.isNotBlank()) {
                        Text(
                            text = p.professionalTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepTealPrimary,
                        )
                    }
                    ContactItemsRow(cv = cv, tint = SecondaryText)
                }
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CvBodySections(cv = cv)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContactItemsRow(
    cv: CvData,
    tint: Color,
) {
    val p = cv.personalInfo
    val items = buildList<Pair<ImageVector, String>> {
        if (p.email.isNotBlank()) add(Icons.Outlined.Email to p.email)
        if (p.phone.isNotBlank()) add(Icons.Outlined.Phone to p.phone)
        if (p.location.isNotBlank()) add(Icons.Outlined.LocationOn to p.location)
        if (p.linkedInUrl.isNotBlank()) add(Icons.Outlined.Link to p.linkedInUrl)
        if (p.portfolioUrl.isNotBlank()) add(Icons.Outlined.Language to p.portfolioUrl)
        if (p.dateOfBirth.isComplete) add(Icons.Outlined.Cake to "DOB: ${p.dateOfBirth.formatted()}")
    }
    if (items.isNotEmpty()) {
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items.forEach { (icon, text) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = tint,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CvBodySections(cv: CvData) {
    val summary = cv.personalInfo.summary.trim()
    if (summary.isNotEmpty()) {
        PreviewSectionBlock(title = "EXECUTIVE SUMMARY") {
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                color = MainText,
            )
        }
    }

    if (cv.experienceList.isNotEmpty()) {
        PreviewSectionBlock(title = "EXPERIENCE & INTERNSHIPS") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cv.experienceList.forEach { exp ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        val dates = listOfNotNull(
                            exp.startDate.takeIf { it.isNotBlank() },
                            if (exp.isCurrent) "Present" else exp.endDate.takeIf { it.isNotBlank() },
                        ).joinToString(" – ")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = exp.role,
                                style = MaterialTheme.typography.titleSmall,
                                color = MainText,
                                modifier = Modifier.weight(1f),
                            )
                            if (dates.isNotBlank()) {
                                Text(
                                    text = dates,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText,
                                )
                            }
                        }
                        Text(
                            text = listOfNotNull(
                                exp.organization.takeIf { it.isNotBlank() },
                                exp.employmentType.label,
                                exp.location.takeIf { it.isNotBlank() },
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepTealPrimary,
                        )
                        if (exp.responsibilities.isNotBlank()) {
                            Text(
                                text = exp.responsibilities,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = MainText.copy(alpha = 0.88f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (cv.projectsList.isNotEmpty()) {
        PreviewSectionBlock(title = "PROJECTS") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cv.projectsList.forEach { proj ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = proj.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MainText,
                                modifier = Modifier.weight(1f),
                            )
                            if (proj.duration.isNotBlank()) {
                                Text(
                                    text = proj.duration,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText,
                                )
                            }
                        }
                        if (proj.techStack.isNotBlank()) {
                            Text(
                                text = proj.techStack,
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepTealPrimary,
                            )
                        }
                        if (proj.description.isNotBlank()) {
                            Text(
                                text = proj.description,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = MainText.copy(alpha = 0.88f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (cv.educationList.isNotEmpty()) {
        PreviewSectionBlock(title = "EDUCATION") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cv.educationList.forEach { edu ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        val degreeLine = listOfNotNull(
                            edu.degree.takeIf { it.isNotBlank() },
                            edu.fieldOfStudy.takeIf { it.isNotBlank() },
                        ).joinToString(" in ")
                        val years = listOfNotNull(
                            edu.startYear.takeIf { it.isNotBlank() },
                            if (edu.isCurrent) "Present" else edu.endYear.takeIf { it.isNotBlank() },
                        ).joinToString(" – ")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = degreeLine,
                                style = MaterialTheme.typography.titleSmall,
                                color = MainText,
                                modifier = Modifier.weight(1f),
                            )
                            if (years.isNotBlank()) {
                                Text(
                                    text = years,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText,
                                )
                            }
                        }
                        Text(
                            text = listOfNotNull(
                                edu.institution.takeIf { it.isNotBlank() },
                                edu.location.takeIf { it.isNotBlank() },
                                edu.grade.takeIf { it.isNotBlank() }?.let { "Grade: $it" },
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepTealPrimary,
                        )
                        if (edu.highlights.isNotBlank()) {
                            Text(
                                text = edu.highlights,
                                style = MaterialTheme.typography.bodySmall,
                                color = MainText.copy(alpha = 0.88f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (cv.skillsList.isNotEmpty()) {
        PreviewSectionBlock(title = "SKILLS") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SkillCategory.entries.forEach { category ->
                    val items = cv.skillsList.filter { it.category == category }
                    if (items.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryText,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                items.forEach { item ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SecondaryBackground,
                                        border = BorderStroke(1.dp, BorderSlate),
                                    ) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DarkNavyTeal,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (cv.achievementsList.isNotEmpty()) {
        PreviewSectionBlock(title = "ACHIEVEMENTS & CERTIFICATIONS") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cv.achievementsList.forEach { ach ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = ach.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MainText,
                        )
                        Text(
                            text = listOfNotNull(
                                ach.category.label,
                                ach.issuer.takeIf { it.isNotBlank() },
                                ach.issueDate.takeIf { it.isNotBlank() },
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepTealPrimary,
                        )
                        if (ach.description.isNotBlank()) {
                            Text(
                                text = ach.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MainText.copy(alpha = 0.88f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewSectionBlock(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = DeepTealPrimary,
        )
        HorizontalDivider(color = BorderSlate, thickness = 1.dp)
        content()
    }
}
