package com.example.data

import java.util.Calendar
import java.util.Locale

data class PersonalValidationErrors(
    val fullNameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val dobError: String? = null,
    val urlError: String? = null,
) {
    val hasErrors: Boolean
        get() = fullNameError != null || emailError != null || phoneError != null ||
            dobError != null || urlError != null
}

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
private val PHONE_DIGITS_REGEX = Regex("^[+()\\-\\s0-9]{7,20}$")

fun validateDateOfBirth(dob: DateOfBirth): String? {
    if (dob.isEmpty) return null
    if (!dob.isComplete) return "Enter day, month, and year."
    val day = dob.day.trim().toIntOrNull() ?: return "Day must be a valid number."
    val month = dob.month.trim().toIntOrNull() ?: return "Month must be 1–12."
    val year = dob.year.trim().toIntOrNull() ?: return "Year must be 4 digits."
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    if (year < 1940 || year > currentYear - 12) {
        return "Enter a year between 1940 and ${currentYear - 12}."
    }
    if (month !in 1..12) return "Month must be between 1 and 12."
    val maxDay = when (month) {
        2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
    if (day !in 1..maxDay) return "Enter a valid day (1–$maxDay) for month $month."
    return null
}

fun validatePersonalInfo(info: PersonalInfo): PersonalValidationErrors {
    val emailError = when {
        info.email.isBlank() -> null
        !EMAIL_REGEX.matches(info.email.trim()) -> "Enter a valid email address."
        else -> null
    }
    val phoneError = when {
        info.phone.isBlank() -> null
        !PHONE_DIGITS_REGEX.matches(info.phone.trim()) ||
            info.phone.count { it.isDigit() } < 7 -> "Enter a valid phone number."
        else -> null
    }
    val urlError = when {
        info.linkedInUrl.isNotBlank() && !isValidLooseUrl(info.linkedInUrl) ->
            "Include a valid domain (e.g., linkedin.com/in/name)."
        info.portfolioUrl.isNotBlank() && !isValidLooseUrl(info.portfolioUrl) ->
            "Include a valid portfolio domain or URL."
        else -> null
    }
    return PersonalValidationErrors(
        emailError = emailError,
        phoneError = phoneError,
        dobError = validateDateOfBirth(info.dateOfBirth),
        urlError = urlError,
    )
}

fun isValidLooseUrl(raw: String): Boolean {
    val value = raw.trim()
    if (value.isBlank()) return true
    return value.contains('.') && !value.contains(' ')
}

fun validateEducationYears(startYear: String, endYear: String, isCurrent: Boolean): String? {
    val start = startYear.trim().toIntOrNull()
    if (startYear.isNotBlank() && (start == null || start !in 1950..2040)) {
        return "Enter a valid 4-digit start year."
    }
    if (!isCurrent && endYear.isNotBlank()) {
        val end = endYear.trim().toIntOrNull()
        if (end == null || end !in 1950..2045) {
            return "Enter a valid 4-digit end year."
        }
        if (start != null && end < start) {
            return "End year cannot be earlier than start year."
        }
    }
    return null
}

fun calculateSectionProgress(cv: CvData): List<SectionProgress> {
    val p = cv.personalInfo
    val validation = validatePersonalInfo(p)
    val personalFields = listOf(
        p.fullName.isNotBlank(),
        p.professionalTitle.isNotBlank(),
        p.email.isNotBlank() && validation.emailError == null,
        p.phone.isNotBlank() && validation.phoneError == null,
        p.location.isNotBlank(),
        p.dateOfBirth.isComplete && validation.dobError == null,
        p.summary.trim().length >= 30,
    )
    val personalCount = personalFields.count { it }
    val personalFraction = personalCount / personalFields.size.toFloat()
    val personalStatus = when {
        personalCount >= 5 && p.fullName.isNotBlank() && p.email.isNotBlank() && !validation.hasErrors ->
            SectionStatus.COMPLETED
        personalCount > 0 -> SectionStatus.IN_PROGRESS
        else -> SectionStatus.INCOMPLETE
    }
    val personalHint = when (personalStatus) {
        SectionStatus.COMPLETED -> "Identity & contact verified"
        SectionStatus.IN_PROGRESS -> "$personalCount of ${personalFields.size} key details added"
        SectionStatus.INCOMPLETE -> "Add name, contact & DOB"
    }

    val eduCount = cv.educationList.size
    val eduValid = cv.educationList.any { it.degree.isNotBlank() && it.institution.isNotBlank() }
    val eduStatus = when {
        eduValid -> SectionStatus.COMPLETED
        eduCount > 0 -> SectionStatus.IN_PROGRESS
        else -> SectionStatus.INCOMPLETE
    }
    val eduHint = when (eduCount) {
        0 -> "Add your degree or program"
        1 -> "1 education record added"
        else -> "$eduCount education records added"
    }

    val skillCount = cv.skillsList.size
    val skillStatus = when {
        skillCount >= 4 -> SectionStatus.COMPLETED
        skillCount > 0 -> SectionStatus.IN_PROGRESS
        else -> SectionStatus.INCOMPLETE
    }
    val skillFraction = (skillCount / 6f).coerceIn(0f, 1f)
    val skillHint = when {
        skillCount == 0 -> "Add technical & soft skills"
        skillCount < 4 -> "$skillCount added (aim for 4+)"
        else -> "$skillCount skills added"
    }

    val projCount = cv.projectsList.size
    val projComplete = cv.projectsList.any {
        it.title.isNotBlank() && it.description.trim().length >= 25
    }
    val projStatus = when {
        projComplete -> SectionStatus.COMPLETED
        projCount > 0 -> SectionStatus.IN_PROGRESS
        else -> SectionStatus.INCOMPLETE
    }
    val projFraction = when {
        projComplete && projCount >= 2 -> 1f
        projComplete -> 0.85f
        projCount > 0 -> 0.45f
        else -> 0f
    }
    val projHint = when (projCount) {
        0 -> "Showcase academic or personal work"
        1 -> "1 project added"
        else -> "$projCount projects added"
    }

    val expCount = cv.experienceList.size
    val expComplete = cv.experienceList.any {
        it.role.isNotBlank() && it.organization.isNotBlank() && it.responsibilities.trim().length >= 20
    }
    val expStatus = when {
        expComplete -> SectionStatus.COMPLETED
        expCount > 0 -> SectionStatus.IN_PROGRESS
        else -> SectionStatus.INCOMPLETE
    }
    val expFraction = when {
        expComplete -> 1f
        expCount > 0 -> 0.5f
        else -> 0f
    }
    val expHint = when (expCount) {
        0 -> "Add internships or roles"
        1 -> "1 experience entry added"
        else -> "$expCount experience entries added"
    }

    val achCount = cv.achievementsList.size
    val achComplete = cv.achievementsList.any { it.title.isNotBlank() && it.issuer.isNotBlank() }
    val achStatus = when {
        achComplete -> SectionStatus.COMPLETED
        achCount > 0 -> SectionStatus.IN_PROGRESS
        else -> SectionStatus.INCOMPLETE
    }
    val achFraction = when {
        achComplete -> 1f
        achCount > 0 -> 0.5f
        else -> 0f
    }
    val achHint = when (achCount) {
        0 -> "Add awards or certifications"
        1 -> "1 entry added"
        else -> "$achCount entries added"
    }

    return listOf(
        SectionProgress(CvSection.PERSONAL, personalStatus, personalFraction, personalHint, personalCount),
        SectionProgress(CvSection.EDUCATION, eduStatus, if (eduValid) 1f else if (eduCount > 0) 0.5f else 0f, eduHint, eduCount),
        SectionProgress(CvSection.SKILLS, skillStatus, skillFraction, skillHint, skillCount),
        SectionProgress(CvSection.PROJECTS, projStatus, projFraction, projHint, projCount),
        SectionProgress(CvSection.EXPERIENCE, expStatus, expFraction, expHint, expCount),
        SectionProgress(CvSection.ACHIEVEMENTS, achStatus, achFraction, achHint, achCount),
    )
}

fun calculateOverallCompletion(progressList: List<SectionProgress>): Float {
    if (progressList.isEmpty()) return 0f
    return progressList.map { it.fraction }.average().toFloat().coerceIn(0f, 1f)
}

fun calculateAtsReport(cv: CvData): AtsReport {
    val p = cv.personalInfo
    val validation = validatePersonalInfo(p)

    // 1. Contact & Identity (20 pts)
    var contactScore = 0
    if (p.fullName.isNotBlank()) contactScore += 4
    if (p.professionalTitle.isNotBlank()) contactScore += 3
    if (p.email.isNotBlank() && validation.emailError == null) contactScore += 4
    if (p.phone.isNotBlank() && validation.phoneError == null) contactScore += 2
    if (p.location.isNotBlank()) contactScore += 2
    if (p.linkedInUrl.isNotBlank() || p.portfolioUrl.isNotBlank()) contactScore += 2
    if (p.summary.trim().length >= 50) contactScore += 3
    else if (p.summary.isNotBlank()) contactScore += 1
    contactScore = contactScore.coerceAtMost(20)

    // 2. Education (15 pts)
    var eduScore = 0
    if (cv.educationList.isNotEmpty()) {
        eduScore += 7
        val rich = cv.educationList.any {
            it.degree.isNotBlank() && it.institution.isNotBlank() && it.startYear.isNotBlank()
        }
        if (rich) eduScore += 5
        if (cv.educationList.any { it.grade.isNotBlank() || it.highlights.isNotBlank() }) eduScore += 3
    }
    eduScore = eduScore.coerceAtMost(15)

    // 3. Skills (20 pts)
    val skillCount = cv.skillsList.size
    val categoryDiversity = cv.skillsList.map { it.category }.distinct().size
    var skillsScore = when {
        skillCount >= 8 -> 16
        skillCount >= 5 -> 12
        skillCount >= 3 -> 8
        skillCount >= 1 -> 4
        else -> 0
    }
    if (categoryDiversity >= 3) skillsScore += 4
    else if (categoryDiversity == 2) skillsScore += 2
    skillsScore = skillsScore.coerceAtMost(20)

    // 4. Projects (15 pts)
    var projectsScore = 0
    if (cv.projectsList.isNotEmpty()) {
        projectsScore += 5
        if (cv.projectsList.size >= 2) projectsScore += 3
        if (cv.projectsList.any { it.techStack.isNotBlank() }) projectsScore += 3
        if (cv.projectsList.any { it.description.trim().length >= 50 }) projectsScore += 4
        else if (cv.projectsList.any { it.description.isNotBlank() }) projectsScore += 2
    }
    projectsScore = projectsScore.coerceAtMost(15)

    // 5. Experience & Internships (20 pts)
    var expScore = 0
    if (cv.experienceList.isNotEmpty()) {
        expScore += 8
        if (cv.experienceList.size >= 2) expScore += 3
        if (cv.experienceList.any { it.startDate.isNotBlank() }) expScore += 3
        val hasMetrics = cv.experienceList.any {
            Regex("\\d+").containsMatchIn(it.responsibilities)
        }
        if (cv.experienceList.any { it.responsibilities.trim().length >= 50 }) expScore += 4
        if (hasMetrics) expScore += 2
    }
    expScore = expScore.coerceAtMost(20)

    // 6. Achievements & Certifications (10 pts)
    var achScore = 0
    if (cv.achievementsList.isNotEmpty()) {
        achScore += 5
        if (cv.achievementsList.any { it.issuer.isNotBlank() && it.issueDate.isNotBlank() }) achScore += 3
        if (cv.achievementsList.size >= 2) achScore += 2
    }
    achScore = achScore.coerceAtMost(10)

    val total = (contactScore + eduScore + skillsScore + projectsScore + expScore + achScore)
        .coerceIn(0, 100)

    val (tierLabel, tierDesc) = when {
        total == 0 -> "Not Started" to "Begin adding your real CV details to calculate your live readiness score."
        total < 40 -> "Getting Started" to "Core sections are still missing. Complete Personal Info, Education, and Skills first."
        total < 65 -> "Developing" to "A solid base is forming. Add detailed project impact and internship outcomes."
        total < 85 -> "Strong" to "Well-structured profile. Tighten quantifiable results and credential details."
        else -> "Interview Ready" to "Comprehensive, ATS-friendly structure across all major career sections."
    }

    val pillars = listOf(
        AtsPillarScore(CvSection.PERSONAL, "Contact & Identity", contactScore, 20, "Name, headline, valid contact & summary"),
        AtsPillarScore(CvSection.EDUCATION, "Education", eduScore, 15, "Degree, institution, dates & honors"),
        AtsPillarScore(CvSection.SKILLS, "Skills & Keywords", skillsScore, 20, "Keyword breadth & category balance"),
        AtsPillarScore(CvSection.PROJECTS, "Projects", projectsScore, 15, "Tech stack, scope & clear outcomes"),
        AtsPillarScore(CvSection.EXPERIENCE, "Experience", expScore, 20, "Roles, dates & measurable impact"),
        AtsPillarScore(CvSection.ACHIEVEMENTS, "Achievements & Certs", achScore, 10, "Verified awards & credentials"),
    )

    val feedback = mutableListOf<AtsFeedbackItem>()

    if (p.fullName.isBlank() || p.email.isBlank() || validation.emailError != null) {
        feedback += AtsFeedbackItem(
            id = "fb_contact",
            section = CvSection.PERSONAL,
            title = "Complete core contact details",
            suggestion = "Recruiters and ATS parsers require your full name, a valid email address, and a clear role headline.",
            isPositive = false,
            priorityLabel = "High",
        )
    } else if (p.summary.trim().length < 50) {
        feedback += AtsFeedbackItem(
            id = "fb_summary",
            section = CvSection.PERSONAL,
            title = "Strengthen your executive summary",
            suggestion = "Write 2–3 concise sentences summarizing your domain focus and career goal (50+ characters).",
            isPositive = false,
            priorityLabel = "Medium",
        )
    } else {
        feedback += AtsFeedbackItem(
            id = "fb_contact_ok",
            section = CvSection.PERSONAL,
            title = "Strong identity header",
            suggestion = "Contact information and executive summary meet ATS parsing best practices.",
            isPositive = true,
            priorityLabel = "Passed",
        )
    }

    if (cv.educationList.isEmpty()) {
        feedback += AtsFeedbackItem(
            id = "fb_edu",
            section = CvSection.EDUCATION,
            title = "Add your education background",
            suggestion = "Include your degree, institution, and graduation year so recruiters can verify eligibility.",
            isPositive = false,
            priorityLabel = "High",
        )
    } else {
        feedback += AtsFeedbackItem(
            id = "fb_edu_ok",
            section = CvSection.EDUCATION,
            title = "Education section populated",
            suggestion = "${cv.educationList.size} education ${if (cv.educationList.size == 1) "entry" else "entries"} structured clearly for ATS extraction.",
            isPositive = true,
            priorityLabel = "Passed",
        )
    }

    if (skillCount < 5) {
        feedback += AtsFeedbackItem(
            id = "fb_skills",
            section = CvSection.SKILLS,
            title = "Expand role-relevant skill keywords",
            suggestion = "Add at least 5–8 concrete skills across Technical, Tools, Soft Skills, or Languages.",
            isPositive = false,
            priorityLabel = if (skillCount == 0) "High" else "Medium",
        )
    } else if (categoryDiversity < 2) {
        feedback += AtsFeedbackItem(
            id = "fb_skills_div",
            section = CvSection.SKILLS,
            title = "Diversify skill categories",
            suggestion = "Tagging skills across multiple categories improves clarity for hiring managers.",
            isPositive = false,
            priorityLabel = "Low",
        )
    } else {
        feedback += AtsFeedbackItem(
            id = "fb_skills_ok",
            section = CvSection.SKILLS,
            title = "Balanced skill keyword coverage",
            suggestion = "$skillCount skills organized across $categoryDiversity categories.",
            isPositive = true,
            priorityLabel = "Passed",
        )
    }

    if (cv.projectsList.isEmpty()) {
        feedback += AtsFeedbackItem(
            id = "fb_proj",
            section = CvSection.PROJECTS,
            title = "Showcase hands-on projects",
            suggestion = "List projects with the tech stack used and the problem each project solved.",
            isPositive = false,
            priorityLabel = "Medium",
        )
    } else if (cv.projectsList.none { it.techStack.isNotBlank() }) {
        feedback += AtsFeedbackItem(
            id = "fb_proj_stack",
            section = CvSection.PROJECTS,
            title = "Specify project tech stack",
            suggestion = "Adding languages or tools inside projects reinforces your core skill keywords.",
            isPositive = false,
            priorityLabel = "Medium",
        )
    }

    if (cv.experienceList.isEmpty()) {
        feedback += AtsFeedbackItem(
            id = "fb_exp",
            section = CvSection.EXPERIENCE,
            title = "Add internships or work experience",
            suggestion = "Include practical roles, freelance work, or research positions with action-driven descriptions.",
            isPositive = false,
            priorityLabel = "High",
        )
    } else if (cv.experienceList.none { Regex("\\d+").containsMatchIn(it.responsibilities) }) {
        feedback += AtsFeedbackItem(
            id = "fb_exp_metrics",
            section = CvSection.EXPERIENCE,
            title = "Quantify experience outcomes",
            suggestion = "Add real numbers (time saved, users reached, efficiency gains) to strengthen recruiter impact.",
            isPositive = false,
            priorityLabel = "Medium",
        )
    }

    if (cv.achievementsList.isEmpty()) {
        feedback += AtsFeedbackItem(
            id = "fb_ach",
            section = CvSection.ACHIEVEMENTS,
            title = "Include certifications or awards",
            suggestion = "Verified credentials and honors differentiate your profile in competitive shortlists.",
            isPositive = false,
            priorityLabel = "Low",
        )
    }

    return AtsReport(
        totalScore = total,
        tierLabel = tierLabel,
        tierDescription = tierDesc,
        pillars = pillars,
        feedback = feedback,
    )
}

fun formatCvAsPlainText(cv: CvData): String {
    if (!cv.hasAnyContent) return ""
    val sb = StringBuilder()
    val p = cv.personalInfo

    if (p.fullName.isNotBlank()) sb.appendLine(p.fullName.uppercase(Locale.getDefault()))
    if (p.professionalTitle.isNotBlank()) sb.appendLine(p.professionalTitle)

    val contactParts = listOfNotNull(
        p.email.takeIf { it.isNotBlank() },
        p.phone.takeIf { it.isNotBlank() },
        p.location.takeIf { it.isNotBlank() },
        p.linkedInUrl.takeIf { it.isNotBlank() },
        p.portfolioUrl.takeIf { it.isNotBlank() },
    )
    if (contactParts.isNotEmpty()) sb.appendLine(contactParts.joinToString(" | "))
    if (p.dateOfBirth.isComplete) sb.appendLine("Date of Birth: ${p.dateOfBirth.formatted()}")

    if (p.summary.isNotBlank()) {
        sb.appendLine()
        sb.appendLine("SUMMARY")
        sb.appendLine(p.summary.trim())
    }

    if (cv.experienceList.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("EXPERIENCE & INTERNSHIPS")
        cv.experienceList.forEach { exp ->
            val range = listOfNotNull(
                exp.startDate.takeIf { it.isNotBlank() },
                if (exp.isCurrent) "Present" else exp.endDate.takeIf { it.isNotBlank() },
            ).joinToString(" – ")
            val header = listOfNotNull(
                exp.role.takeIf { it.isNotBlank() },
                exp.organization.takeIf { it.isNotBlank() },
            ).joinToString(" — ")
            sb.appendLine("• $header${if (range.isNotBlank()) " ($range)" else ""}")
            if (exp.location.isNotBlank()) sb.appendLine("  ${exp.location} • ${exp.employmentType.label}")
            if (exp.responsibilities.isNotBlank()) sb.appendLine("  ${exp.responsibilities.trim()}")
        }
    }

    if (cv.projectsList.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("PROJECTS")
        cv.projectsList.forEach { proj ->
            val titleLine = listOfNotNull(
                proj.title.takeIf { it.isNotBlank() },
                proj.duration.takeIf { it.isNotBlank() },
            ).joinToString(" — ")
            sb.appendLine("• $titleLine")
            if (proj.techStack.isNotBlank()) sb.appendLine("  Stack: ${proj.techStack}")
            if (proj.description.isNotBlank()) sb.appendLine("  ${proj.description.trim()}")
            if (proj.linkUrl.isNotBlank()) sb.appendLine("  Link: ${proj.linkUrl}")
        }
    }

    if (cv.educationList.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("EDUCATION")
        cv.educationList.forEach { edu ->
            val degreeLine = listOfNotNull(
                edu.degree.takeIf { it.isNotBlank() },
                edu.fieldOfStudy.takeIf { it.isNotBlank() },
            ).joinToString(" in ")
            val years = listOfNotNull(
                edu.startYear.takeIf { it.isNotBlank() },
                if (edu.isCurrent) "Present" else edu.endYear.takeIf { it.isNotBlank() },
            ).joinToString(" – ")
            sb.appendLine("• $degreeLine${if (years.isNotBlank()) " ($years)" else ""}")
            val inst = listOfNotNull(
                edu.institution.takeIf { it.isNotBlank() },
                edu.location.takeIf { it.isNotBlank() },
            ).joinToString(", ")
            if (inst.isNotBlank()) sb.appendLine("  $inst")
            if (edu.grade.isNotBlank()) sb.appendLine("  Grade: ${edu.grade}")
            if (edu.highlights.isNotBlank()) sb.appendLine("  ${edu.highlights.trim()}")
        }
    }

    if (cv.skillsList.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("SKILLS")
        SkillCategory.entries.forEach { category ->
            val items = cv.skillsList.filter { it.category == category }.map { it.name }
            if (items.isNotEmpty()) {
                sb.appendLine("${category.label}: ${items.joinToString(", ")}")
            }
        }
    }

    if (cv.achievementsList.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("ACHIEVEMENTS & CERTIFICATIONS")
        cv.achievementsList.forEach { ach ->
            val meta = listOfNotNull(
                ach.issuer.takeIf { it.isNotBlank() },
                ach.issueDate.takeIf { it.isNotBlank() },
            ).joinToString(", ")
            sb.appendLine("• ${ach.title}${if (meta.isNotBlank()) " — $meta" else ""}")
            if (ach.description.isNotBlank()) sb.appendLine("  ${ach.description.trim()}")
        }
    }

    return sb.toString().trim()
}
