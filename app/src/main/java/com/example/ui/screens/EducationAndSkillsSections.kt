package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.CvSection
import com.example.data.EducationEntry
import com.example.data.SectionStatus
import com.example.data.SkillCategory
import com.example.data.SkillItem
import com.example.data.validateEducationYears
import com.example.ui.components.EmptySectionPlaceholder
import com.example.ui.components.SectionHeaderCard
import com.example.ui.components.TechProofCard
import com.example.ui.components.TechProofPrimaryButton
import com.example.ui.components.TechProofSecondaryButton
import com.example.ui.components.TechProofTextField
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DeepTealPrimary
import com.example.ui.theme.MainBackground
import com.example.ui.theme.SecondaryBackground
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.ValidationError

@Composable
fun EducationSection(
    entries: List<EducationEntry>,
    status: SectionStatus,
    onSave: (EducationEntry) -> Unit,
    onDelete: (String) -> Unit,
) {
    var editingEntry by remember { mutableStateOf<EducationEntry?>(null) }

    SectionHeaderCard(
        section = CvSection.EDUCATION,
        subtitle = "Degrees, diplomas, institutions, timelines, and academic honors.",
        status = status,
    )

    if (entries.isEmpty()) {
        EmptySectionPlaceholder(
            title = "No education records yet",
            description = "Add your university degree, school diploma, or specialized academic program.",
            icon = Icons.Outlined.School,
            buttonText = stringResource(R.string.action_add_education),
            onAction = { editingEntry = EducationEntry() },
            buttonTestTag = "add_education_button",
        )
    } else {
        entries.forEach { entry ->
            EducationCard(
                entry = entry,
                onEdit = { editingEntry = entry },
                onDelete = { onDelete(entry.id) },
            )
        }
        TechProofPrimaryButton(
            text = stringResource(R.string.action_add_education),
            onClick = { editingEntry = EducationEntry() },
            leadingIcon = Icons.Outlined.Add,
            modifier = Modifier.fillMaxWidth(),
            testTag = "add_education_button",
        )
    }

    editingEntry?.let { entry ->
        EducationEditorDialog(
            initial = entry,
            onDismiss = { editingEntry = null },
            onSave = { saved ->
                onSave(saved)
                editingEntry = null
            },
        )
    }
}

