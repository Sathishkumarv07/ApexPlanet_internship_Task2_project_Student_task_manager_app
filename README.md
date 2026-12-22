# 🎓 Student Task Manager — Android Application
> **Pure Java Android App for Academic Workload Management, Course Tracking, and Deadline Reminders**  
> *Powered by Google Material Design 3, Firebase Authentication, Cloud Firestore, Retrofit REST API, and SQLite Persistence.*

---

## 📌 Executive Summary
**Student Task Manager** is a native Android application engineered specifically for university and college students to organize course assignments, exam prep, group projects, and daily study schedules. Built using 100% pure Java, standard XML layouts, and ViewBinding, it provides an offline-first architecture with automatic Firebase Cloud Firestore synchronization.

---

## 📲 Direct APK Download Option
Click the link below to download the pre-compiled, ready-to-install Android APK directly from OneDrive:
👉 **[Download Student Task Manager APK (OneDrive)](https://1drv.ms/u/c/4485d7347d26653d/IQAzG9At46K8S6ZsOVggVH5NAbXuFUS03-JykLrN_vaCnc0?e=54ameZ)**

---

## 🗓️ Task Progression Overview (Tasks 1 to 5)

### 🔹 Task 1: UI/UX Prototype Conversion & Architecture Setup
- **Stitch Prototype Fidelity**: Converted the interactive Google Stitch prototype (#5170473461943819373) into a pure Java Android application.
- **UI Architecture**: Implemented standard XML layouts with ViewBinding and Google Material Design 3 components (`MaterialCardView`, `TextInputLayout`, `ChipGroup`, `BottomNavigationView`).
- **Navigation Flow**: Built structured navigation across Splash Screen (`SplashActivity`), Authentication (`LoginActivity` & `RegisterActivity`), Main Navigation Hub (`MainActivity`), and 4 primary tabs (`HomeFragment`, `TasksFragment`, `CalendarFragment`, `SettingsFragment`).

### 🔹 Task 2: Core Application Logic & Local Offline Storage
- **Local Relational Database**: Built [DatabaseHelper.java](file:///D:/my-android-app/app/src/main/java/com/example/studenttaskmanager/database/DatabaseHelper.java) using SQLite for fast offline persistence and zero cloud latency.
- **Task Operations (CRUD)**: Full support for adding, editing, completing, and deleting tasks.
- **Filtering, Sorting & Search**: Real-time filtering by `Today`, `Upcoming`, `Pending`, and `Completed` tabs, sorting by Due Date, Priority, and Title, plus instant keyword search.
- **Interactive Features**: Added monthly calendar view (`CalendarFragment`), study sketch pad (`SketchCanvasView`), and user preferences (`UserManager`).

### 🔹 Task 3: Backend Integration & API Development
- **Firebase Authentication**: User registration and login validation using `FirebaseAuth` with student email and password check.
- **Cloud Firestore Real-Time Sync**: Integrated Firestore database to automatically replicate task insertions, updates, completion toggles, and deletions in the cloud (`tasks` collection).
- **Retrofit REST API Integration**: Built [ApiClient.java](file:///D:/my-android-app/app/src/main/java/com/example/studenttaskmanager/api/ApiClient.java) and [ApiService.java](file:///D:/my-android-app/app/src/main/java/com/example/studenttaskmanager/api/ApiService.java) using Retrofit 2 and Gson, configured with OkHttp `HttpLoggingInterceptor` (Level.BODY) logging API requests to Logcat under tag `Retrofit`.

### 🔹 Task 4: Advanced Features & Automated Testing
- **Task Reminder Notifications**: Integrated `AlarmManager` exact scheduling and [NotificationHelper.java](file:///D:/my-android-app/app/src/main/java/com/example/studenttaskmanager/util/NotificationHelper.java) supporting `At time of deadline`, `15 mins before`, `30 mins before`, `1 hour before`, and `1 day before` offsets with heads-up system notifications (`TaskNotificationReceiver.java`).
- **Smart Dashboard & Progress Tracking**: Real-time progress percentage indicators, completion fraction trackers, and overdue task status badges (`Pending` vs `Completed`).
- **JUnit Test Suite**: Built [TaskCalculatorTest.java](file:///D:/my-android-app/app/src/test/java/com/example/studenttaskmanager/TaskCalculatorTest.java) and [ExampleUnitTest.java](file:///D:/my-android-app/app/src/test/java/com/example/studenttaskmanager/ExampleUnitTest.java) verifying task calculations and state toggles (**7 passed, 0 failed**).

### 🔹 Task 5: Finalization, Deployment Preparation & Repository Submission
- **Release ProGuard Optimization**: Created [proguard-rules.pro](file:///D:/my-android-app/app/proguard-rules.pro) preserving Firebase, Retrofit, Gson, and task models for release obfuscation.
- **Code Clean-Up & Bug Fixes**: Resolved strict date-time parsing issues (`yyyy-MM-dd h:mm a`), near-due alarm offsets, and layout padding.
- **Repository Deliverables**: Organized task documentation in [Task-3/](file:///D:/my-android-app/Task-3), [Task-4/](file:///D:/my-android-app/Task-4), and [Task-5/](file:///D:/my-android-app/Task-5).

---

## ✨ Features Overview

### 🔐 1. Firebase Authentication & Profiles
- **Student Registration**: Sign up with student name, university email, academic department, and year (`Freshman`, `Sophomore`, `Junior`, `Senior`, `Graduate`).
- **Secure Sign-In**: Authenticates credentials using `FirebaseAuth` and verifies stored profile data from Cloud Firestore (`users` collection).
- **Guest / Demo Mode**: Quick access option for immediate app testing.

### 📋 2. Task Management (CRUD Operations)
- **Task Creation**: Add tasks with title, description, subject code (e.g. `CS204`, `MATH101`), category (`Assignment`, `Study`, `Project`, `Exam`, `Personal`, `Other`), and priority (`High`, `Medium`, `Low`).
- **Task Editing & Deletion**: Update task details or remove completed items effortlessly.
- **Completion Toggling**: Check off finished tasks with instant visual strikethrough styling and status badge updates (`Pending` ➔ `Completed`).

### ⏰ 3. Exact Deadline Reminders & Notifications
- **AlarmManager Integration**: Calculates exact reminder offsets (`At time of deadline`, `15 mins before`, `30 mins before`, `1 hour before`, `1 day before`).
- **High-Priority Heads-Up Notifications**: System notifications wake the device and display task titles and categories with direct tap-to-open navigation to task details.

### 📊 4. Smart Dashboard & Analytics
- **Daily Momentum Ring**: Real-time completion progress percentage indicator and completion fraction (`e.g., 2 of 3 tasks done`).
- **Category & Priority Highlights**: Color-coded badges (Crimson Red for High, Amber Yellow for Medium, Emerald Green for Low).
- **Progress Analytics**: Dedicated progress screen (`AnalyticsActivity`) displaying completion breakdown graphs and study stats.

### 🌐 5. Cloud Database & REST API Sync
- **Firebase Cloud Firestore**: Dual-layer architecture that stores tasks locally in SQLite (`DatabaseHelper`) and automatically syncs to Cloud Firestore in real-time.
- **Retrofit & Gson REST API**: Integrated REST client with OkHttp `HttpLoggingInterceptor` (Level.BODY) logging API requests to Logcat under tag `Retrofit`.

---

## 🛠️ Technology Stack & Dependencies

| Layer | Component | Version / Library |
| :--- | :--- | :--- |
| **Language** | Java 17 | Core Android codebase |
| **Target SDK** | Android 15 (API 35, Min SDK 24) | Compatible with Android 7.0+ |
| **UI Framework** | Material Design 3 + ViewBinding | Modern components (`ChipGroup`, `MaterialCardView`) |
| **Authentication** | Firebase Auth | `com.google.firebase:firebase-auth` |
| **Cloud Database** | Cloud Firestore | `com.google.firebase:firebase-firestore` |
| **Local Database** | SQLite | `SQLiteOpenHelper` (Offline First) |
| **REST API** | Retrofit 2 + Gson | `com.squareup.retrofit2:retrofit:2.11.0` |
| **HTTP Logging** | OkHttp Logging Interceptor | `com.squareup.okhttp3:logging-interceptor:4.12.0` |
| **Background Work** | WorkManager & AlarmManager | `androidx.work:work-runtime:2.9.0` |
| **Unit Testing** | JUnit 4 | `junit:junit:4.13.2` |

---

## 📂 Repository Structure

```text
StudentTaskManager/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/studenttaskmanager/
│   │   │   │   ├── adapter/             <- TaskAdapter, CalendarDayAdapter
│   │   │   │   ├── api/                 <- ApiClient, ApiService, TaskDto, GithubUser
│   │   │   │   ├── database/            <- DatabaseHelper (SQLite & Firestore Sync)
│   │   │   │   ├── fragment/            <- HomeFragment, TasksFragment, CalendarFragment, SettingsFragment
│   │   │   │   ├── model/               <- Task, CalendarDay
│   │   │   │   ├── receiver/            <- TaskNotificationReceiver
│   │   │   │   ├── util/                <- NotificationHelper, TaskCalculator, UserManager, SketchCanvasView
│   │   │   │   └── MainActivity.java, AddEditTaskActivity.java, LoginActivity.java, RegisterActivity.java
│   │   │   └── res/
│   │   │       ├── layout/              <- Activity & Fragment XML layouts
│   │   │       └── drawable/            <- Icons & banner backgrounds
│   │   └── test/
│   │       └── java/com/example/studenttaskmanager/
│   │           ├── TaskCalculatorTest.java
│   │           └── ExampleUnitTest.java
│   ├── google-services.json
│   ├── proguard-rules.pro
│   └── build.gradle.kts
│
├── Task-3/                              <- Task 3 Backend Integration Documentation
├── Task-4/                              <- Task 4 Advanced Features & Test Cases
├── Task-5/                              <- Task 5 Deployment Documentation
└── README.md                            <- Overall Project Manual & Progression Roadmap
```

---

## 🚀 How to Install and Run the App

### Prerequisites
- **Android Studio**: Android Studio Jellyfish / Ladybug (2024.1+) or newer.
- **JDK**: Java Development Kit 17.
- **Android Device / Emulator**: Running Android 7.0 (API level 24) or higher.

### Step-by-Step Installation
1. **Clone or Download the Repository:**
   ```bash
   git clone https://github.com/your-username/StudentTaskManager.git
   cd StudentTaskManager
   ```
2. **Open in Android Studio:**
   - Launch Android Studio and click **Open**.
   - Navigate to the project directory and click **OK**.
3. **Gradle Sync:**
   - Wait for Android Studio to automatically download dependencies and perform Gradle Sync (`File > Sync Project with Gradle Files`).
4. **Deploy to Device / Emulator:**
   - Select your running emulator or connected device from the top toolbar.
   - Click the **Run** button (green play icon) or press `Shift + F10`.

---

## 📖 How to Use the App (User Manual)

1. **Register or Sign In:**
   - Open the app and tap **Create Account**.
   - Enter your name, student email, department/year, and password (at least 6 characters), then tap **Create Account**.
   - Alternatively, sign in using registered credentials or click **Guest Demo Mode**.

2. **Creating a New Task:**
   - Tap the **`+`** Floating Action Button on the Home dashboard.
   - Enter the **Task Title**, **Description**, **Course Subject Code** (e.g., `CS204`), **Category** (`Assignment`, `Study`, `Exam`, etc.), and **Priority** (`High`, `Medium`, `Low`).
   - Pick the **Due Date** and **Due Time**.
   - Select a **Reminder** (`At time of deadline`, `15 mins before`, `30 mins before`, `1 hour before`, `1 day before`).
   - Tap **Save Task**.

3. **Managing & Completing Tasks:**
   - Go to **My Tasks** to filter tasks by `Today`, `Upcoming`, `Pending`, or `Completed`.
   - Tap the checkbox on any task card to mark it as **Completed**.
   - Tap the **Edit** (pencil) or **Delete** (trashcan) icons on task cards to update or remove tasks.

4. **Viewing Progress & Calendar:**
   - Check the **Daily Progress** card on the Home screen to view completion percentages.
   - Tap **Calendar** in the bottom navigation to view monthly deadline distribution.

---

## 🧪 Unit Testing

Run unit tests directly in Android Studio or via command line:
```bash
./gradlew testDebugUnitTest
```
- **Test Suite Results**: `7 passed, 0 failed` (`TaskCalculatorTest.java` and `ExampleUnitTest.java`).
