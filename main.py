
"""
TechProof AI - Plugin 2
Gemini Prompt Testing Module

Developer: Priyanshu Dixit
Group: 1

Purpose:
Test the prompt engineering module using
actual Gemini-generated CV content.
"""

import os
import json
from pathlib import Path

from dotenv import load_dotenv
from google import genai
from google.genai import types

from prompts import SYSTEM_PROMPT
from validator import (
    validate_cv,
    display_validation_report
)

from prompt_builder import (
    load_cv_data,
    build_summary_prompt,
    build_project_prompt,
    build_internship_prompt,
    build_skills_prompt,
    build_role_based_prompt,
    build_fact_check_prompt,
    build_full_cv_prompt
)


# ==========================================
# 1. LOAD ENVIRONMENT VARIABLES
# ==========================================

BASE_DIR = Path(__file__).resolve().parent

load_dotenv(BASE_DIR / ".env")

API_KEY = os.getenv("GEMINI_API_KEY")
MODEL_NAME = os.getenv("GEMINI_MODEL")


# ==========================================
# 2. INITIALISE GEMINI CLIENT
# ==========================================

def create_client():

    if not API_KEY:
        raise ValueError(
            "GEMINI_API_KEY is missing from .env"
        )

    if not MODEL_NAME:
        raise ValueError(
            "GEMINI_MODEL is missing from .env"
        )

    return genai.Client(api_key=API_KEY)


# ==========================================
# 3. GENERATE AI RESPONSE
# ==========================================

def generate_response(
    client,
    prompt,
    json_output=False
):

    config = types.GenerateContentConfig(
        system_instruction=SYSTEM_PROMPT,
        temperature=0.2,
        response_mime_type=(
            "application/json"
            if json_output
            else "text/plain"
        )
    )

    response = client.models.generate_content(
        model=MODEL_NAME,
        contents=prompt,
        config=config
    )

    if not response.text:
        raise RuntimeError(
            "Gemini returned no text response."
        )

    return response.text.strip()


# ==========================================
# 4. DISPLAY AI RESPONSE
# ==========================================

def display_response(title, response):

    print("\n" + "=" * 60)
    print(title)
    print("=" * 60)

    try:
        parsed_data = json.loads(response)

        print(
            json.dumps(
                parsed_data,
                indent=4,
                ensure_ascii=False
            )
        )

    except json.JSONDecodeError:
        print(response)

    print("=" * 60)


# ==========================================
# 5. SAVE GENERATED RESPONSE
# ==========================================

def save_response(response, filename):

    output_dir = BASE_DIR / "outputs"

    output_dir.mkdir(exist_ok=True)

    file_path = output_dir / filename

    if file_path.suffix == ".json":

        parsed_data = json.loads(response)

        file_path.write_text(
            json.dumps(
                parsed_data,
                indent=4,
                ensure_ascii=False
            ),
            encoding="utf-8"
        )

    else:

        file_path.write_text(
            response,
            encoding="utf-8"
        )

    print(f"\nOutput saved to: {file_path}")


# ==========================================
# 6. DISPLAY MENU
# ==========================================

def show_menu():

    print("\n" + "=" * 60)
    print("TECHPROOF AI - PROMPT TESTING SYSTEM")
    print("Developer: Priyanshu Dixit")
    print("=" * 60)

    print("1. Generate Professional Summary")
    print("2. Enhance Project Descriptions")
    print("3. Enhance Internship Descriptions")
    print("4. Categorise Technical Skills")
    print("5. Role-Based CV Enhancement")
    print("6. Generate Complete CV")
    print("7. Perform Factuality Review")
    print("0. Exit")

    print("=" * 60)


# ==========================================
# 7. MAIN APPLICATION
# ==========================================

