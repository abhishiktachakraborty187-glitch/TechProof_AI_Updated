package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CvSection
import com.example.data.DateOfBirth
import com.example.data.PersonalInfo
import com.example.data.PersonalValidationErrors
import com.example.data.SectionStatus
import com.example.ui.components.SectionHeaderCard
import com.example.ui.components.TechProofCard
import com.example.ui.components.TechProofTextField
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DeepTealPrimary
import com.example.ui.theme.SecondaryBackground
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.ValidationError
import java.util.Calendar

@Composable
fun PersonalInfoSection(
    info: PersonalInfo,
    errors: PersonalValidationErrors,
    status: SectionStatus,
    onUpdate: ((PersonalInfo) -> PersonalInfo) -> Unit,
    onUpdateDob: (DateOfBirth) -> Unit,
) {
    val context = LocalContext.current

    fun openDatePicker() {
        val cal = Calendar.getInstance()
        val initialYear = info.dateOfBirth.year.toIntOrNull()?.takeIf { it in 1940..2020 }
            ?: (cal.get(Calendar.YEAR) - 21)
        val initialMonth = (info.dateOfBirth.month.toIntOrNull()?.minus(1))?.takeIf { it in 0..11 }
            ?: cal.get(Calendar.MONTH)
        val initialDay = info.dateOfBirth.day.toIntOrNull()?.takeIf { it in 1..31 }
            ?: cal.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(
            context,
            { _, year, monthZeroBased, dayOfMonth ->
                onUpdateDob(
                    DateOfBirth(
                        day = dayOfMonth.toString().padStart(2, '0'),
                        month = (monthZeroBased + 1).toString().padStart(2, '0'),
                        year = year.toString(),
                    )
                )
            },
            initialYear,
            initialMonth,
            initialDay,
        ).apply {
            datePicker.maxDate = Calendar.getInstance().timeInMillis
        }.show()
    }

    SectionHeaderCard(
        section = CvSection.PERSONAL,
        subtitle = "Core identity, contact details, date of birth, and summary.",
        status = status,
    )

    // Primary Identity Card
    TechProofCard(contentPadding = PaddingValues(18.dp)) {
        Text(
            text = "Identity & Headline",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(14.dp))
        TechProofTextField(
            value = info.fullName,
            onValueChange = { v -> onUpdate { it.copy(fullName = v) } },
            label = "Full Name *",
            placeholder = "Enter your full name",
            leadingIcon = Icons.Outlined.Person,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            testTag = "input_full_name",
        )
        Spacer(modifier = Modifier.height(14.dp))
        TechProofTextField(
            value = info.professionalTitle,
            onValueChange = { v -> onUpdate { it.copy(professionalTitle = v) } },
            label = "Target Role / Professional Title",
            placeholder = "e.g., Software Engineering Graduate",
            leadingIcon = Icons.Outlined.Badge,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            testTag = "input_professional_title",
        )
    }

    // Contact Details Card
    TechProofCard(contentPadding = PaddingValues(18.dp)) {
        Text(
            text = "Contact Information",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(14.dp))
        TechProofTextField(
            value = info.email,
            onValueChange = { v -> onUpdate { it.copy(email = v) } },
            label = "Email Address *",
            placeholder = "Enter your email address",
            leadingIcon = Icons.Outlined.Email,
            errorMessage = errors.emailError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            testTag = "input_email",
        )
        Spacer(modifier = Modifier.height(14.dp))
        TechProofTextField(
            value = info.phone,
            onValueChange = { v -> onUpdate { it.copy(phone = v) } },
            label = "Phone Number",
            placeholder = "Enter phone with country code",
            leadingIcon = Icons.Outlined.Phone,
            errorMessage = errors.phoneError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            testTag = "input_phone",
        )
        Spacer(modifier = Modifier.height(14.dp))
        TechProofTextField(
            value = info.location,
            onValueChange = { v -> onUpdate { it.copy(location = v) } },
            label = "City & Country",
            placeholder = "Enter current city and country",
            leadingIcon = Icons.Outlined.LocationOn,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            testTag = "input_location",
        )
        Spacer(modifier = Modifier.height(14.dp))
        TechProofTextField(
            value = info.linkedInUrl,
            onValueChange = { v -> onUpdate { it.copy(linkedInUrl = v) } },
            label = "LinkedIn Profile",
            placeholder = "linkedin.com/in/your-profile",
            leadingIcon = Icons.Outlined.Link,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            testTag = "input_linkedin",
        )
        Spacer(modifier = Modifier.height(14.dp))
        TechProofTextField(
            value = info.portfolioUrl,
            onValueChange = { v -> onUpdate { it.copy(portfolioUrl = v) } },
            label = "GitHub / Portfolio URL",
            placeholder = "github.com/username or website",
            leadingIcon = Icons.Outlined.Language,
            errorMessage = errors.urlError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            testTag = "input_portfolio",
        )
    }

    // Dedicated Date of Birth Card (Soft tinted sub-card + structured DD / MM / YYYY inputs + native picker)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (errors.dobError != null) ValidationError else BorderSlate,
        ),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Date of Birth",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Use the numeric fields or pick from calendar",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                    )
                }
                OutlinedButton(
                    onClick = ::openDatePicker,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSlate),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SecondaryBackground,
                        contentColor = DeepTealPrimary,
                    ),
                    modifier = Modifier.testTag("dob_picker_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = "Open date picker",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SecondaryBackground,
                border = BorderStroke(1.dp, BorderSlate),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TechProofTextField(
                        value = info.dateOfBirth.day,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() }.take(2)
                            onUpdateDob(info.dateOfBirth.copy(day = filtered))
                        },
                        label = "Day",
                        placeholder = "DD",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        testTag = "input_dob_day",
                    )
                    TechProofTextField(
                        value = info.dateOfBirth.month,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() }.take(2)
                            onUpdateDob(info.dateOfBirth.copy(month = filtered))
                        },
                        label = "Month",
                        placeholder = "MM",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        testTag = "input_dob_month",
                    )
                    TechProofTextField(
                        value = info.dateOfBirth.year,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() }.take(4)
                            onUpdateDob(info.dateOfBirth.copy(year = filtered))
                        },
                        label = "Year",
                        placeholder = "YYYY",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.35f),
                        testTag = "input_dob_year",
                    )
                }
            }

            if (errors.dobError != null) {
                Text(
                    text = errors.dobError,
                    style = MaterialTheme.typography.bodySmall,
                    color = ValidationError,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp),
                )
            } else if (info.dateOfBirth.isComplete) {
                Text(
                    text = "Formatted: ${info.dateOfBirth.formatted()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DeepTealPrimary,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp),
                )
            }
        }
    }

    // Executive Summary Card
    TechProofCard(contentPadding = PaddingValues(18.dp)) {
        val length = info.summary.trim().length
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Professional Summary",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "$length chars",
                style = MaterialTheme.typography.labelSmall,
                color = if (length >= 50) DeepTealPrimary else SecondaryText,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        TechProofTextField(
            value = info.summary,
            onValueChange = { v -> onUpdate { it.copy(summary = v) } },
            label = "Career Overview",
            placeholder = "Summarize your background, strengths, and target opportunity in 2–3 concise sentences.",
            helperText = "Aim for 50+ characters tailored to your desired role.",
            singleLine = false,
            minLines = 4,
            maxLines = 8,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            testTag = "input_summary",
        )
    }
}
