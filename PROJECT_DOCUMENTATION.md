# Student Task Manager — Comprehensive Project Documentation
*Pure Java Android Application (Based on Google Stitch Prototype #5170473461943819373)*

---

## 1. Executive Summary & Overview

### What is Student Task Manager?
**Student Task Manager** is a native Android application designed specifically to help college and university students manage their course workloads, assignments, exam preparation, and daily study schedules. 

The application originated from an interactive prototype developed in **Google Stitch** (Project ID: `5170473461943819373`). While modern Android Studio templates default to Kotlin and Jetpack Compose, this project was architected from the ground up in **100% Pure Java**, utilizing standard Android XML layouts, ViewBinding, and Material Design 3 components.

```
       +-------------------------------------------------------+
       |             Google Stitch UI Prototype                |
       |                (Project 5170473461943819373)          |
       +---------------------------+---------------------------+
                                   |
                                   v
       +-------------------------------------------------------+
       |             Pure Java Android Architecture            |
       |  - Android XML Layouts + ViewBinding                  |
       |  - Google Material Design 3 Components                |
       |  - Local Offline Persistence (SQLite Database)        |
       |  - SharedPreferences User Session Management          |
       +-------------------------------------------------------+
```

### Core Value Proposition
- **Clutter-Free Academic Planning**: Categorized by study tasks, assignments, projects, exams, and personal errands.
- **Visual Deadline Hierarchy**: Color-coded priority badges (High, Medium, Low) and due time tracking.
- **Daily & Weekly Momentum**: Real-time progress percentage rings and completion analytics.
- **Offline-First Reliability**: Instant loading and local SQLite database persistence with zero cloud latency.

---

## 2. Technical Stack & Architecture

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Language** | **Java 17** | Core business logic, Activities, Fragments, and Data Models |
| **Target Framework** | Android SDK 37 (Min SDK 24) | Compatible with Android 7.0 Nougat through Android 15/16+ |
| **UI Framework** | Android XML + ViewBinding | Type-safe, declarative View binding without Kotlin runtime |
| **Component Library** | Google Material Components (M3) | Modern buttons, text fields, chips, bottom navigation, cards |
| **Database** | SQLite via `SQLiteOpenHelper` | Robust, zero-config local relational storage |
| **Session & Config** | Android `SharedPreferences` | User profile data, dark theme mode, notifications |
| **Build System** | Gradle (Kotlin DSL build scripts) | Automated dependency management and compilation |

---

## 3. Visual Design System

The visual design is derived directly from the design tokens defined in Stitch:

```
+---------------------------------------------------------------------------------+
|                                COLOR PALETTE                                    |
+---------------------------------------------------------------------------------+
| Primary Brand:     #4214CF (Deep Indigo Purple)  - Buttons, Active Tabs, Accents|
| Primary Container: #EDE9FE (Soft Lavender)       - Card highlights, Avatars    |
| Background:        #F8F7FC (Off-White Soft Gray) - App Canvas                   |
| Surface Cards:     #FFFFFF (Pure White)          - Elevated Task Cards          |
| Text Main:         #1C1A24 (Deep Charcoal)       - High-contrast Headings       |
| Text Muted:        #5E5A6E (Slate Gray)          - Secondary Labels & Dates     |
+---------------------------------------------------------------------------------+
|                               PRIORITY SYSTEM                                   |
+---------------------------------------------------------------------------------+
| High Priority:     #B42318 (Crimson Red)    / Background: #FEECEB               |
| Medium Priority:   #92400E (Amber Yellow)   / Background: #FEF3C7               |
| Low Priority:      #027A48 (Emerald Green)  / Background: #ECFDF3               |
+---------------------------------------------------------------------------------+
|                               CATEGORIES                                        |
+---------------------------------------------------------------------------------+
| Study:        #4214CF (Book Icon)     | Project:  #7C3AED (Code Icon)           |
| Assignment:   #2563EB (Document Icon) | Exam:     #DC2626 (Graduation Cap Icon) |
| Personal:     #059669 (Person Icon)   | Other:    #4B5563 (Label Icon)          |
+---------------------------------------------------------------------------------+
```

---

## 4. Application Flow & Navigation Architecture

```mermaid
flowchart TD
    A["SplashActivity (Splash & Welcome)"] -->|User Not Logged In| B["LoginActivity (Email / SSO)"]
    A -->|User Logged In| C["MainActivity (Bottom Navigation)"]
    B -->|Sign In Success| C

    subgraph MainNavigation ["MainActivity Hub"]
        C --> D["HomeFragment (Dashboard & Daily Progress)"]
        C --> E["TasksFragment (My Tasks & Filters)"]
        C --> F["CalendarFragment (Monthly Deadlines)"]
        C --> G["SettingsFragment (Profile & Preferences)"]
    end

    D -->|Click Task| H["TaskDetailsActivity"]
    D -->|Quick Add| I["AddEditTaskActivity"]
    D -->|View Analytics| J["AnalyticsActivity"]

    E -->|Click Task| H
    E -->|Edit Icon| I
    E -->|Delete Icon| K[("SQLite Database")]

    F -->|Select Day| H
    G -->|Sign Out| B
    G -->|Reset Data| K

    I -->|Save Task| K
    H -->|Toggle Status| K
    H -->|Delete Task| K
```

---

## 5. Screen Breakdown & Functionality

### 1. Splash & Welcome Screen (`SplashActivity.java`)
- **Visual Elements**:
  - Top header with `task_alt` icon and app title.
  - Centered hero illustration card with tagline: *"Stay ahead of every deadline"*.
  - Subtitle: *"Plan smarter. Study better. Achieve more."*
  - 3 feature badges: **Assignments**, **Deadlines**, **Progress**.
  - **"Get Started"** primary action button with forward arrow.
- **Workflow**:
  - Automatically seeds realistic sample tasks into SQLite if the database is newly initialized.
  - Checks `UserManager`: routes returning logged-in users directly to `MainActivity` or new users to `LoginActivity`.

---

### 2. Login & University SSO Screen (`LoginActivity.java`)
- **Visual Elements**:
  - University branding, student email input, and password field with visibility toggle.
  - **"Sign In"** primary button.
  - **"Continue with University SSO"** outlined button.
  - **"Continue as Guest Demo"** quick-access button.
- **Workflow**:
  - Stores student email and session state in `SharedPreferences` via `UserManager`.
  - Navigates immediately to `MainActivity`.

---

### 3. Home Dashboard (`HomeFragment.java`)
- **Visual Elements**:
  - Live formatted date (e.g., *"Tuesday, Nov 24"*).
  - Personalized greeting: *"Good morning, Maya"*.
  - **Daily Progress Card**:
    - Progress ring & percentage (e.g., `67%`).
    - Task ratio: *"2 of 3 today's tasks done"*.
    - Motivational quote: *"Small, steady sessions beat last-minute cramming. Keep going!"*
    - **"View Analytics →"** shortcut to detailed metrics.
  - **Quick Stats Summary**: Total, Completed, and Pending counts.
  - **Today's Tasks List**:
    - Interactive checkboxes that update completion status in real time and recalculate the daily percentage bar dynamically.
    - **"+ Quick Add"** button to jump directly into task creation.

---

### 4. My Tasks & Filter Hub (`TasksFragment.java`)
- **Visual Elements**:
  - Real-time task counter badge: *"6 tasks · 4 pending"*.
  - Live search bar with instant filtering as you type.
  - Sort dropdown:
    1. **Sort: Due Date** (chronological order)
    2. **Sort: Priority** (High → Medium → Low)
    3. **Sort: Title** (alphabetical A-Z)
  - Horizontal filter chips:
    - **All**: Displays all tasks.
    - **Today**: Filters strictly to the current date.
    - **Upcoming**: Shows future incomplete tasks.
    - **Pending**: Unfinished tasks across all dates.
    - **Completed**: Finished tasks with strikethrough typography.
  - Individual task action buttons for instant editing and deletion.

---

### 5. Add & Edit Task (`AddEditTaskActivity.java`)
- **Visual Elements**:
  - Dynamic screen title (*"New Task"* vs. *"Edit Task"*).
  - Title input field with sentence capitalization.
  - Multi-line description field for assignment notes and URLs.
  - **Category Chips**: Study, Assignment, Project, Exam, Personal, Other.
  - **Priority Chips**: Low, Medium, High.
  - Interactive **DatePickerDialog** and **TimePickerDialog** buttons.
  - **Reminder Selector**: None, 15 mins before, 30 mins before, 1 hour before, 1 day before.
  - **"Save Task"** button that validates input and updates SQLite.

---

### 6. Task Details (`TaskDetailsActivity.java`)
- **Visual Elements**:
  - Category pill with custom color and icon.
  - Priority badge (High, Medium, Low).
  - Status pill (Pending / Completed).
  - Large task title and formatted description body.
  - Due Date card with calendar icon.
  - Due Time & Reminder card with clock icon.
  - Action buttons: Top edit icon, top delete icon (with confirmation dialog).
  - Bottom toggle button: **"Mark as Completed"** / **"Mark as Pending"**.

---

### 7. Academic Calendar (`CalendarFragment.java`)
- **Visual Elements**:
  - Integrated monthly calendar view.
  - Dynamic date selection listener.
  - List of all deadlines, exams, and deliverables scheduled for the clicked date.
  - Empty state message when a selected date has no pending tasks.

---

### 8. Progress & Analytics (`AnalyticsActivity.java`)
- **Visual Elements**:
  - Top navigation back button.
  - **Weekly Completion Card**:
    - Large percentage display (e.g., `78%`).
    - Progress track indicator.
    - Task summary: *"18 of 23 tasks finished this semester"*.
  - Stat cards: **Total Completed** (18) and **Pending Due Soon** (5).
  - **Weekly Activity Bar Chart**: visual 7-day height indicators (Mon to Sun) showing daily productivity trends.

---

### 9. Profile & Settings (`SettingsFragment.java`)
- **Visual Elements**:
  - Student Profile Card: avatar, name (*Maya Lin*), and major (*B.S. Computer Science · Junior*).
  - **Preferences**:
    - **Dark Theme** MaterialSwitch (toggles app-wide day/night mode).
    - **Push Notifications** MaterialSwitch.
    - Default reminder duration.
  - **About & Data**:
    - App version info.
    - **"Reset Sample Tasks"** button to restore demo data.
  - **"Sign Out"** button to clear session and return to Login.

---

## 6. Database Schema & Persistence

The application uses an SQLite database (`student_task_manager.db`) managed via `DatabaseHelper.java`.

### Tasks Table (`tasks`)
```sql
CREATE TABLE tasks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT,
    category TEXT,
    priority TEXT,
    due_date TEXT,
    due_time TEXT,
    reminder TEXT,
    is_completed INTEGER DEFAULT 0,
    created_at INTEGER
);
```

### Pre-Seeded Demonstration Dataset
When the app launches for the first time, it automatically populates realistic academic tasks matching the Stitch prototype:
1. **Complete Data Structures Assignment** (*Assignment, High Priority, Due Today 5:00 PM*)
2. **Read Chapter 4 Operating Systems** (*Study, Medium Priority, Due Today 7:30 PM, Completed*)
3. **Submit Physics Lab Report 3** (*Assignment, High Priority, Due Today 11:59 PM, Completed*)
4. **Algorithms Midterm Prep** (*Exam, High Priority, Due Tomorrow*)
5. **Mobile App UI Prototype** (*Project, Medium Priority, Due in 3 days*)
6. **Purchase Calculus Textbook** (*Personal, Low Priority, Due next week*)

---

## 7. Project File Structure

```
d:\my android app\
├── app\
│   ├── build.gradle.kts                          <- AGP & Dependencies (Pure Java, ViewBinding)
│   └── src\main\
│       ├── AndroidManifest.xml                   <- Activity Registrations & Launcher
│       ├── java\com\example\studenttaskmanager\
│       │   ├── SplashActivity.java               <- Welcome / Onboarding Screen
│       │   ├── LoginActivity.java                <- Authentication & SSO Screen
│       │   ├── MainActivity.java                 <- Bottom Navigation Host Activity
│       │   ├── AddEditTaskActivity.java          <- Create & Edit Task Screen
│       │   ├── TaskDetailsActivity.java          <- Task Inspection & Complete Screen
│       │   ├── AnalyticsActivity.java            <- Visual Analytics & Progress Screen
│       │   ├── adapter\
│       │   │   └── TaskAdapter.java              <- RecyclerView Task Adapter
│       │   ├── database\
│       │   │   └── DatabaseHelper.java           <- SQLiteOpenHelper DAO & Repository
│       │   ├── fragment\
│       │   │   ├── HomeFragment.java             <- Dashboard Fragment
│       │   │   ├── TasksFragment.java            <- Filterable Task List Fragment
│       │   │   ├── CalendarFragment.java         <- Monthly Schedule Fragment
│       │   │   └── SettingsFragment.java         <- User Preferences Fragment
│       │   ├── model\
│       │   │   └── Task.java                     <- Task Data Entity
│       │   └── util\
│       │       └── UserManager.java              <- SharedPreferences Session Store
│       └── res\
│           ├── drawable\                         <- Vector Drawables (icons, badges, cards)
│           ├── layout\                           <- 10 Full XML Layout Files
│           ├── menu\bottom_nav_menu.xml          <- 4-Item Navigation Bar Menu
│           └── values\
│               ├── colors.xml                    <- Stitch Design System Color Tokens
│               ├── strings.xml                   <- String Resources
│               └── themes.xml                    <- Material 3 DayNight Theme
├── gradle\
│   └── libs.versions.toml                        <- Version Catalog (AppCompat, M3, Recycler)
├── build.gradle.kts                              <- Root Gradle File
├── settings.gradle.kts                           <- Project & Plugin Settings
├── gradle.properties                             <- JVM & Build Optimization Flags
└── PROJECT_DOCUMENTATION.md                      <- This Document
```

---

## 8. How to Open and Run the App

### Option A: In Android Studio (Recommended)
1. Launch **Android Studio**.
2. Select **Open** and choose the folder `D:\my android app`.
3. Let Gradle sync project files.
4. Select the target device (e.g., your configured emulator **`Medium_Phone_API_37.0`** or a physical Android device connected via USB with Developer Mode enabled).
5. Click the green **Run (▶)** button or press `Shift + F10`.

### Option B: From Command Line
To compile and assemble the debug APK:
```powershell
cd "D:\my android app"
.\gradlew.bat assembleDebug
```
To launch the emulator and install the APK directly:
```powershell
# 1. Start the API 37 Android Emulator
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Medium_Phone_API_37.0

# 2. Install and launch the application
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r "app\build\outputs\apk\debug\app-debug.apk"
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am start -n "com.example.studenttaskmanager/.SplashActivity"
```
