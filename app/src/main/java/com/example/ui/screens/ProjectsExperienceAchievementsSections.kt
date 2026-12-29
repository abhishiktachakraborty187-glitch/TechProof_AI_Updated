package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AchievementCategory
import com.example.data.AchievementEntry
import com.example.data.CvSection
import com.example.data.EmploymentType
import com.example.data.ExperienceEntry
import com.example.data.ProjectEntry
import com.example.data.SectionStatus
import com.example.ui.components.EmptySectionPlaceholder
import com.example.ui.components.SectionHeaderCard
import com.example.ui.components.TechProofCard
import com.example.ui.components.TechProofPrimaryButton
import com.example.ui.components.TechProofSecondaryButton
import com.example.ui.components.TechProofTextField
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DeepTealPrimary
import com.example.ui.theme.SecondaryBackground
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.ValidationError

// ---------------------------------------------------------------------------
// PROJECTS SECTION
// ---------------------------------------------------------------------------

@Composable
fun ProjectsSection(
    entries: List<ProjectEntry>,
    status: SectionStatus,
    onSave: (ProjectEntry) -> Unit,
    onDelete: (String) -> Unit,
) {
    var editing by remember { mutableStateOf<ProjectEntry?>(null) }

    SectionHeaderCard(
        section = CvSection.PROJECTS,
        subtitle = "Academic, personal, or open-source projects with measurable impact.",
        status = status,
    )

    if (entries.isEmpty()) {
        EmptySectionPlaceholder(
            title = "No projects added yet",
            description = "Highlight key projects with the technologies used and outcomes achieved.",
            icon = Icons.Outlined.Description,
            buttonText = stringResource(R.string.action_add_project),
            onAction = { editing = ProjectEntry() },
            buttonTestTag = "add_project_button",
        )
    } else {
        entries.forEach { proj ->
            TechProofCard(contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = SecondaryBackground,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = DeepTealPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = proj.title.ifBlank { "Untitled Project" },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        val meta = listOfNotNull(
                            proj.role.takeIf { it.isNotBlank() },
                            proj.duration.takeIf { it.isNotBlank() },
                        ).joinToString(" • ")
                        if (meta.isNotBlank()) {
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepTealPrimary,
                            )
                        }
                        if (proj.techStack.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SecondaryBackground,
                            ) {
                                Text(
                                    text = proj.techStack,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepTealPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                        if (proj.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = proj.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = { editing = proj }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.action_edit),
                                tint = DeepTealPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(onClick = { onDelete(proj.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = ValidationError,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
        TechProofPrimaryButton(
            text = stringResource(R.string.action_add_project),
            onClick = { editing = ProjectEntry() },
            leadingIcon = Icons.Outlined.Add,
            modifier = Modifier.fillMaxWidth(),
            testTag = "add_project_button",
        )
    }

    editing?.let { current ->
        ProjectEditorDialog(
            initial = current,
            onDismiss = { editing = null },
            onSave = {
                onSave(it)
                editing = null
            },
        )
    }
}

@Composable
private fun ProjectEditorDialog(
    initial: ProjectEntry,
    onDismiss: () -> Unit,
    onSave: (ProjectEntry) -> Unit,
) {
    var title by remember { mutableStateOf(initial.title) }
    var role by remember { mutableStateOf(initial.role) }
    var techStack by remember { mutableStateOf(initial.techStack) }
    var duration by remember { mutableStateOf(initial.duration) }
    var linkUrl by remember { mutableStateOf(initial.linkUrl) }
    var description by remember { mutableStateOf(initial.description) }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, BorderSlate),
            shadowElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DialogHeader(
                    title = if (initial.title.isBlank()) "Add Project" else "Edit Project",
                    onDismiss = onDismiss,
                )
                TechProofTextField(
                    value = title,
                    onValueChange = { title = it; error = null },
                    label = "Project Title *",
                    placeholder = "Enter project name",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    testTag = "project_title_input",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TechProofTextField(
                        value = role,
                        onValueChange = { role = it },
                        label = "Your Role",
                        placeholder = "e.g., Lead Developer",
                        modifier = Modifier.weight(1f),
                    )
                    TechProofTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        label = "Timeline",
                        placeholder = "e.g., 2026",
                        modifier = Modifier.weight(0.8f),
                    )
                }
                TechProofTextField(
                    value = techStack,
                    onValueChange = { techStack = it },
                    label = "Tech Stack / Tools",
                    placeholder = "e.g., Kotlin, Jetpack Compose, SQL",
                )
                TechProofTextField(
                    value = linkUrl,
                    onValueChange = { linkUrl = it },
                    label = "Repository or Demo URL (optional)",
                    placeholder = "github.com/...",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                )
                TechProofTextField(
                    value = description,
                    onValueChange = { description = it; error = null },
                    label = "Description & Impact *",
                    placeholder = "Describe the problem solved, your contribution, and results.",
                    singleLine = false,
                    minLines = 3,
                    maxLines = 6,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    testTag = "project_desc_input",
                )
                error?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, color = ValidationError)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TechProofSecondaryButton(
                        text = stringResource(R.string.action_cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    TechProofPrimaryButton(
                        text = stringResource(R.string.action_save),
                        onClick = {
                            if (title.isBlank() || description.isBlank()) {
                                error = "Please enter both a project title and description."
                            } else {
                                onSave(
                                    initial.copy(
                                        title = title.trim(),
                                        role = role.trim(),
                                        techStack = techStack.trim(),
                                        duration = duration.trim(),
                                        linkUrl = linkUrl.trim(),
                                        description = description.trim(),
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "project_save_button",
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// INTERNSHIPS & EXPERIENCE SECTION
// ---------------------------------------------------------------------------

@Composable
fun ExperienceSection(
    entries: List<ExperienceEntry>,
    status: SectionStatus,
    onSave: (ExperienceEntry) -> Unit,
    onDelete: (String) -> Unit,
) {
    var editing by remember { mutableStateOf<ExperienceEntry?>(null) }

    SectionHeaderCard(
        section = CvSection.EXPERIENCE,
        subtitle = "Internships, jobs, freelance roles, and practical responsibilities.",
        status = status,
    )

    if (entries.isEmpty()) {
        EmptySectionPlaceholder(
            title = "No experience entries yet",
            description = "Add internships, part-time roles, or full-time positions with key outcomes.",
            icon = Icons.Outlined.WorkOutline,
            buttonText = stringResource(R.string.action_add_experience),
            onAction = { editing = ExperienceEntry() },
            buttonTestTag = "add_experience_button",
        )
    } else {
        entries.forEach { exp ->
            TechProofCard(contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = SecondaryBackground,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.WorkOutline,
                                contentDescription = null,
                                tint = DeepTealPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exp.role.ifBlank { "Untitled Role" },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = listOfNotNull(
                                exp.organization.takeIf { it.isNotBlank() },
                                exp.employmentType.label,
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepTealPrimary,
                        )
                        val dates = listOfNotNull(
                            exp.startDate.takeIf { it.isNotBlank() },
                            if (exp.isCurrent) "Present" else exp.endDate.takeIf { it.isNotBlank() },
                        ).joinToString(" – ")
                        if (dates.isNotBlank() || exp.location.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = listOfNotNull(
                                    dates.takeIf { it.isNotBlank() },
                                    exp.location.takeIf { it.isNotBlank() },
                                ).joinToString("  •  "),
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText,
                            )
                        }
                        if (exp.responsibilities.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = exp.responsibilities,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = { editing = exp }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.action_edit),
                                tint = DeepTealPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(onClick = { onDelete(exp.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = ValidationError,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
        TechProofPrimaryButton(
            text = stringResource(R.string.action_add_experience),
            onClick = { editing = ExperienceEntry() },
            leadingIcon = Icons.Outlined.Add,
            modifier = Modifier.fillMaxWidth(),
            testTag = "add_experience_button",
        )
    }

    editing?.let { current ->
        ExperienceEditorDialog(
            initial = current,
            onDismiss = { editing = null },
            onSave = {
                onSave(it)
                editing = null
            },
        )
    }
}

@Composable
private fun ExperienceEditorDialog(
    initial: ExperienceEntry,
    onDismiss: () -> Unit,
    onSave: (ExperienceEntry) -> Unit,
) {
    var role by remember { mutableStateOf(initial.role) }
    var organization by remember { mutableStateOf(initial.organization) }
    var type by remember { mutableStateOf(initial.employmentType) }
    var location by remember { mutableStateOf(initial.location) }
    var startDate by remember { mutableStateOf(initial.startDate) }
    var endDate by remember { mutableStateOf(initial.endDate) }
    var isCurrent by remember { mutableStateOf(initial.isCurrent) }
    var responsibilities by remember { mutableStateOf(initial.responsibilities) }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, BorderSlate),
            shadowElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DialogHeader(
                    title = if (initial.role.isBlank()) "Add Experience" else "Edit Experience",
                    onDismiss = onDismiss,
                )
                Text(
                    text = "Employment Type",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EmploymentType.entries.forEach { empType ->
                        val selected = empType == type
                        Surface(
                            onClick = { type = empType },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) DeepTealPrimary else SecondaryBackground,
                            border = BorderStroke(1.dp, if (selected) DeepTealPrimary else BorderSlate),
                        ) {
                            Text(
                                text = empType.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else DeepTealPrimary,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
                TechProofTextField(
                    value = role,
                    onValueChange = { role = it; error = null },
                    label = "Role / Position *",
                    placeholder = "e.g., Android Developer Intern",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    testTag = "exp_role_input",
                )
                TechProofTextField(
                    value = organization,
                    onValueChange = { organization = it; error = null },
                    label = "Organization / Company *",
                    placeholder = "Enter company or lab name",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    testTag = "exp_org_input",
                )
                TechProofTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = "Location",
                    placeholder = "City or Remote",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TechProofTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = "Start Date",
                        placeholder = "e.g., May 2026",
                        modifier = Modifier.weight(1f),
                    )
                    TechProofTextField(
                        value = if (isCurrent) "" else endDate,
                        onValueChange = { endDate = it },
                        label = if (isCurrent) "Current" else "End Date",
                        placeholder = if (isCurrent) "Present" else "e.g., Aug 2026",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isCurrent,
                        onCheckedChange = { isCurrent = it },
                        colors = CheckboxDefaults.colors(checkedColor = DeepTealPrimary),
                    )
                    Text(
                        text = "I currently work in this role",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                TechProofTextField(
                    value = responsibilities,
                    onValueChange = { responsibilities = it; error = null },
                    label = "Key Responsibilities & Outcomes *",
                    placeholder = "List concrete actions and measurable results.",
                    singleLine = false,
                    minLines = 3,
                    maxLines = 6,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    testTag = "exp_resp_input",
                )
                error?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, color = ValidationError)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TechProofSecondaryButton(
                        text = stringResource(R.string.action_cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    TechProofPrimaryButton(
                        text = stringResource(R.string.action_save),
                        onClick = {
                            if (role.isBlank() || organization.isBlank()) {
                                error = "Please enter both role and organization."
                            } else {
                                onSave(
                                    initial.copy(
                                        role = role.trim(),
                                        organization = organization.trim(),
                                        employmentType = type,
                                        location = location.trim(),
                                        startDate = startDate.trim(),
                                        endDate = if (isCurrent) "" else endDate.trim(),
                                        isCurrent = isCurrent,
                                        responsibilities = responsibilities.trim(),
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "exp_save_button",
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// ACHIEVEMENTS & CERTIFICATIONS SECTION
// ---------------------------------------------------------------------------

@Composable
fun AchievementsSection(
    entries: List<AchievementEntry>,
    status: SectionStatus,
    onSave: (AchievementEntry) -> Unit,
    onDelete: (String) -> Unit,
) {
    var editing by remember { mutableStateOf<AchievementEntry?>(null) }

    SectionHeaderCard(
        section = CvSection.ACHIEVEMENTS,
        subtitle = "Verified certifications, awards, honors, and publications.",
        status = status,
    )

    if (entries.isEmpty()) {
        EmptySectionPlaceholder(
            title = "No achievements or certifications yet",
            description = "Add industry certificates, hackathon wins, scholarships, or publications.",
            icon = Icons.Outlined.WorkspacePremium,
            buttonText = stringResource(R.string.action_add_achievement),
            onAction = { editing = AchievementEntry() },
            buttonTestTag = "add_achievement_button",
        )
    } else {
        entries.forEach { ach ->
            TechProofCard(contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = SecondaryBackground,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.WorkspacePremium,
                                contentDescription = null,
                                tint = DeepTealPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ach.title.ifBlank { "Untitled Entry" },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        val meta = listOfNotNull(
                            ach.category.label,
                            ach.issuer.takeIf { it.isNotBlank() },
                            ach.issueDate.takeIf { it.isNotBlank() },
                        ).joinToString(" • ")
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepTealPrimary,
                        )
                        if (ach.credentialRef.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "ID / Ref: ${ach.credentialRef}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText,
                            )
                        }
                        if (ach.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = ach.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = { editing = ach }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.action_edit),
                                tint = DeepTealPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(onClick = { onDelete(ach.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = ValidationError,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
        TechProofPrimaryButton(
            text = stringResource(R.string.action_add_achievement),
            onClick = { editing = AchievementEntry() },
            leadingIcon = Icons.Outlined.Add,
            modifier = Modifier.fillMaxWidth(),
            testTag = "add_achievement_button",
        )
    }

    editing?.let { current ->
        AchievementEditorDialog(
            initial = current,
            onDismiss = { editing = null },
            onSave = {
                onSave(it)
                editing = null
            },
        )
    }
}

@Composable
private fun AchievementEditorDialog(
    initial: AchievementEntry,
    onDismiss: () -> Unit,
    onSave: (AchievementEntry) -> Unit,
) {
    var title by remember { mutableStateOf(initial.title) }
    var issuer by remember { mutableStateOf(initial.issuer) }
    var category by remember { mutableStateOf(initial.category) }
    var issueDate by remember { mutableStateOf(initial.issueDate) }
    var credentialRef by remember { mutableStateOf(initial.credentialRef) }
    var description by remember { mutableStateOf(initial.description) }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, BorderSlate),
            shadowElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DialogHeader(
                    title = if (initial.title.isBlank()) "Add Achievement" else "Edit Achievement",
                    onDismiss = onDismiss,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AchievementCategory.entries.forEach { cat ->
                        val selected = cat == category
                        Surface(
                            onClick = { category = cat },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) DeepTealPrimary else SecondaryBackground,
                            border = BorderStroke(1.dp, if (selected) DeepTealPrimary else BorderSlate),
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else DeepTealPrimary,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
                TechProofTextField(
                    value = title,
                    onValueChange = { title = it; error = null },
                    label = "Title *",
                    placeholder = "Enter award or certification name",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    testTag = "ach_title_input",
                )
                TechProofTextField(
                    value = issuer,
                    onValueChange = { issuer = it; error = null },
                    label = "Issuing Organization *",
                    placeholder = "Enter provider or institution",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TechProofTextField(
                        value = issueDate,
                        onValueChange = { issueDate = it },
                        label = "Issue Date",
                        placeholder = "e.g., Mar 2026",
                        modifier = Modifier.weight(1f),
                    )
                    TechProofTextField(
                        value = credentialRef,
                        onValueChange = { credentialRef = it },
                        label = "Credential ID",
                        placeholder = "Optional",
                        modifier = Modifier.weight(1f),
                    )
                }
                TechProofTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Notes (optional)",
                    placeholder = "Context, ranking, or distinction details",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                error?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, color = ValidationError)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TechProofSecondaryButton(
                        text = stringResource(R.string.action_cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    TechProofPrimaryButton(
                        text = stringResource(R.string.action_save),
                        onClick = {
                            if (title.isBlank() || issuer.isBlank()) {
                                error = "Please enter both title and issuing organization."
                            } else {
                                onSave(
                                    initial.copy(
                                        title = title.trim(),
                                        issuer = issuer.trim(),
                                        category = category,
                                        issueDate = issueDate.trim(),
                                        credentialRef = credentialRef.trim(),
                                        description = description.trim(),
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "ach_save_button",
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogHeader(
    title: String,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        IconButton(onClick = onDismiss) {
            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = SecondaryText)
        }
    }
}
