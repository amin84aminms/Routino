
package com.routino.dailyplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Routino.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_TASKS = "tasks";

    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_CATEGORY = "category";
    public static final String COL_PRIORITY = "priority";
    public static final String COL_DATE = "task_date";
    public static final String COL_TIME = "task_time";
    public static final String COL_DONE = "is_done";
    public static final String COL_REMINDER_ENABLED = "reminder_enabled";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_TASKS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_CATEGORY + " TEXT, " +
                COL_PRIORITY + " TEXT, " +
                COL_DATE + " TEXT, " +
                COL_TIME + " TEXT, " +
                COL_DONE + " INTEGER DEFAULT 0, " +
                COL_REMINDER_ENABLED + " INTEGER DEFAULT 1" +
                ")";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            db.execSQL(
                    "ALTER TABLE " + TABLE_TASKS +
                            " ADD COLUMN " + COL_REMINDER_ENABLED +
                            " INTEGER DEFAULT 1"
            );
        }
    }

    // افزودن فعالیت با یادآوری پیش‌فرض فعال
    public long insertTask(
            String title,
            String description,
            String category,
            String priority,
            String date,
            String time
    ) {
        return insertTask(
                title,
                description,
                category,
                priority,
                date,
                time,
                true
        );
    }

    // افزودن فعالیت با تنظیم دلخواه یادآوری
    public long insertTask(
            String title,
            String description,
            String category,
            String priority,
            String date,
            String time,
            boolean reminderEnabled
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_CATEGORY, category);
        values.put(COL_PRIORITY, priority);
        values.put(COL_DATE, date);
        values.put(COL_TIME, time);
        values.put(COL_DONE, 0);
        values.put(COL_REMINDER_ENABLED, reminderEnabled ? 1 : 0);

        return db.insert(TABLE_TASKS, null, values);
    }

    public Cursor getAllTasks() {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_TASKS,
                null,
                null,
                null,
                null,
                null,
                getPriorityOrder()
        );
    }

    public Cursor getTaskById(int taskId) {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_TASKS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(taskId)},
                null,
                null,
                null
        );
    }

    public boolean updateTaskStatus(int taskId, boolean isDone) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_DONE, isDone ? 1 : 0);

        return db.update(
                TABLE_TASKS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(taskId)}
        ) > 0;
    }

    public boolean deleteTask(int taskId) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_TASKS,
                COL_ID + "=?",
                new String[]{String.valueOf(taskId)}
        ) > 0;
    }

    // ویرایش فعالیت بدون تغییر تنظیم قبلی یادآوری
    public boolean updateTask(
            int taskId,
            String title,
            String description,
            String category,
            String priority,
            String date,
            String time
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_CATEGORY, category);
        values.put(COL_PRIORITY, priority);
        values.put(COL_DATE, date);
        values.put(COL_TIME, time);

        return db.update(
                TABLE_TASKS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(taskId)}
        ) > 0;
    }

    // ویرایش فعالیت همراه با تنظیم یادآوری
    public boolean updateTask(
            int taskId,
            String title,
            String description,
            String category,
            String priority,
            String date,
            String time,
            boolean reminderEnabled
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_CATEGORY, category);
        values.put(COL_PRIORITY, priority);
        values.put(COL_DATE, date);
        values.put(COL_TIME, time);
        values.put(COL_REMINDER_ENABLED, reminderEnabled ? 1 : 0);

        return db.update(
                TABLE_TASKS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(taskId)}
        ) > 0;
    }

    public int getTotalTasks() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TASKS,
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    public int getCompletedTasks() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TASKS +
                        " WHERE " + COL_DONE + " = 1",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    public int getRemainingTasks() {
        return getTotalTasks() - getCompletedTasks();
    }

    public Cursor getTasksByDate(String date) {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_TASKS,
                null,
                COL_DATE + "=?",
                new String[]{date},
                null,
                null,
                getPriorityOrder()
        );
    }

    // فیلتر ترکیبی تمام فعالیت‌ها
    public Cursor getTasksByFilter(
            String startDate,
            String endDate,
            String category,
            String priority,
            String status,
            String startTime,
            String endTime,
            boolean timeWraps,
            String searchText
    ) {

        SQLiteDatabase db = getReadableDatabase();

        StringBuilder selection = new StringBuilder();
        ArrayList<String> args = new ArrayList<>();

        if (startDate != null && !startDate.isEmpty()) {
            selection.append(COL_DATE).append(">=?");
            args.add(startDate);
        }

        if (endDate != null && !endDate.isEmpty()) {
            if (selection.length() > 0) {
                selection.append(" AND ");
            }

            selection.append(COL_DATE).append("<=?");
            args.add(endDate);
        }

        if (category != null && !category.equals("همه دسته‌ها")) {
            if (selection.length() > 0) {
                selection.append(" AND ");
            }

            selection.append(COL_CATEGORY).append("=?");
            args.add(category);
        }

        if (priority != null && !priority.equals("همه اولویت‌ها")) {
            if (selection.length() > 0) {
                selection.append(" AND ");
            }

            selection.append(COL_PRIORITY).append("=?");
            args.add(priority);
        }

        if (status != null && !status.equals("همه وضعیت‌ها")) {
            if (selection.length() > 0) {
                selection.append(" AND ");
            }

            if (status.equals("انجام‌شده")) {
                selection.append(COL_DONE).append("=1");
            } else {
                selection.append(COL_DONE).append("=0");
            }
        }

        if (startTime != null && endTime != null) {
            if (selection.length() > 0) {
                selection.append(" AND ");
            }

            if (timeWraps) {
                selection.append("(")
                        .append(COL_TIME).append(">=? OR ")
                        .append(COL_TIME).append("<?)");
            } else {
                selection.append(COL_TIME).append(">=? AND ")
                        .append(COL_TIME).append("<=?");
            }

            args.add(startTime);
            args.add(endTime);
        }

        if (searchText != null && !searchText.trim().isEmpty()) {
            if (selection.length() > 0) {
                selection.append(" AND ");
            }

            selection.append(COL_TITLE).append(" LIKE ?");
            args.add("%" + searchText.trim() + "%");
        }

        return db.query(
                TABLE_TASKS,
                null,
                selection.length() > 0 ? selection.toString() : null,
                args.isEmpty() ? null : args.toArray(new String[0]),
                null,
                null,
                getPriorityOrder()
        );
    }

    // دریافت تاریخ فعالیت‌های ثبت‌شده در یک بازه
    public Set<String> getTaskDatesInRange(String startDate, String endDate) {

        Set<String> taskDates = new HashSet<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                true,
                TABLE_TASKS,
                new String[]{COL_DATE},
                COL_DATE + ">=? AND " + COL_DATE + "<=? AND "
                        + COL_DATE + " IS NOT NULL AND "
                        + COL_DATE + " != ''",
                new String[]{startDate, endDate},
                null,
                null,
                COL_DATE + " ASC",
                null
        );

        try {
            while (cursor.moveToNext()) {

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_DATE)
                );

                taskDates.add(date);
            }
        } finally {
            cursor.close();
        }

        return taskDates;
    }

    // دریافت وضعیت یادآوری یک فعالیت
    public boolean isReminderEnabled(int taskId) {

        Cursor cursor = getTaskById(taskId);

        try {
            if (cursor.moveToFirst()) {
                int index = cursor.getColumnIndexOrThrow(
                        COL_REMINDER_ENABLED
                );

                return cursor.getInt(index) == 1;
            }
        } finally {
            cursor.close();
        }

        return false;
    }

    private String getPriorityOrder() {

        return "CASE " + COL_PRIORITY +
                " WHEN 'زیاد' THEN 0" +
                " WHEN 'متوسط' THEN 1" +
                " WHEN 'کم' THEN 2" +
                " ELSE 3 END ASC, " +
                COL_ID + " DESC";
    }
}
