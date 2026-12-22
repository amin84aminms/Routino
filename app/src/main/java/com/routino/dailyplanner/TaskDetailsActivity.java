
package com.routino.dailyplanner;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import android.icu.text.SimpleDateFormat;
import android.icu.util.ULocale;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class TaskDetailsActivity extends AppCompatActivity {

    private EditText etTitle, etDescription;
    private Spinner spCategory, spPriority;
    private TextView tvDate, tvTime;
    private Button btnUpdate;
    private SwitchCompat switchReminder;

    private DatabaseHelper databaseHelper;
    private int taskId;

    private String taskDate;
    private String taskTime;

    private static final int NOTIFICATION_PERMISSION_CODE = 1002;

    private final String[] categories = {
            "شخصی", "دانشگاه", "کار", "ورزش", "سایر"
    };

    private final String[] priorities = {
            "کم", "متوسط", "زیاد"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        etTitle = findViewById(R.id.etDetailTitle);
        etDescription = findViewById(R.id.etDetailDescription);
        spCategory = findViewById(R.id.spDetailCategory);
        spPriority = findViewById(R.id.spDetailPriority);
        tvDate = findViewById(R.id.tvDetailDate);
        tvTime = findViewById(R.id.tvDetailTime);
        btnUpdate = findViewById(R.id.btnUpdateTask);
        switchReminder = findViewById(R.id.switchDetailReminder);

        databaseHelper = new DatabaseHelper(this);

        taskId = getIntent().getIntExtra("task_id", -1);

        if (taskId == -1) {
            Toast.makeText(this, "شناسه فعالیت نامعتبر است",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupSpinners();
        loadTaskDetails();

        tvDate.setOnClickListener(v -> showDatePicker());
        tvTime.setOnClickListener(v -> showTimePicker());

        btnUpdate.setOnClickListener(v -> saveChanges());
    }

    private void setupSpinners() {

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        ) {
            @Override
            public android.view.View getView(
                    int position,
                    android.view.View convertView,
                    android.view.ViewGroup parent) {

                android.widget.TextView textView =
                        (android.widget.TextView) super.getView(
                                position, convertView, parent);

                textView.setTextColor(0xFFFFFFFF);
                textView.setTextSize(15);
                return textView;
            }

            @Override
            public android.view.View getDropDownView(
                    int position,
                    android.view.View convertView,
                    android.view.ViewGroup parent) {

                android.widget.TextView textView =
                        (android.widget.TextView) super.getDropDownView(
                                position, convertView, parent);

                textView.setTextColor(0xFFFFFFFF);
                textView.setBackgroundColor(0xFF16243A);
                textView.setPadding(20, 20, 20, 20);
                return textView;
            }
        };

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                priorities
        ) {
            @Override
            public android.view.View getView(
                    int position,
                    android.view.View convertView,
                    android.view.ViewGroup parent) {

                android.widget.TextView textView =
                        (android.widget.TextView) super.getView(
                                position, convertView, parent);

                textView.setTextColor(0xFFFFFFFF);
                textView.setTextSize(15);
                return textView;
            }

            @Override
            public android.view.View getDropDownView(
                    int position,
                    android.view.View convertView,
                    android.view.ViewGroup parent) {

                android.widget.TextView textView =
                        (android.widget.TextView) super.getDropDownView(
                                position, convertView, parent);

                textView.setTextColor(0xFFFFFFFF);
                textView.setBackgroundColor(0xFF16243A);
                textView.setPadding(20, 20, 20, 20);
                return textView;
            }
        };

        priorityAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spPriority.setAdapter(priorityAdapter);
    }

    private void loadTaskDetails() {

        Cursor cursor = databaseHelper.getTaskById(taskId);

        if (cursor == null) {
            Toast.makeText(this, "خطا در دریافت اطلاعات فعالیت",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        try {
            if (cursor.moveToFirst()) {

                etTitle.setText(cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TITLE)));

                etDescription.setText(cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESCRIPTION)));

                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY));

                String priority = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRIORITY));

                taskDate = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE));

                taskTime = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TIME));

                int reminderIndex = cursor.getColumnIndexOrThrow(
                        DatabaseHelper.COL_REMINDER_ENABLED);

                switchReminder.setChecked(
                        cursor.getInt(reminderIndex) == 1
                );

                spCategory.setSelection(findPosition(categories, category));
                spPriority.setSelection(findPosition(priorities, priority));

                updateDateText();
                updateTimeText();

            } else {
                Toast.makeText(this, "فعالیت پیدا نشد",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        } finally {
            cursor.close();
        }
    }

    private int findPosition(String[] items, String value) {
        for (int i = 0; i < items.length; i++) {
            if (items[i].equals(value)) {
                return i;
            }
        }
        return 0;
    }

    private Calendar getTaskCalendar() {

        Calendar calendar = Calendar.getInstance();

        try {
            java.text.SimpleDateFormat format =
                    new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US);

            format.setLenient(false);

            Date date = format.parse(taskDate);

            if (date != null) {
                calendar.setTime(date);
            }

        } catch (Exception ignored) {
        }

        return calendar;
    }

    private void showDatePicker() {

        Calendar calendar = getTaskCalendar();
        Calendar today = Calendar.getInstance();

        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    Calendar selected = Calendar.getInstance();

                    selected.set(year, month, dayOfMonth, 0, 0, 0);
                    selected.set(Calendar.MILLISECOND, 0);

                    if (selected.before(today)) {
                        Toast.makeText(
                                this,
                                "امکان انتخاب تاریخ گذشته وجود ندارد",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    java.text.SimpleDateFormat format =
                            new java.text.SimpleDateFormat(
                                    "yyyy-MM-dd",
                                    Locale.US
                            );

                    taskDate = format.format(selected.getTime());

                    updateDateText();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMinDate(today.getTimeInMillis());
        dialog.show();
    }

    private void showTimePicker() {

        int hour = 12;
        int minute = 0;

        try {
            String[] parts = taskTime.split(":");
            hour = Integer.parseInt(parts[0]);
            minute = Integer.parseInt(parts[1]);
        } catch (Exception ignored) {
        }

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {

                    String newTime = String.format(
                            Locale.US,
                            "%02d:%02d",
                            selectedHour,
                            selectedMinute
                    );

                    if (isSelectedDateTimeInPast(newTime)) {
                        Toast.makeText(
                                this,
                                "امکان انتخاب ساعت گذشته وجود ندارد",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    taskTime = newTime;
                    updateTimeText();
                },
                hour,
                minute,
                true
        );

        dialog.show();
    }

    private boolean isSelectedDateTimeInPast(String time) {

        Calendar selected = getTaskCalendar();

        String[] parts = time.split(":");

        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);

        selected.set(Calendar.HOUR_OF_DAY, hour);
        selected.set(Calendar.MINUTE, minute);
        selected.set(Calendar.SECOND, 0);
        selected.set(Calendar.MILLISECOND, 0);

        Calendar now = Calendar.getInstance();
        now.set(Calendar.SECOND, 0);
        now.set(Calendar.MILLISECOND, 0);

        return selected.before(now);
    }

    private void updateDateText() {
        tvDate.setText(convertToPersianDate(taskDate));
    }

    private void updateTimeText() {
        tvTime.setText(toPersianDigits(taskTime));
    }

    private void saveChanges() {

        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("عنوان فعالیت را وارد کن");
            etTitle.requestFocus();
            return;
        }

        if (taskDate == null || taskTime == null ||
                taskDate.trim().isEmpty() || taskTime.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "تاریخ و ساعت فعالیت معتبر نیست",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (isSelectedDateTimeInPast(taskTime)) {

            Toast.makeText(
                    this,
                    "تاریخ یا ساعت فعالیت گذشته است. زمان دیگری انتخاب کن.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        boolean reminderEnabled = switchReminder.isChecked();

        // درخواست مجوز اعلان در اندروید ۱۳ به بالا
        if (reminderEnabled &&
                Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    NOTIFICATION_PERMISSION_CODE
            );

            return;
        }

        boolean updated = databaseHelper.updateTask(
                taskId,
                title,
                description,
                spCategory.getSelectedItem().toString(),
                spPriority.getSelectedItem().toString(),
                taskDate,
                taskTime,
                reminderEnabled
        );

        if (updated) {

            ReminderManager reminderManager =
                    new ReminderManager(this);

            // ابتدا یادآوری‌های قبلی لغو می‌شوند
            reminderManager.cancelReminder(taskId);

            // در صورت روشن بودن یادآوری، زمان‌های جدید تنظیم می‌شوند
            if (reminderEnabled) {

                Calendar taskDateTime = getTaskCalendar();

                String[] timeParts = taskTime.split(":");

                taskDateTime.set(
                        Calendar.HOUR_OF_DAY,
                        Integer.parseInt(timeParts[0])
                );

                taskDateTime.set(
                        Calendar.MINUTE,
                        Integer.parseInt(timeParts[1])
                );

                taskDateTime.set(Calendar.SECOND, 0);
                taskDateTime.set(Calendar.MILLISECOND, 0);

                reminderManager.scheduleReminder(
                        taskId,
                        title,
                        taskDateTime.getTimeInMillis()
                );
            }

            Toast.makeText(
                    this,
                    "تغییرات با موفقیت ذخیره شد",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {
            Toast.makeText(
                    this,
                    "ذخیره تغییرات انجام نشد",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == NOTIFICATION_PERMISSION_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                saveChanges();

            } else {

                switchReminder.setChecked(false);

                Toast.makeText(
                        this,
                        "مجوز اعلان داده نشد؛ تغییرات بدون یادآوری ذخیره می‌شوند.",
                        Toast.LENGTH_LONG
                ).show();

                saveChanges();
            }
        }
    }

    private String convertToPersianDate(String date) {
        try {
            java.text.SimpleDateFormat gregorianFormat =
                    new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US);

            gregorianFormat.setLenient(false);

            Date gregorianDate = gregorianFormat.parse(date);

            ULocale persianLocale =
                    new ULocale("fa_IR@calendar=persian;numbers=arabext");

            SimpleDateFormat persianFormat =
                    new SimpleDateFormat("d MMMM yyyy", persianLocale);

            return persianFormat.format(gregorianDate);

        } catch (Exception e) {
            return date;
        }
    }

    private String toPersianDigits(String value) {

        String[] english = {
                "0", "1", "2", "3", "4",
                "5", "6", "7", "8", "9"
        };

        String[] persian = {
                "۰", "۱", "۲", "۳", "۴",
                "۵", "۶", "۷", "۸", "۹"
        };

        for (int i = 0; i < 10; i++) {
            value = value.replace(english[i], persian[i]);
        }

        return value;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
