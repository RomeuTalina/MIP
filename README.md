# Assignment 1 — Agenda and Planning App
<!-- Replace X and Title -->
Course: Desenvolvimento de Aplicações Móveis (DAM)
Student(s): Romeu Talina
Date: March 13, 2026
Repository URL: github.com/RomeuTalina/MIP
---
## 1. Introduction
The purpose of this assignment is to create a production-quality, greenfield native Android mobile application. The problem being solved is task management and scheduling by providing users with a dynamic agenda application. The main objectives include categorizing tasks by priority (Urgent, Important, Unimportant), viewing tasks in a sorted agenda list, and interacting with a calendar view to manage entries seamlessly.

## 2. System Overview
The solution is a fully local, offline-first native Android application written in Kotlin. 
Main features include:
*   **Priority-Based Agenda**: A primary screen displaying all tasks categorized into 3 tiers: Urgent, Important, and Unimportant.
*   **Interactive Calendar**: A dynamic calendar mode showing days with tasks via dot indicators, allowing users to filter tasks by a specific date.
*   **Create/Edit Task Interface**: A comprehensive form capturing task title, description, priority, and due date/time.
*   **Material Design 3**: Complete UI overhaul utilizing modern MD3 components, shapes, and dynamic colors.

## 3. Architecture and Design
The application follows the highly recommended **MVVM (Model-View-ViewModel)** architectural pattern. 
*   **Views (Fragments/Activities)**: Handle UI rendering (XML layouts) and capture user interaction.
*   **ViewModels**: Maintain UI state through `LiveData` and execute business logic, making them resilient to configuration changes.
*   **Repository Pattern**: Acts as the single source of truth for the application's data, mediating between the DAOs and ViewModels.
*   **Room Database**: Local SQLite persistence for seamless offline data access.

Key architectural decisions:
*   **Single-Activity Architecture**: Powered by Jetpack Navigation Component with `nav_graph.xml` for smooth screen transitions (Bottom Navigation).
*   **No External APIs**: To ensure stability and fully offline capabilities, all task data is stored securely in Room rather than relying on a potentially unstable or paid public agenda API. This also simplifies data privacy.

## 4. Implementation
The main modules and components of the implementation include:
*   **Data Layer**: Contains `Task` entity, `TaskDao` for SQL queries (fetching, inserting, updating, deleting), and `AppDatabase`. Custom `TypeConverters` are implemented to map `java.time.LocalDate` and custom `Priority` Enums to format supported by SQLite.
*   **UI Layer**:
    *   `AgendaFragment` & `AgendaViewModel`: Lists tasks sorted by Priority first, then by Due Date. 
    *   `CalendarFragment` & `CalendarViewModel`: Integrates the `kizitonwose/Calendar` library to construct the month calendar backed by a highly customized `RecyclerView` layout.
    *   `AddEditTaskFragment`: Integrates Material Date & Time Pickers for capturing structured user input.

## 5. Testing and Validation
Testing Strategy and limitations:
*   **Test Cases**: Validated database schemas through automated room compile checks.
*   **Manual Validation Scenarios**: Verifying correct item sorting (Urgent always floats to the top), ensuring tasks marked as "completed" update in UI instantly via LiveData observers. Ensuring calendar day clicks properly refresh the subset task list for that specific day.
*   **Limitations**: Application relies strongly on local data. Deleting app data will yield irreversible data loss.

## 6. Usage Instructions
To build and run the project:
1.  Clone this repository locally.
2.  Open the project directory in Android Studio (Jellyfish or later recommended).
3.  Let the Gradle Kotlin-DSL fully sync and download core dependencies (`Room`, `Navigation Component`, `kizitonwose/Calendar`).
4.  Select an Android Emulator or Physical Device running at least Android API 26 (Android 8.0) and click **Run** (`Shift+F10`).

