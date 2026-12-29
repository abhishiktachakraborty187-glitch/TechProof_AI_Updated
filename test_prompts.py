
"""
TechProof AI - Plugin 2
Automated Testing and Regression Testing

Developer: Priyanshu Dixit
Group: 1

Purpose:
Test dynamic prompt generation, factual
preservation and rule-based CV validation.

No Gemini API calls are required.
"""

from copy import deepcopy

import pytest

from prompts import SYSTEM_PROMPT

from prompt_builder import (
    load_cv_data,
    build_summary_prompt,
    build_project_prompt,
    build_skills_prompt,
    build_full_cv_prompt,
    build_fact_check_prompt
)

from validator import (
    validate_cv,
    validate_numbers,
    validate_structure
)


# ==========================================
# TEST FIXTURES
# ==========================================

@pytest.fixture
def original_cv():

    return {
        "name": "Sample Student",

        "education": {
            "degree": "B.Tech",
            "branch": "Computer Science",
            "year": "3rd Year"
        },

        "target_role": "Machine Learning Intern",

        "professional_summary": (
            "Computer Science student interested "
            "in artificial intelligence."
        ),

        "skills": [
            "Python",
            "SQL",
            "Machine Learning",
            "Pandas",
            "Scikit-learn"
        ],

        "projects": [
            {
                "title": "Sentiment Analysis",
                "description": (
                    "Developed a sentiment analysis "
                    "project using Python and RoBERTa."
                ),
                "technologies": [
                    "Python",
                    "RoBERTa"
                ]
            }
        ],

        "internships": [],
        "certifications": [],
        "achievements": []
    }


@pytest.fixture
def valid_cv(original_cv):

    enhanced = deepcopy(original_cv)

    enhanced["skills"] = {
        "Technical Skills": (
            original_cv["skills"].copy()
        )
    }

    enhanced["professional_summary"] = (
        "Computer Science student with an "
        "interest in artificial intelligence."
    )

    return enhanced


# ==========================================
# PART A: PROMPT GENERATION TESTS
# ==========================================


# TEST 1: JSON DATA LOADING

def test_load_cv_data():

    data = load_cv_data()

    assert isinstance(data, dict)
    assert "skills" in data
    assert "projects" in data


# TEST 2: SYSTEM PROMPT

def test_system_prompt():

    assert isinstance(SYSTEM_PROMPT, str)
    assert SYSTEM_PROMPT.strip()


# TEST 3: SUMMARY PROMPT

def test_summary_prompt(original_cv):

    prompt = build_summary_prompt(original_cv)

    assert isinstance(prompt, str)
    assert original_cv["target_role"] in prompt
    assert "Python" in prompt


# TEST 4: PROJECT PROMPT

def test_project_prompt(original_cv):

    project = original_cv["projects"][0]

    prompt = build_project_prompt(
        project,
        original_cv["target_role"]
    )

    assert project["title"] in prompt
    assert project["description"] in prompt
    assert "RoBERTa" in prompt


# TEST 5: SKILLS PROMPT

def test_skills_prompt(original_cv):

    prompt = build_skills_prompt(
        original_cv["skills"]
    )

    assert "Python" in prompt
    assert "SQL" in prompt
    assert "Pandas" in prompt


# TEST 6: FULL CV PROMPT

def test_full_cv_prompt(original_cv):

    prompt = build_full_cv_prompt(original_cv)

    assert "professional_summary" in prompt
    assert "projects" in prompt
    assert "internships" in prompt

    # Personal identity should not be sent.
    assert original_cv["name"] not in prompt


# TEST 7: FACTUALITY REVIEW PROMPT

def test_fact_check_prompt(
    original_cv, valid_cv
):

    prompt = build_fact_check_prompt(
        original_cv,
        valid_cv
    )

    assert "original_cv" in prompt
    assert "enhanced_cv" in prompt


# ==========================================
# PART B: CV VALIDATION TESTS
# ==========================================


# TEST 8: VALID CV

def test_valid_cv(original_cv, valid_cv):

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is True
    assert report["total_issues"] == 0
    assert report["human_review_required"] is True


# TEST 9: FABRICATED TECHNICAL SKILL

def test_fabricated_skill(
    original_cv, valid_cv
):

    valid_cv["skills"]["Technical Skills"].append(
        "TensorFlow"
    )

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is False

    assert any(
        "tensorflow" in issue.lower()
        for issue in report["issues"]
    )