def main():

    try:
        client = create_client()
        cv_data = load_cv_data()

    except Exception as error:
        print(f"Initialisation error: {error}")
        return

    target_role = cv_data.get(
        "target_role", ""
    )

    enhanced_cv = None

    print("\nGemini client initialised.")
    print(f"Selected model: {MODEL_NAME}")

    while True:

        show_menu()

        choice = input(
            "Enter your choice: "
        ).strip()

        try:

            # ------------------------------
            # OPTION 1: SUMMARY
            # ------------------------------

            if choice == "1":

                prompt = build_summary_prompt(
                    cv_data
                )

                response = generate_response(
                    client,
                    prompt
                )

                display_response(
                    "ENHANCED PROFESSIONAL SUMMARY",
                    response
                )

                save_response(
                    response,
                    "professional_summary.txt"
                )


            # ------------------------------
            # OPTION 2: PROJECTS
            # ------------------------------

            elif choice == "2":

                projects = cv_data.get(
                    "projects", []
                )

                if not projects:
                    print("No projects available.")
                    continue

                enhanced_projects = []

                for project in projects:

                    prompt = build_project_prompt(
                        project,
                        target_role
                    )

                    response = generate_response(
                        client,
                        prompt
                    )

                    updated_project = dict(project)

                    updated_project[
                        "description"
                    ] = response

                    enhanced_projects.append(
                        updated_project
                    )

                    display_response(
                        project.get(
                            "title", "Project"
                        ),
                        response
                    )

                save_response(
                    json.dumps(enhanced_projects),
                    "enhanced_projects.json"
                )


            # ------------------------------
            # OPTION 3: INTERNSHIPS
            # ------------------------------

            elif choice == "3":

                internships = cv_data.get(
                    "internships", []
                )

                if not internships:

                    print(
                        "No internship information "
                        "provided. Nothing generated."
                    )

                    continue

                enhanced_internships = []

                for internship in internships:

                    prompt = build_internship_prompt(
                        internship,
                        target_role
                    )

                    response = generate_response(
                        client,
                        prompt
                    )

                    updated_internship = dict(
                        internship
                    )

                    updated_internship[
                        "description"
                    ] = response

                    enhanced_internships.append(
                        updated_internship
                    )

                    display_response(
                        "ENHANCED INTERNSHIP",
                        response
                    )

                save_response(
                    json.dumps(enhanced_internships),
                    "enhanced_internships.json"
                )


            # ------------------------------
            # OPTION 4: TECHNICAL SKILLS
            # ------------------------------

            elif choice == "4":

                prompt = build_skills_prompt(
                    cv_data.get("skills", [])
                )

                response = generate_response(
                    client,
                    prompt,
                    json_output=True
                )

                display_response(
                    "CATEGORISED TECHNICAL SKILLS",
                    response
                )

                save_response(
                    response,
                    "categorised_skills.json"
                )


            # ------------------------------
            # OPTION 5: ROLE-BASED CV
            # ------------------------------

            elif choice == "5":

                relevant_data = {
                    key: value
                    for key, value in cv_data.items()
                    if key != "name"
                }

                prompt = build_role_based_prompt(
                    relevant_data
                )

                response = generate_response(
                    client,
                    prompt
                )

                display_response(
                    "ROLE-BASED CV ENHANCEMENT",
                    response
                )

                save_response(
                    response,
                    "role_based_cv.txt"
                )


            # ------------------------------
            # OPTION 6: COMPLETE CV
            # ------------------------------

            elif choice == "6":

                enhanced_cv = None

                # Remove any stale candidate from an earlier run.
                previous_file = (
                    BASE_DIR / "outputs" / "enhanced_cv.json"
                )
                previous_file.unlink(missing_ok=True)

                prompt = build_full_cv_prompt(cv_data)

                response = generate_response(
                    client,
                    prompt,
                    json_output=True
                )

                generated_data = json.loads(response)

                if not isinstance(generated_data, dict):
                    raise ValueError(
                        "Expected a JSON object."
                    )

                candidate_cv = generated_data

                # Preserve original personal information.

                for key in (
                    "name",
                    "education",
                    "target_role"
                ):
                    if key in cv_data:
                        candidate_cv[key] = cv_data[key]

                # Perform automatic validation.

                validation_report = validate_cv(
                    cv_data,
                    candidate_cv
                )

                display_validation_report(
                    validation_report
                )

                save_response(
                    json.dumps(validation_report),
                    "validation_report.json"
                )

                # Reject CV if validation fails.

                if not validation_report["is_valid"]:

                    save_response(
                        json.dumps(candidate_cv),
                        "rejected_cv.json"
                    )

                    print(
                        "\nCV validation failed."
                    )

                    print(
                        "Review the issues before "
                        "generating the CV again."
                    )

                    continue

                # Retain candidate if rule checks pass.

                enhanced_cv = candidate_cv

                final_response = json.dumps(
                    enhanced_cv,
                    ensure_ascii=False
                )

                display_response(
                    "COMPLETE ENHANCED CV",
                    final_response
                )

                save_response(
                    final_response,
                    "enhanced_cv.json"
                )

                print(
                    "\nCV passed rule-based validation."
                )

                print(
                    "AI factuality review and human "
                    "verification are still required."
                )

            # ------------------------------
            # OPTION 7: FACTUALITY REVIEW
            # ------------------------------

            elif choice == "7":

                if enhanced_cv is None:

                    file_path = (
                        BASE_DIR
                        / "outputs"
                        / "enhanced_cv.json"
                    )

                    if not file_path.exists():

                        print(
                            "Generate the complete CV "
                            "using Option 6 first."
                        )

                        continue

                    enhanced_cv = json.loads(
                        file_path.read_text(
                            encoding="utf-8"
                        )
                    )

                original_review = {
                    key: value
                    for key, value in cv_data.items()
                    if key != "name"
                }

                enhanced_review = {
                    key: value
                    for key, value in enhanced_cv.items()
                    if key != "name"
                }

                prompt = build_fact_check_prompt(
                    original_review,
                    enhanced_review
                )

                response = generate_response(
                    client,
                    prompt,
                    json_output=True
                )

                display_response(
                    "AI FACTUALITY REVIEW",
                    response
                )

                save_response(
                    response,
                    "factuality_report.json"
                )

                print(
                    "\nNote: AI review is advisory. "
                    "Human verification is required."
                )


            # ------------------------------
            # OPTION 0: EXIT
            # ------------------------------

            elif choice == "0":

                print("\nExiting TechProof AI.")
                break

            else:

                print(
                    "Invalid choice. Try again."
                )

        except Exception as error:

            print(
                f"\nOperation failed: {error}"
            )


# ==========================================
# 8. PROGRAM ENTRY POINT
# ==========================================

if __name__ == "__main__":
    main()