
package com.routino.dailyplanner;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTaskTitle, etTaskDescription;
    private Spinner spCategory, spPriority;
    private Button btnSelectDate, btnSelectTime, btnSaveTask;
    private SwitchCompat switchReminder;

    private Calendar selectedDate = Calendar.getInstance();
    private String selectedTime = "";

    private DatabaseHelper databaseHelper;

    private static final int NOTIFICATION_PERMISSION_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        databaseHelper = new DatabaseHelper(this);

        etTaskTitle = findViewById(R.id.etTaskTitle);
        etTaskDescription = findViewById(R.id.etTaskDescription);

        spCategory = findViewById(R.id.spCategory);
        spPriority = findViewById(R.id.spPriority);

        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSelectTime = findViewById(R.id.btnSelectTime);
        btnSaveTask = findViewById(R.id.btnSaveTask);

        switchReminder = findViewById(R.id.switchReminder);

        switchReminder.setChecked(true);

        setupSpinners();
        updateDateButton();

        btnSelectDate.setOnClickListener(v -> showDatePicker());
        btnSelectTime.setOnClickListener(v -> showTimePicker());
        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void setupSpinners() {

        String[] categories = {
                "شخصی",
                "دانشگاه",
                "کار",
                "ورزش",
                "سایر"
        };

        String[] priorities = {
                "کم",
                "متوسط",
                "زیاد"
        };

        ArrayAdapter<String> categoryAdapter =
                new ArrayAdapter<String>(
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
                        textView.setTextSize(14);
                        textView.setPadding(12, 0, 12, 0);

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
                        textView.setTextSize(14);
                        textView.setBackgroundColor(0xFF16243A);
                        textView.setPadding(20, 16, 20, 16);

                        return textView;
                    }
                };

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategory.setAdapter(categoryAdapter);

        ArrayAdapter<String> priorityAdapter =
                new ArrayAdapter<String>(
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
                        textView.setTextSize(14);
                        textView.setPadding(12, 0, 12, 0);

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
                        textView.setTextSize(14);
                        textView.setBackgroundColor(0xFF16243A);
                        textView.setPadding(20, 16, 20, 16);

                        return textView;
                    }
                };

        priorityAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spPriority.setAdapter(priorityAdapter);
    }

    private void updateDateButton() {

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("yyyy/MM/dd", Locale.US);

        btnSelectDate.setText(
                dateFormat.format(selectedDate.getTime())
        );
    }

    private void showDatePicker() {

        Calendar today = Calendar.getInstance();

        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    selectedDate.set(year, month, dayOfMonth);
                    updateDateButton();
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );

        datePicker.getDatePicker().setMinDate(today.getTimeInMillis());
        datePicker.show();
    }

    private void showTimePicker() {

        Calendar now = Calendar.getInstance();

        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {

                    String newTime = String.format(
                            Locale.US,
                            "%02d:%02d",
                            hourOfDay,
                            minute
                    );

                    if (isTimeInPast(newTime)) {

                        Toast.makeText(
                                this,
                                "امکان انتخاب ساعت گذشته وجود ندارد",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    selectedTime = newTime;
                    btnSelectTime.setText(selectedTime);
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                true
        );

        timePicker.show();
    }

    private boolean isTimeInPast(String time) {

        Calendar selectedDateTime = (Calendar) selectedDate.clone();

        String[] parts = time.split(":");

        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);

        selectedDateTime.set(Calendar.HOUR_OF_DAY, hour);
        selectedDateTime.set(Calendar.MINUTE, minute);
        selectedDateTime.set(Calendar.SECOND, 0);
        selectedDateTime.set(Calendar.MILLISECOND, 0);

        Calendar now = Calendar.getInstance();

        now.set(Calendar.SECOND, 0);
        now.set(Calendar.MILLISECOND, 0);

        return selectedDateTime.before(now);
    }

    private void saveTask() {

        String title = etTaskTitle.getText().toString().trim();

        String description =
                etTaskDescription.getText().toString().trim();

        String category =
                spCategory.getSelectedItem().toString();

        String priority =
                spPriority.getSelectedItem().toString();

        boolean reminderEnabled = switchReminder.isChecked();

        if (title.isEmpty()) {
            etTaskTitle.setError("عنوان فعالیت را وارد کنید");
            etTaskTitle.requestFocus();
            return;
        }

        if (selectedTime.isEmpty()) {

            Toast.makeText(
                    this,
                    "لطفاً ساعت فعالیت را انتخاب کنید",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (isTimeInPast(selectedTime)) {

            Toast.makeText(
                    this,
                    "تاریخ یا ساعت انتخاب‌شده گذشته است. لطفاً زمان دیگری انتخاب کنید.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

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

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        String date = dateFormat.format(selectedDate.getTime());

        long result = databaseHelper.insertTask(
                title,
                description,
                category,
                priority,
                date,
                selectedTime,
                reminderEnabled
        );

        if (result != -1) {

            // تنظیم زمان یادآوری
            if (reminderEnabled) {

                Calendar taskDateTime = (Calendar) selectedDate.clone();

                String[] timeParts = selectedTime.split(":");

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

                ReminderManager reminderManager =
                        new ReminderManager(this);

                reminderManager.scheduleReminder(
                        (int) result,
                        title,
                        taskDateTime.getTimeInMillis()
                );
            }

            Toast.makeText(
                    this,
                    "فعالیت با موفقیت ذخیره شد!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "ذخیره فعالیت ناموفق بود!",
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

                saveTask();

            } else {

                switchReminder.setChecked(false);

                Toast.makeText(
                        this,
                        "مجوز اعلان داده نشد؛ فعالیت بدون یادآوری ذخیره می‌شود.",
                        Toast.LENGTH_LONG
                ).show();

                saveTask();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