# TEST 10: MISSING ORIGINAL SKILL

def test_missing_skill(
    original_cv, valid_cv
):

    valid_cv["skills"]["Technical Skills"].remove(
        "Python"
    )

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is False

    assert any(
        "Original skill missing" in issue
        for issue in report["issues"]
    )


# TEST 11: FABRICATED NUMERICAL METRIC

def test_fabricated_metric(
    original_cv, valid_cv
):

    valid_cv["professional_summary"] += (
        " Achieved 98% accuracy."
    )

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is False

    assert any(
        "98%" in issue
        for issue in report["issues"]
    )


# TEST 12: FABRICATED PROJECT

def test_fabricated_project(
    original_cv, valid_cv
):

    valid_cv["projects"].append({
        "title": "Fake AI Project",
        "description": "Developed an AI system.",
        "technologies": ["TensorFlow"]
    })

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is False


# TEST 13: FABRICATED INTERNSHIP

def test_fabricated_internship(
    original_cv, valid_cv
):

    valid_cv["internships"].append({
        "company": "Example Company",
        "role": "AI Intern",
        "description": "Developed AI solutions."
    })

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is False


# TEST 14: FABRICATED CERTIFICATION

def test_fabricated_certification(
    original_cv, valid_cv
):

    valid_cv["certifications"].append(
        "Fake AI Certification"
    )

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is False


# TEST 15: FABRICATED ACHIEVEMENT

def test_fabricated_achievement(
    original_cv, valid_cv
):

    valid_cv["achievements"].append(
        "Won an international coding competition."
    )

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is False


# TEST 16: MODIFIED PERSONAL INFORMATION

def test_modified_name(
    original_cv, valid_cv
):

    valid_cv["name"] = "Different Student"

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is False


# TEST 17: MISSING REQUIRED JSON FIELD

def test_missing_required_field(valid_cv):

    del valid_cv["professional_summary"]

    issues = validate_structure(valid_cv)

    assert len(issues) > 0

    assert any(
        "professional_summary" in issue
        for issue in issues
    )


# TEST 18: INVALID JSON DATA TYPE

def test_invalid_data_type(valid_cv):

    valid_cv["projects"] = (
        "Invalid project data"
    )

    issues = validate_structure(valid_cv)

    assert len(issues) > 0


# TEST 19: SUPPORTED NUMERICAL CLAIM

def test_supported_number():

    original = {
        "description": "Achieved 85% accuracy."
    }

    enhanced = "Achieved an accuracy of 85%."

    issues = validate_numbers(
        original,
        enhanced
    )

    assert issues == []


# ==========================================
# PART C: REGRESSION TESTING
# ==========================================


# TEST 20: PROJECT MODEL PROMOTED TO SKILL

def test_project_model_not_promoted_to_skill(
    original_cv, valid_cv
):

    # RoBERTa exists in the project technologies,
    # but not in the original skills section.

    valid_cv["skills"]["Technical Skills"].append(
        "RoBERTa"
    )

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is False

    assert (
        "Unsupported technical skill: roberta"
        in report["issues"]
    )


# TEST 21: MODEL RETAINED IN PROJECT

def test_model_allowed_in_project(
    original_cv, valid_cv
):

    assert "RoBERTa" in (
        valid_cv["projects"][0]["technologies"]
    )

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is True


# TEST 22: CASE-INSENSITIVE SKILL COMPARISON

def test_skill_case_insensitivity(
    original_cv, valid_cv
):

    valid_cv["skills"] = {
        "Technical Skills": [
            skill.upper()
            for skill in original_cv["skills"]
        ]
    }

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is True


# TEST 23: EMPTY GENERATED SKILLS

def test_empty_generated_skills(
    original_cv, valid_cv
):

    valid_cv["skills"] = {}

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is False

    assert any(
        "Original skill missing" in issue
        for issue in report["issues"]
    )


# TEST 24: MODIFIED PROJECT TECHNOLOGIES

def test_modified_project_technology(
    original_cv, valid_cv
):

    valid_cv["projects"][0]["technologies"] = [
        "Fabricated Technology"
    ]

    report = validate_cv(
        original_cv, valid_cv
    )

    assert report["is_valid"] is False

    assert any(
        "Factual fields changed" in issue
        for issue in report["issues"]
    )