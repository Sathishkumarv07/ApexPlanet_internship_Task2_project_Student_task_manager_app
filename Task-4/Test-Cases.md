# Task 4 — Test Cases and Test Execution Summary

## Test Matrix

| Test ID | Feature | Test Scenario | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **TC-01** | Student Registration | Create new account with valid name, email, department | Account created, session saved | **PASSED** |
| **TC-02** | Student Login | Sign in with registered credentials | Dashboard opens successfully | **PASSED** |
| **TC-03** | Invalid Login | Attempt login with blank email or password | Error error banner displayed | **PASSED** |
| **TC-04** | Add Task | Create new task with priority (High/Medium/Low) | Task saved in SQLite & Firestore | **PASSED** |
| **TC-05** | Edit Task | Modify existing task title, date, priority | Task details updated in DB & UI | **PASSED** |
| **TC-06** | Delete Task | Delete an assignment from list | Task removed from DB & UI | **PASSED** |
| **TC-07** | Task Reminder | AlarmManager triggers notification at due time | System notification banner displayed | **PASSED** |
| **TC-08** | Task Progress | Toggle completed tasks on dashboard | Progress percentage updates correctly | **PASSED** |
| **TC-09** | Firebase Integration | Insert/update/delete task | Document synced to Cloud Firestore | **PASSED** |
| **TC-10** | Retrofit REST API | Call `getGithubUser()` GET request | HTTP 200 OK & JSON payload in Logcat | **PASSED** |
| **TC-11** | Offline Testing | Disconnect network & perform task operations | App falls back to local SQLite | **PASSED** |

---

## Unit Test Execution Results
- **Test Runner**: JUnit 4 (`testDebugUnitTest`)
- **Total Tests**: 4
- **Passed**: 4
- **Failed**: 0
- **Skipped**: 0
- **Build Status**: SUCCESSFUL
