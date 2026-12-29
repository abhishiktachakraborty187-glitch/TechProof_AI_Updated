package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AchievementEntry
import com.example.data.AppTab
import com.example.data.AtsReport
import com.example.data.CvData
import com.example.data.CvRepository
import com.example.data.CvSection
import com.example.data.CvTemplateStyle
import com.example.data.DateOfBirth
import com.example.data.EducationEntry
import com.example.data.ExperienceEntry
import com.example.data.LocalCvDraftRepository
import com.example.data.PersonalInfo
import com.example.data.PersonalValidationErrors
import com.example.data.ProjectEntry
import com.example.data.SectionProgress
import com.example.data.SkillCategory
import com.example.data.SkillItem
import com.example.data.calculateAtsReport
import com.example.data.calculateOverallCompletion
import com.example.data.calculateSectionProgress
import com.example.data.validatePersonalInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CvUiState(
    val isLoading: Boolean = true,
    val showWelcome: Boolean = true,
    val currentTab: AppTab = AppTab.DASHBOARD,
    val activeBuilderSection: CvSection = CvSection.PERSONAL,
    val templateStyle: CvTemplateStyle = CvTemplateStyle.EXECUTIVE_TEAL,
    val cvData: CvData = CvData(),
    val personalErrors: PersonalValidationErrors = PersonalValidationErrors(),
    val sectionProgress: List<SectionProgress> = emptyList(),
    val overallCompletion: Float = 0f,
    val atsReport: AtsReport = calculateAtsReport(CvData()),
    val isDraftSavedHintVisible: Boolean = false,
)

class CvViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val repository: CvRepository = LocalCvDraftRepository(application)
    private var saveJob: Job? = null
    private var savedHintJob: Job? = null

    private val _uiState = MutableStateFlow(computeDerived(CvUiState()))
    val uiState: StateFlow<CvUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.loadDraft()
            _uiState.update { state ->
                computeDerived(
                    state.copy(
                        isLoading = false,
                        cvData = loaded,
                        showWelcome = !loaded.hasAnyContent,
                    )
                )
            }
        }
    }

    private fun computeDerived(state: CvUiState): CvUiState {
        val progress = calculateSectionProgress(state.cvData)
        return state.copy(
            personalErrors = validatePersonalInfo(state.cvData.personalInfo),
            sectionProgress = progress,
            overallCompletion = calculateOverallCompletion(progress),
            atsReport = calculateAtsReport(state.cvData),
        )
    }

    private fun updateCvData(transform: (CvData) -> CvData) {
        _uiState.update { state ->
            val updatedCv = transform(state.cvData)
            scheduleSave(updatedCv)
            computeDerived(state.copy(cvData = updatedCv))
        }
    }

    private fun scheduleSave(data: CvData) {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(350)
            repository.saveDraft(data)
            _uiState.update { it.copy(isDraftSavedHintVisible = true) }
            savedHintJob?.cancel()
            savedHintJob = viewModelScope.launch {
                delay(1800)
                _uiState.update { it.copy(isDraftSavedHintVisible = false) }
            }
        }
    }

    fun startBuilding() {
        _uiState.update {
            it.copy(
                showWelcome = false,
                currentTab = AppTab.BUILDER,
                activeBuilderSection = CvSection.PERSONAL,
            )
        }
    }

    fun openDashboard() {
        _uiState.update { it.copy(showWelcome = false, currentTab = AppTab.DASHBOARD) }
    }

    fun openWelcome() {
        _uiState.update { it.copy(showWelcome = true) }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(showWelcome = false, currentTab = tab) }
    }

    fun navigateToSection(section: CvSection) {
        _uiState.update {
            it.copy(
                showWelcome = false,
                currentTab = AppTab.BUILDER,
                activeBuilderSection = section,
            )
        }
    }

    fun selectBuilderSection(section: CvSection) {
        _uiState.update { it.copy(activeBuilderSection = section) }
    }

    fun goToNextSection() {
        val sections = CvSection.entries
        val currentIdx = sections.indexOf(_uiState.value.activeBuilderSection)
        if (currentIdx < sections.lastIndex) {
            selectBuilderSection(sections[currentIdx + 1])
        } else {
            selectTab(AppTab.PREVIEW)
        }
    }

    fun goToPreviousSection() {
        val sections = CvSection.entries
        val currentIdx = sections.indexOf(_uiState.value.activeBuilderSection)
        if (currentIdx > 0) {
            selectBuilderSection(sections[currentIdx - 1])
        }
    }

    fun selectTemplateStyle(style: CvTemplateStyle) {
        _uiState.update { it.copy(templateStyle = style) }
    }

    // Personal Info
    fun updatePersonalInfo(transform: (PersonalInfo) -> PersonalInfo) {
        updateCvData { cv -> cv.copy(personalInfo = transform(cv.personalInfo)) }
    }

    fun updateDateOfBirth(dob: DateOfBirth) {
        updatePersonalInfo { it.copy(dateOfBirth = dob) }
    }

    // Education
    fun upsertEducation(entry: EducationEntry) {
        updateCvData { cv ->
            val exists = cv.educationList.any { it.id == entry.id }
            val nextList = if (exists) {
                cv.educationList.map { if (it.id == entry.id) entry else it }
            } else {
                cv.educationList + entry
            }
            cv.copy(educationList = nextList)
        }
    }

    fun deleteEducation(id: String) {
        updateCvData { cv -> cv.copy(educationList = cv.educationList.filterNot { it.id == id }) }
    }

    // Skills
    fun addSkill(name: String, category: SkillCategory): Boolean {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return false
        val duplicate = _uiState.value.cvData.skillsList.any {
            it.name.equals(cleaned, ignoreCase = true)
        }
        if (duplicate) return false
        updateCvData { cv ->
            cv.copy(skillsList = cv.skillsList + SkillItem(name = cleaned, category = category))
        }
        return true
    }

    fun deleteSkill(id: String) {
        updateCvData { cv -> cv.copy(skillsList = cv.skillsList.filterNot { it.id == id }) }
    }

    // Projects
    fun upsertProject(entry: ProjectEntry) {
        updateCvData { cv ->
            val exists = cv.projectsList.any { it.id == entry.id }
            val nextList = if (exists) {
                cv.projectsList.map { if (it.id == entry.id) entry else it }
            } else {
                cv.projectsList + entry
            }
            cv.copy(projectsList = nextList)
        }
    }

    fun deleteProject(id: String) {
        updateCvData { cv -> cv.copy(projectsList = cv.projectsList.filterNot { it.id == id }) }
    }

    // Experience
    fun upsertExperience(entry: ExperienceEntry) {
        updateCvData { cv ->
            val exists = cv.experienceList.any { it.id == entry.id }
            val nextList = if (exists) {
                cv.experienceList.map { if (it.id == entry.id) entry else it }
            } else {
                cv.experienceList + entry
            }
            cv.copy(experienceList = nextList)
        }
    }

    fun deleteExperience(id: String) {
        updateCvData { cv -> cv.copy(experienceList = cv.experienceList.filterNot { it.id == id }) }
    }

    // Achievements
    fun upsertAchievement(entry: AchievementEntry) {
        updateCvData { cv ->
            val exists = cv.achievementsList.any { it.id == entry.id }
            val nextList = if (exists) {
                cv.achievementsList.map { if (it.id == entry.id) entry else it }
            } else {
                cv.achievementsList + entry
            }
            cv.copy(achievementsList = nextList)
        }
    }

    fun deleteAchievement(id: String) {
        updateCvData { cv -> cv.copy(achievementsList = cv.achievementsList.filterNot { it.id == id }) }
    }

    fun clearAllDraftData() {
        saveJob?.cancel()
        viewModelScope.launch { repository.clearDraft() }
        _uiState.update { state ->
            computeDerived(
                state.copy(
                    cvData = CvData(),
                    isDraftSavedHintVisible = false,
                )
            )
        }
    }
}
