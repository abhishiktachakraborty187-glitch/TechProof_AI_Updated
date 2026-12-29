
"""
TechProof AI - Plugin 2
AI Output Validation Module

Developer: Priyanshu Dixit
Group: 1

Purpose:
Perform rule-based validation of AI-enhanced
CV content and detect unsupported information.
"""

import json
import re


# ==========================================
# 1. NORMALISE TEXT
# ==========================================

def normalize_text(text):
    return " ".join(
        str(text).strip().casefold().split()
    )


# ==========================================
# 2. FLATTEN TECHNICAL SKILLS
# ==========================================

def flatten_skills(skills):

    result = set()

    if isinstance(skills, list):

        for skill in skills:

            if not isinstance(skill, str):
                raise ValueError(
                    "Each skill must be a string."
                )

            result.add(normalize_text(skill))

    elif isinstance(skills, dict):

        for category_skills in skills.values():

            if not isinstance(category_skills, list):
                raise ValueError(
                    "Skill categories must contain lists."
                )

            result.update(
                flatten_skills(category_skills)
            )

    else:
        raise ValueError(
            "Skills must be a list or dictionary."
        )

    return result


# ==========================================
# 3. VALIDATE TECHNICAL SKILLS
# ==========================================

def validate_skills(original_cv, enhanced_cv):

    original_skills = flatten_skills(
        original_cv.get("skills", [])
    )

    enhanced_skills = flatten_skills(
        enhanced_cv.get("skills", {})
    )

    issues = []

    unsupported = enhanced_skills - original_skills
    missing = original_skills - enhanced_skills

    for skill in sorted(unsupported):
        issues.append(
            f"Unsupported technical skill: {skill}"
        )

    for skill in sorted(missing):
        issues.append(
            f"Original skill missing: {skill}"
        )

    return issues


# ==========================================
# 4. EXTRACT NUMERICAL CLAIMS
# ==========================================

def extract_numbers(text):

    pattern = (
        r"(?<!\w)\d+(?:[.,]\d+)*"
        r"(?:\s*%)?"
    )

    return {
        number.replace(" ", "").replace(",", "")
        for number in re.findall(
            pattern, str(text)
        )
    }


# ==========================================
# 5. VALIDATE NUMERICAL CLAIMS
# ==========================================

def validate_numbers(original_data, enhanced_text):

    original_text = json.dumps(
        original_data,
        ensure_ascii=False
    )

    original_numbers = extract_numbers(
        original_text
    )

    enhanced_numbers = extract_numbers(
        enhanced_text
    )

    unsupported = (
        enhanced_numbers - original_numbers
    )

    return [
        f"Unsupported numerical claim: {number}"
        for number in sorted(unsupported)
    ]


# ==========================================
# 6. VALIDATE RECORDS
# ==========================================

def validate_records(original_cv, enhanced_cv):

    issues = []

    for section in ("projects", "internships"):

        original_records = original_cv.get(
            section, []
        )

        enhanced_records = enhanced_cv.get(
            section, []
        )

        if len(original_records) != len(enhanced_records):
            issues.append(
                f"Record count changed in {section}."
            )

        for index, (original, enhanced) in enumerate(
            zip(original_records, enhanced_records)
        ):

            # Preserve all fields except description.

            original_facts = {
                key: value
                for key, value in original.items()
                if key != "description"
            }

            enhanced_facts = {
                key: value
                for key, value in enhanced.items()
                if key != "description"
            }

            if original_facts != enhanced_facts:
                issues.append(
                    f"Factual fields changed in "
                    f"{section}[{index}]."
                )

            number_issues = validate_numbers(
                original,
                enhanced.get("description", "")
            )

            issues.extend(
                f"{section}[{index}]: {issue}"
                for issue in number_issues
            )

    return issues


# ==========================================
# 7. VALIDATE UNCHANGED SECTIONS
# ==========================================

def validate_preserved_fields(
    original_cv,
    enhanced_cv
):

    issues = []

    fields = (
        "name",
        "education",
        "target_role",
        "certifications",
        "achievements"
    )

    for field in fields:

        if original_cv.get(field) != enhanced_cv.get(field):

            issues.append(
                f"Original field changed: {field}"
            )

    return issues


# ==========================================
# 8. VALIDATE JSON STRUCTURE
# ==========================================

def validate_structure(enhanced_cv):

    if not isinstance(enhanced_cv, dict):
        return ["Enhanced CV must be a JSON object."]

    required_fields = {
        "professional_summary": str,
        "skills": dict,
        "projects": list,
        "internships": list,
        "certifications": list,
        "achievements": list
    }

    issues = []

    for field, expected_type in required_fields.items():

        if field not in enhanced_cv:

            issues.append(
                f"Missing required field: {field}"
            )

        elif not isinstance(
            enhanced_cv[field], expected_type
        ):

            issues.append(
                f"Invalid data type for {field}."
            )

    skills = enhanced_cv.get("skills")

    if isinstance(skills, dict):

        try:
            flatten_skills(skills)

        except ValueError as error:
            issues.append(str(error))

    for section in ("projects", "internships"):

        records = enhanced_cv.get(section)

        if isinstance(records, list):

            for index, record in enumerate(records):

                if not isinstance(record, dict):

                    issues.append(
                        f"{section}[{index}] "
                        "must be an object."
                    )

                elif not isinstance(
                    record.get("description"), str
                ):

                    issues.append(
                        f"Invalid description in "
                        f"{section}[{index}]."
                    )

    return issues


# ==========================================
# 9. MASTER CV VALIDATION FUNCTION
# ==========================================

def validate_cv(original_cv, enhanced_cv):

    issues = validate_structure(enhanced_cv)

    # Stop if the structure is invalid.

    if not issues:

        issues.extend(
            validate_skills(
                original_cv, enhanced_cv
            )
        )

        issues.extend(
            validate_records(
                original_cv, enhanced_cv
            )
        )

        issues.extend(
            validate_preserved_fields(
                original_cv, enhanced_cv
            )
        )

        issues.extend(
            validate_numbers(
                original_cv,
                enhanced_cv["professional_summary"]
            )
        )

    return {
        "is_valid": len(issues) == 0,
        "total_issues": len(issues),
        "issues": issues,
        "human_review_required": True
    }


# ==========================================
# 10. DISPLAY VALIDATION REPORT
# ==========================================

def display_validation_report(report):

    print("\n" + "=" * 60)
    print("TECHPROOF AI - VALIDATION REPORT")
    print("=" * 60)

    print(
        json.dumps(
            report,
            indent=4,
            ensure_ascii=False
        )
    )

    if report["is_valid"]:
        print("\nRULE-BASED VALIDATION PASSED.")

    else:
        print("\nVALIDATION FAILED.")
        print("Review the detected issues.")

    print("Human verification is still required.")
    print("=" * 60)python -m py_compile validator.py