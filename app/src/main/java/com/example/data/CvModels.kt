package com.example.data

import java.util.UUID

enum class CvSection(val label: String, val fullTitle: String) {
    PERSONAL("Personal Info", "Personal Information"),
    EDUCATION("Education", "Education Background"),
    SKILLS("Skills", "Skills & Competencies"),
    PROJECTS("Projects", "Key Projects"),
    EXPERIENCE("Experience", "Internships & Experience"),
    ACHIEVEMENTS("Achievements", "Achievements & Certifications"),
}

enum class SectionStatus {
    COMPLETED,
    IN_PROGRESS,
    INCOMPLETE,
}

enum class SkillCategory(val label: String) {
    TECHNICAL("Technical"),
    TOOLS("Tools & Frameworks"),
    SOFT_SKILLS("Soft Skills"),
    LANGUAGES("Languages"),
}

enum class EmploymentType(val label: String) {
    INTERNSHIP("Internship"),
    FULL_TIME("Full-time"),
    PART_TIME("Part-time"),
    FREELANCE("Freelance"),
    CONTRACT("Contract"),
}

enum class AchievementCategory(val label: String) {
    CERTIFICATION("Certification"),
    ACHIEVEMENT("Achievement"),
    AWARD("Award"),
    PUBLICATION("Publication"),
}

enum class CvTemplateStyle(val label: String, val subtitle: String) {
    EXECUTIVE_TEAL("Executive Teal", "Strong deep-teal header band"),
    CORPORATE_MINIMAL("Corporate Minimal", "Clean rule lines & quiet elegance"),
    MODERN_SPLIT("Modern Split", "Soft blue sidebar contact column"),
}

enum class AppTab(val label: String) {
    DASHBOARD("Dashboard"),
    BUILDER("Builder"),
    PREVIEW("Preview"),
    ATS("ATS Score"),
}

data class DateOfBirth(
    val day: String = "",
    val month: String = "",
    val year: String = "",
) {
    val isEmpty: Boolean
        get() = day.isBlank() && month.isBlank() && year.isBlank()

    val isComplete: Boolean
        get() = day.isNotBlank() && month.isNotBlank() && year.isNotBlank()

    fun formatted(): String {
        if (!isComplete) return ""
        val d = day.trim().padStart(2, '0')
        val m = month.trim().padStart(2, '0')
        val y = year.trim()
        return "$d/$m/$y"
    }
}

data class PersonalInfo(
    val fullName: String = "",
    val professionalTitle: String = "",
    val email: String = "",
    val phone: String = "",
    val location: String = "",
    val linkedInUrl: String = "",
    val portfolioUrl: String = "",
    val dateOfBirth: DateOfBirth = DateOfBirth(),
    val summary: String = "",
)

data class EducationEntry(
    val id: String = UUID.randomUUID().toString(),
    val degree: String = "",
    val fieldOfStudy: String = "",
    val institution: String = "",
    val location: String = "",
    val startYear: String = "",
    val endYear: String = "",
    val isCurrent: Boolean = false,
    val grade: String = "",
    val highlights: String = "",
)

data class SkillItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val category: SkillCategory = SkillCategory.TECHNICAL,
)

data class ProjectEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val role: String = "",
    val techStack: String = "",
    val duration: String = "",
    val linkUrl: String = "",
    val description: String = "",
)

data class ExperienceEntry(
    val id: String = UUID.randomUUID().toString(),
    val role: String = "",
    val organization: String = "",
    val employmentType: EmploymentType = EmploymentType.INTERNSHIP,
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val isCurrent: Boolean = false,
    val responsibilities: String = "",
)

data class AchievementEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val issuer: String = "",
    val category: AchievementCategory = AchievementCategory.CERTIFICATION,
    val issueDate: String = "",
    val credentialRef: String = "",
    val description: String = "",
)

data class CvData(
    val personalInfo: PersonalInfo = PersonalInfo(),
    val educationList: List<EducationEntry> = emptyList(),
    val skillsList: List<SkillItem> = emptyList(),
    val projectsList: List<ProjectEntry> = emptyList(),
    val experienceList: List<ExperienceEntry> = emptyList(),
    val achievementsList: List<AchievementEntry> = emptyList(),
) {
    val hasAnyContent: Boolean
        get() = personalInfo.fullName.isNotBlank() ||
            personalInfo.professionalTitle.isNotBlank() ||
            personalInfo.email.isNotBlank() ||
            personalInfo.phone.isNotBlank() ||
            personalInfo.location.isNotBlank() ||
            personalInfo.summary.isNotBlank() ||
            !personalInfo.dateOfBirth.isEmpty ||
            educationList.isNotEmpty() ||
            skillsList.isNotEmpty() ||
            projectsList.isNotEmpty() ||
            experienceList.isNotEmpty() ||
            achievementsList.isNotEmpty()
}

data class SectionProgress(
    val section: CvSection,
    val status: SectionStatus,
    val fraction: Float,
    val summaryHint: String,
    val itemCount: Int,
)

data class AtsPillarScore(
    val section: CvSection,
    val title: String,
    val score: Int,
    val maxScore: Int,
    val note: String,
)

data class AtsFeedbackItem(
    val id: String,
    val section: CvSection,
    val title: String,
    val suggestion: String,
    val isPositive: Boolean,
    val priorityLabel: String,
)

data class AtsReport(
    val totalScore: Int,
    val tierLabel: String,
    val tierDescription: String,
    val pillars: List<AtsPillarScore>,
    val feedback: List<AtsFeedbackItem>,
)