@Composable
private fun EducationCard(
    entry: EducationEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    TechProofCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(12.dp),
                color = SecondaryBackground,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = null,
                        tint = DeepTealPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                val title = listOfNotNull(
                    entry.degree.takeIf { it.isNotBlank() },
                    entry.fieldOfStudy.takeIf { it.isNotBlank() },
                ).joinToString(" in ").ifBlank { "Untitled Degree" }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (entry.institution.isNotBlank()) {
                    Text(
                        text = listOfNotNull(
                            entry.institution,
                            entry.location.takeIf { it.isNotBlank() },
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = DeepTealPrimary,
                    )
                }
                val years = listOfNotNull(
                    entry.startYear.takeIf { it.isNotBlank() },
                    if (entry.isCurrent) "Present" else entry.endYear.takeIf { it.isNotBlank() },
                ).joinToString(" – ")
                if (years.isNotBlank() || entry.grade.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = listOfNotNull(
                            years.takeIf { it.isNotBlank() },
                            entry.grade.takeIf { it.isNotBlank() }?.let { "Grade: $it" },
                        ).joinToString("  •  "),
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                    )
                }
                if (entry.highlights.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = entry.highlights,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                    )
                }
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.action_edit),
                        tint = DeepTealPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = onDelete) {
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

@Composable
private fun EducationEditorDialog(
    initial: EducationEntry,
    onDismiss: () -> Unit,
    onSave: (EducationEntry) -> Unit,
) {
    var degree by remember { mutableStateOf(initial.degree) }
    var field by remember { mutableStateOf(initial.fieldOfStudy) }
    var institution by remember { mutableStateOf(initial.institution) }
    var location by remember { mutableStateOf(initial.location) }
    var startYear by remember { mutableStateOf(initial.startYear) }
    var endYear by remember { mutableStateOf(initial.endYear) }
    var isCurrent by remember { mutableStateOf(initial.isCurrent) }
    var grade by remember { mutableStateOf(initial.grade) }
    var highlights by remember { mutableStateOf(initial.highlights) }
    var submitError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (initial.degree.isBlank() && initial.institution.isBlank()) {
                            "Add Education"
                        } else {
                            "Edit Education"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = SecondaryText)
                    }
                }

                TechProofTextField(
                    value = degree,
                    onValueChange = { degree = it; submitError = null },
                    label = "Degree / Program *",
                    placeholder = "e.g., B.Tech, B.Sc, M.Sc, Diploma",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    testTag = "edu_degree_input",
                )
                TechProofTextField(
                    value = field,
                    onValueChange = { field = it },
                    label = "Field of Study",
                    placeholder = "e.g., Computer Science",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                )
                TechProofTextField(
                    value = institution,
                    onValueChange = { institution = it; submitError = null },
                    label = "Institution / University *",
                    placeholder = "Enter institution name",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    testTag = "edu_institution_input",
                )
                TechProofTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = "Location",
                    placeholder = "City, Country",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TechProofTextField(
                        value = startYear,
                        onValueChange = { startYear = it.filter(Char::isDigit).take(4); submitError = null },
                        label = "Start Year",
                        placeholder = "YYYY",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    TechProofTextField(
                        value = if (isCurrent) "" else endYear,
                        onValueChange = { endYear = it.filter(Char::isDigit).take(4); submitError = null },
                        label = if (isCurrent) "Current" else "End / Expected",
                        placeholder = if (isCurrent) "Present" else "YYYY",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isCurrent,
                        onCheckedChange = { isCurrent = it; submitError = null },
                        colors = CheckboxDefaults.colors(checkedColor = DeepTealPrimary),
                    )
                    Text(
                        text = "Currently studying here",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                TechProofTextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = "GPA / Percentage (optional)",
                    placeholder = "e.g., 8.6 CGPA or 3.7/4.0",
                )
                TechProofTextField(
                    value = highlights,
                    onValueChange = { highlights = it },
                    label = "Relevant Coursework or Honors",
                    placeholder = "Key coursework, thesis, or distinctions",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )

                submitError?.let { msg ->
                    Text(text = msg, style = MaterialTheme.typography.bodySmall, color = ValidationError)
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TechProofSecondaryButton(
                        text = stringResource(R.string.action_cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    TechProofPrimaryButton(
                        text = stringResource(R.string.action_save),
                        onClick = {
                            val yearError = validateEducationYears(startYear, endYear, isCurrent)
                            when {
                                degree.isBlank() || institution.isBlank() -> {
                                    submitError = "Please enter both degree and institution."
                                }
                                yearError != null -> submitError = yearError
                                else -> onSave(
                                    initial.copy(
                                        degree = degree.trim(),
                                        fieldOfStudy = field.trim(),
                                        institution = institution.trim(),
                                        location = location.trim(),
                                        startYear = startYear.trim(),
                                        endYear = if (isCurrent) "" else endYear.trim(),
                                        isCurrent = isCurrent,
                                        grade = grade.trim(),
                                        highlights = highlights.trim(),
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "edu_save_button",
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsSection(
    skills: List<SkillItem>,
    status: SectionStatus,
    onAddSkill: (String, SkillCategory) -> Boolean,
    onDeleteSkill: (String) -> Unit,
) {
    var inputText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(SkillCategory.TECHNICAL) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    SectionHeaderCard(
        section = CvSection.SKILLS,
        subtitle = "Add your real technical, framework, soft, and language skills.",
        status = status,
    )

    TechProofCard(contentPadding = PaddingValues(18.dp)) {
        Text(
            text = "Category",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SkillCategory.entries.forEach { category ->
                val selected = category == selectedCategory
                Surface(
                    onClick = { selectedCategory = category },
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) DeepTealPrimary else SecondaryBackground,
                    border = BorderStroke(1.dp, if (selected) DeepTealPrimary else BorderSlate),
                ) {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) Color.White else DeepTealPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TechProofTextField(
                value = inputText,
                onValueChange = { inputText = it; feedbackMessage = null },
                label = "Skill Name",
                placeholder = "e.g., Kotlin, SQL, Leadership",
                leadingIcon = Icons.Outlined.Code,
                modifier = Modifier.weight(1f),
                testTag = "skill_name_input",
            )
            TechProofPrimaryButton(
                text = stringResource(R.string.action_add_skill),
                onClick = {
                    val added = onAddSkill(inputText, selectedCategory)
                    if (added) {
                        inputText = ""
                        feedbackMessage = null
                    } else {
                        feedbackMessage = if (inputText.isBlank()) {
                            "Type a skill name first."
                        } else {
                            "That skill is already added."
                        }
                    }
                },
                testTag = "add_skill_button",
            )
        }
        feedbackMessage?.let {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = it, style = MaterialTheme.typography.bodySmall, color = ValidationError)
        }
    }

    if (skills.isEmpty()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = SecondaryBackground,
            border = BorderStroke(1.dp, BorderSlate),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Code,
                    contentDescription = null,
                    tint = DeepTealPrimary,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No skills added yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Aim for 5–8 role-relevant keywords across multiple categories.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                )
            }
        }
    } else {
        SkillCategory.entries.forEach { category ->
            val group = skills.filter { it.category == category }
            if (group.isNotEmpty()) {
                TechProofCard(
                    containerColor = CardSurface,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepTealPrimary,
                        )
                        Text(
                            text = "${group.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryText,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        group.forEach { skill ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SecondaryBackground,
                                border = BorderStroke(1.dp, BorderSlate),
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = skill.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    IconButton(onClick = { onDeleteSkill(skill.id) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Remove ${skill.name}",
                                            tint = SecondaryText,
                                            modifier = Modifier.size(16.dp),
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
}