---
# Autonomous Software Engineering Sections - only for [AC OK, AI OK] sections
## 7. Prompting Strategy
The UI, Architecture, and Business Logic were primarily developed using **Antigravity** (Google DeepMind's autonomous AI coding assistant).

**Initial Prompting (Zero-Shot Strategy)**: A detailed, constraints-based prompt was supplied assigning the assistant a clear role:
*   *Prompt excerpt*: "Context: You are an autonomous software engineering agent tasked with creating a production-quality, greenfield native Android mobile application using Kotlin, XML-based Views, Android Studio, and Material Design 3. Goal: Create an agenda and planning app for Android..."
*   **Iterative Refinement**: When the agent generated an implementation plan involving Google Maps SDK, I provided a direct negative constraint ("I don't want anything with maps"). The AI tool successfully adjusted the scope, removed dependencies, and updated the development plan.

## 8. Autonomous Agent Workflow
The autonomous agent workflow consisted of two primary phases:
1.  **Planning Phase**: The agent independently searched the web to identify the latest stable dependencies (e.g., Room 2.8.4, `kizitonwose/Calendar` for modern XML views). It produced a comprehensive Markdown artifact outlining architecture, database schema, thematic approach, and risk mitigation strategies. This plan acted as our mutual contract before any code was written.
2.  **Execution Phase**: The agent scaffolded the files, generated the Room DAOs, wrote complex coroutine-powered ViewModels, and finalized complex `.xml` Material constraints, continuously evaluating its own code layout.

## 9. Verification of AI-Generated Artifacts
AI-generated code was verified actively using build tools and static analysis:
*   Running `./gradlew assembleDebug` allowed immediate feedback on whether the AI correctly wired the Jetpack Navigation XML and resolved Kotlin package errors.
*   Manual reviewing of generated SQL Queries inside DAOs ensured that `ORDER BY priority ASC, dueDate ASC` behaved according to the initial business logic requirements.
*   Manual UI testing to guarantee the aesthetic fidelity generated by the AI resulted in a high-quality Material Design 3 experience with Dynamic Colors.

## 10. Human vs AI Contribution
*   **Human Contribution (5-10%)**: Defining high-level business goals (Urgent, Important, Unimportant categories), constraint setting (Kotlin, XML Views, no web APIs), refining scope (canceling map integration module), configuring the emulator, and approving the architectural plan.
*   **AI Contribution (90-95%)**: All boilerplate code, layout structuring, library research, SQL query definitions, RecyclerView adapter construction, XML theming overlays, and dependency mapping.

## 11. Ethical and Responsible Use
While relying heavily on Autonomous Systems removes much manual labor, I ensured no unverified public APIs were consumed, guaranteeing data privacy (all processing happens offline). The original AI plan invoked a need for a Google Cloud Maps API key, which introduces a cost/security vulnerability vector if leaked. I explicitly instructed the AI to strip this scope from the codebase, thus practicing responsible technical oversight.

---
# Development Process
## 12. Version Control and Commit History
Version control acts as a snapshot of the AI's milestones. Future commits were structured based on feature completion: e.g., "Initial Room DB Configuration", "Setup Jetpack Navigation Graph", "Implement Add/Edit Task Material Elements", reflecting continuous systematic integration rather than a monolithic dump.

## 13. Difficulties and Lessons Learned
*   **Challenges**: Making sure the AI perfectly understood how to wire up the `kizitonwose/Calendar` library to traditional Android XML views. This specific library leans into edge-case binding methods in its Android View implementation.
*   **Insights**: Spending extra time drafting constraints (XML Views instead of Jetpack Compose) saves massive refactoring time later. Autonomous AI Agents perform exceptionally when given strict technical guardrails rather than open-ended interpretations.

## 14. Future Improvements
*   Adding a WorkManager to schedule physical push notifications when tasks approach their `dueTime`.
*   Implementing an Android App Widget using RemoteViews to view Urgent tasks directly from the home screen.
*   Building a REST API backend with Retrofit to synchronize user agendas across multiple devices.

---
## 15. AI Usage Disclosure (Mandatory)
*   **AI Tools Used**: Google DeepMind's Antigravity (Advanced Agentic AI).
*   **How it was used**: Architecture design, file scaffolding, code generation (Kotlin and XML UI design), bug squashing, project planning, and dependency research.
*   **Confirmation**: I confirm that I remain fully responsible for compiling, reviewing, delivering, and understanding all content and code generated within this repository.
