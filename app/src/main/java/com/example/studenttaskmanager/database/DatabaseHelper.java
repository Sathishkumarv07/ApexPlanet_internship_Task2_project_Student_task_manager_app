package com.example.studenttaskmanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studenttaskmanager.model.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "student_task_manager.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_TASKS = "tasks";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_PRIORITY = "priority";
    public static final String COLUMN_DUE_DATE = "due_date";
    public static final String COLUMN_DUE_TIME = "due_time";
    public static final String COLUMN_REMINDER = "reminder";
    public static final String COLUMN_SUBJECT = "subject";
    public static final String COLUMN_IS_COMPLETED = "is_completed";
    public static final String COLUMN_CREATED_AT = "created_at";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableQuery = "CREATE TABLE " + TABLE_TASKS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TITLE + " TEXT NOT NULL, "
                + COLUMN_DESCRIPTION + " TEXT, "
                + COLUMN_CATEGORY + " TEXT, "
                + COLUMN_SUBJECT + " TEXT, "
                + COLUMN_PRIORITY + " TEXT, "
                + COLUMN_DUE_DATE + " TEXT, "
                + COLUMN_DUE_TIME + " TEXT, "
                + COLUMN_REMINDER + " TEXT, "
                + COLUMN_IS_COMPLETED + " INTEGER DEFAULT 0, "
                + COLUMN_CREATED_AT + " INTEGER"
                + ");";
        db.execSQL(createTableQuery);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    // Insert Task
    public long insertTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TITLE, task.getTitle());
        cv.put(COLUMN_DESCRIPTION, task.getDescription());
        cv.put(COLUMN_CATEGORY, task.getCategory());
        cv.put(COLUMN_SUBJECT, task.getSubject());
        cv.put(COLUMN_PRIORITY, task.getPriority());
        cv.put(COLUMN_DUE_DATE, task.getDueDate());
        cv.put(COLUMN_DUE_TIME, task.getDueTime());
        cv.put(COLUMN_REMINDER, task.getReminder());
        cv.put(COLUMN_IS_COMPLETED, task.isCompleted() ? 1 : 0);
        cv.put(COLUMN_CREATED_AT, task.getCreatedAt());

        long id = db.insert(TABLE_TASKS, null, cv);
        task.setId(id);
        syncTaskToFirestore(task);
        return id;
    }

    private void syncTaskToFirestore(Task task) {
        try {
            FirebaseFirestore.getInstance().collection("tasks")
                    .document(String.valueOf(task.getId()))
                    .set(task);
        } catch (Exception ignored) {}
    }

    private void deleteFromFirestore(long id) {
        try {
            FirebaseFirestore.getInstance().collection("tasks")
                    .document(String.valueOf(id))
                    .delete();
        } catch (Exception ignored) {}
    }

    // Update Task
    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TITLE, task.getTitle());
        cv.put(COLUMN_DESCRIPTION, task.getDescription());
        cv.put(COLUMN_CATEGORY, task.getCategory());
        cv.put(COLUMN_SUBJECT, task.getSubject());
        cv.put(COLUMN_PRIORITY, task.getPriority());
        cv.put(COLUMN_DUE_DATE, task.getDueDate());
        cv.put(COLUMN_DUE_TIME, task.getDueTime());
        cv.put(COLUMN_REMINDER, task.getReminder());
        cv.put(COLUMN_IS_COMPLETED, task.isCompleted() ? 1 : 0);

        int rows = db.update(TABLE_TASKS, cv, COLUMN_ID + " = ?", new String[]{String.valueOf(task.getId())});
        syncTaskToFirestore(task);
        return rows;
    }

    // Toggle Task Completed
    public void toggleTaskCompleted(long taskId, boolean isCompleted) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_IS_COMPLETED, isCompleted ? 1 : 0);
        db.update(TABLE_TASKS, cv, COLUMN_ID + " = ?", new String[]{String.valueOf(taskId)});
        Task updatedTask = getTask(taskId);
        if (updatedTask != null) {
            syncTaskToFirestore(updatedTask);
        }
    }

    // Delete Task
    public int deleteTask(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_TASKS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        deleteFromFirestore(id);
        return rows;
    }

    // Get Single Task
    public Task getTask(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS, null, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        Task task = null;
        if (cursor != null && cursor.moveToFirst()) {
            task = cursorToTask(cursor);
            cursor.close();
        }
        return task;
    }

    // Get All Tasks
    public List<Task> getAllTasks() {
        return queryTasks(null, null, COLUMN_IS_COMPLETED + " ASC, " + COLUMN_DUE_DATE + " ASC");
    }

    // Get Tasks by Filter, Search, and Sort
    public List<Task> getFilteredTasks(String tabFilter, String searchQuery, String sortOrder) {
        String todayStr = getTodayString();
        List<String> conditions = new ArrayList<>();
        List<String> args = new ArrayList<>();

        if (tabFilter != null) {
            switch (tabFilter) {
                case "Today":
                    conditions.add(COLUMN_DUE_DATE + " = ?");
                    args.add(todayStr);
                    break;
                case "Upcoming":
                    conditions.add(COLUMN_DUE_DATE + " > ?");
                    args.add(todayStr);
                    conditions.add(COLUMN_IS_COMPLETED + " = 0");
                    break;
                case "Pending":
                    conditions.add(COLUMN_IS_COMPLETED + " = 0");
                    break;
                case "Completed":
                    conditions.add(COLUMN_IS_COMPLETED + " = 1");
                    break;
                case "All":
                default:
                    break;
            }
        }

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            conditions.add("(" + COLUMN_TITLE + " LIKE ? OR " + COLUMN_DESCRIPTION + " LIKE ? OR " + COLUMN_CATEGORY + " LIKE ? OR " + COLUMN_SUBJECT + " LIKE ?)");
            String queryArg = "%" + searchQuery.trim() + "%";
            args.add(queryArg);
            args.add(queryArg);
            args.add(queryArg);
            args.add(queryArg);
        }

        String selection = conditions.isEmpty() ? null : String.join(" AND ", conditions);
        String[] selectionArgs = args.isEmpty() ? null : args.toArray(new String[0]);

        String orderBy;
        if ("Priority".equalsIgnoreCase(sortOrder)) {
            orderBy = "CASE " + COLUMN_PRIORITY + " WHEN 'High' THEN 1 WHEN 'Medium' THEN 2 ELSE 3 END, " + COLUMN_DUE_DATE + " ASC";
        } else if ("Title".equalsIgnoreCase(sortOrder)) {
            orderBy = COLUMN_TITLE + " COLLATE NOCASE ASC";
        } else {
            // Default Due Date
            orderBy = COLUMN_IS_COMPLETED + " ASC, " + COLUMN_DUE_DATE + " ASC, " + COLUMN_DUE_TIME + " ASC";
        }

        return queryTasks(selection, selectionArgs, orderBy);
    }

    // Get Tasks For Specific Date (YYYY-MM-DD)
    public List<Task> getTasksForDate(String dateStr) {
        return queryTasks(COLUMN_DUE_DATE + " = ?", new String[]{dateStr},
                COLUMN_IS_COMPLETED + " ASC, " + COLUMN_DUE_TIME + " ASC");
    }

    // Get Dates that have tasks (for calendar markers)
    public Set<String> getDatesWithTasks() {
        Set<String> dates = new HashSet<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DISTINCT " + COLUMN_DUE_DATE + " FROM " + TABLE_TASKS + " WHERE " + COLUMN_DUE_DATE + " IS NOT NULL AND " + COLUMN_DUE_DATE + " != ''", null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                dates.add(cursor.getString(0));
            }
            cursor.close();
        }
        return dates;
    }

    // Statistics
    public int getTotalCount() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_TASKS);
    }

    public int getCompletedCount() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE " + COLUMN_IS_COMPLETED + " = 1");
    }

    public int getPendingCount() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE " + COLUMN_IS_COMPLETED + " = 0");
    }

    public int getTodayTotalCount() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE " + COLUMN_DUE_DATE + " = '" + getTodayString() + "'");
    }

    public int getTodayCompletedCount() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE " + COLUMN_DUE_DATE + " = '" + getTodayString() + "' AND " + COLUMN_IS_COMPLETED + " = 1");
    }

    private int getCount(String sql) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    private List<Task> queryTasks(String selection, String[] selectionArgs, String orderBy) {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS, null, selection, selectionArgs, null, null, orderBy);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToTask(cursor));
            }
            cursor.close();
        }
        return list;
    }

    private Task cursorToTask(Cursor cursor) {
        Task t = new Task();
        t.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        t.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
        t.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
        t.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)));
        int subjIdx = cursor.getColumnIndex(COLUMN_SUBJECT);
        if (subjIdx != -1 && !cursor.isNull(subjIdx)) {
            t.setSubject(cursor.getString(subjIdx));
        } else {
            t.setSubject("General");
        }
        t.setPriority(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)));
        t.setDueDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DUE_DATE)));
        t.setDueTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DUE_TIME)));
        t.setReminder(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REMINDER)));
        t.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_COMPLETED)) == 1);
        t.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT)));
        return t;
    }

    public static String getTodayString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Seed default tasks from the Stitch prototype design
    public void seedInitialDataIfEmpty() {
        if (getTotalCount() > 0) return;

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(cal.getTime());

        cal.add(Calendar.DAY_OF_YEAR, 1);
        String tomorrow = sdf.format(cal.getTime());

        cal.add(Calendar.DAY_OF_YEAR, 2);
        String threeDays = sdf.format(cal.getTime());

        cal.add(Calendar.DAY_OF_YEAR, 3);
        String nextWeek = sdf.format(cal.getTime());

        // Tasks matching Stitch prototype screens:
        insertTask(new Task(
                "Complete Data Structures Assignment",
                "Implement AVL tree rotations (LL, RR, LR, RL), write unit tests for insertion and deletion edge cases, and upload the compiled PDF report to the CS204 Canvas portal.",
                "Assignment",
                "CS204",
                "High",
                today,
                "05:00 PM",
                "30 mins before",
                false
        ));

        insertTask(new Task(
                "Read Chapter 4 Operating Systems",
                "Review CPU scheduling algorithms (Round Robin, Multilevel Feedback Queue) and prepare summary notes for Thursday's discussion.",
                "Study",
                "CS301",
                "Medium",
                today,
                "07:30 PM",
                "15 mins before",
                true
        ));

        insertTask(new Task(
                "Submit Physics Lab Report 3",
                "Analyze diffraction grating spectrometer measurements, calculate percentage error, and format graphs according to IEEE style guide.",
                "Assignment",
                "PHYS202",
                "High",
                today,
                "11:59 PM",
                "1 hour before",
                true
        ));

        insertTask(new Task(
                "Algorithms Midterm Prep",
                "Practice dynamic programming problem sets: Longest Common Subsequence and 0/1 Knapsack.",
                "Exam",
                "CS401",
                "High",
                tomorrow,
                "02:00 PM",
                "1 day before",
                false
        ));

        insertTask(new Task(
                "Mobile App UI Prototype",
                "Finalize high-fidelity interactive wireframes for semester group project demo.",
                "Project",
                "SE302",
                "Medium",
                threeDays,
                "06:00 PM",
                "30 mins before",
                false
        ));

        insertTask(new Task(
                "Purchase Calculus Textbook",
                "Pick up 9th edition Stewart Calculus from university campus bookstore.",
                "Personal",
                "MATH101",
                "Low",
                nextWeek,
                "12:00 PM",
                "None",
                false
        ));
    }

    public void fetchTasksFromFirestore() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("tasks")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                        String title = document.getString("title");
                        String subject = document.getString("subject");
                        String description = document.getString("description");
                        String category = document.getString("category");
                        String priority = document.getString("priority");
                        String dueDate = document.getString("dueDate");
                        Boolean completed = document.getBoolean("completed");

                        android.util.Log.d("FIREBASE_TASK", "Title: " + title);
                        android.util.Log.d("FIREBASE_TASK", "Subject: " + subject);
                        android.util.Log.d("FIREBASE_TASK", "Description: " + description);
                        android.util.Log.d("FIREBASE_TASK", "Category: " + category);
                        android.util.Log.d("FIREBASE_TASK", "Priority: " + priority);
                        android.util.Log.d("FIREBASE_TASK", "Due Date: " + dueDate);
                        android.util.Log.d("FIREBASE_TASK", "Completed: " + completed);
                    }
                })
                .addOnFailureListener(e ->
                        android.util.Log.e("FIREBASE_TASK", "Error fetching tasks", e)
                );
    }
}
