
package com.routino.dailyplanner;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.icu.text.SimpleDateFormat;
import android.icu.util.Calendar;
import android.icu.util.ULocale;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private LinearLayout taskContainer;
    private LinearLayout filterPanel;
    private TextView tvDate;
    private TextView tvTotal;
    private TextView tvCompleted;
    private TextView tvRemaining;
    private TextView tvShowAll;
    private TextView tvProgressTitle;
    private TextView tvTasksTitle;
    private TextView tvSelectedFilterDate;
    private TextView tvSelectedTimeRange;
    private ProgressBar progressBar;
    private EditText etSearchTask;
    private Spinner spDateFilter;
    private Spinner spTimeFilter;
    private Spinner spTaskFilter;
    private Spinner spPriorityFilter;
    private Spinner spStatusFilter;

    private boolean showAllTasks = false;
    private boolean filtersExpanded = false;

    private String selectedCategory = "همه دسته‌ها";
    private String selectedPriority = "همه اولویت‌ها";
    private String selectedStatus = "همه وضعیت‌ها";
    private String selectedDateMode = "امروز";
    private String selectedTimeMode = "همه ساعات";

    private String customDate = null;
    private String customStartTime = null;
    private String customEndTime = null;

    private final ULocale persianLocale =
            new ULocale("fa_IR@calendar=persian;numbers=arabext");

    private final String[] persianMonths = {
            "فروردین", "اردیبهشت", "خرداد",
            "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر",
            "دی", "بهمن", "اسفند"
    };

    private int color(int resource) {
        return androidx.core.content.ContextCompat.getColor(this, resource);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        getWindow().setStatusBarColor(color(R.color.app_background));
        getWindow().setNavigationBarColor(color(R.color.app_background));

        if (android.os.Build.VERSION.SDK_INT >= 26) {
            boolean light = !isDarkTheme();
            getWindow().getDecorView().setSystemUiVisibility(
                    light
                            ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                            | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                            : 0
            );
        }

        updateUserGreeting();

        findViewById(R.id.btnSettings).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
        });

        databaseHelper = new DatabaseHelper(this);

        tvDate = findViewById(R.id.tvDate);
        tvTotal = findViewById(R.id.tvTotal);
        tvCompleted = findViewById(R.id.tvCompleted);
        tvRemaining = findViewById(R.id.tvRemaining);
        progressBar = findViewById(R.id.progressBar);
        taskContainer = findViewById(R.id.taskContainer);

        tvShowAll = findViewById(R.id.tvShowAll);
        tvProgressTitle = findViewById(R.id.tvProgressTitle);
        tvTasksTitle = findViewById(R.id.tvTasksTitle);

        etSearchTask = findViewById(R.id.etSearchTask);
        filterPanel = findViewById(R.id.filterPanel);

        tvSelectedFilterDate = findViewById(R.id.tvSelectedFilterDate);
        tvSelectedTimeRange = findViewById(R.id.tvSelectedTimeRange);

        spDateFilter = findViewById(R.id.spDateFilter);
        spTimeFilter = findViewById(R.id.spTimeFilter);
        spTaskFilter = findViewById(R.id.spTaskFilter);
        spPriorityFilter = findViewById(R.id.spPriorityFilter);
        spStatusFilter = findViewById(R.id.spStatusFilter);

        setupAllSpinners();

        findViewById(R.id.btnCalendar).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CalendarActivity.class));
        });

        findViewById(R.id.btnReports).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ReportsActivity.class));
        });

        findViewById(R.id.btnToggleFilters).setOnClickListener(v -> {
            filtersExpanded = !filtersExpanded;
            filterPanel.setVisibility(filtersExpanded ? View.VISIBLE : View.GONE);

            ((TextView) findViewById(R.id.btnToggleFilters))
                    .setText(filtersExpanded ? "بستن فیلترها  −" : "فیلترها  ☷");
        });

        findViewById(R.id.btnSelectFilterDate).setOnClickListener(v ->
                showPersianDatePicker()
        );

        findViewById(R.id.btnSelectTimeRange).setOnClickListener(v ->
                showCustomTimePicker()
        );

        findViewById(R.id.btnClearFilters).setOnClickListener(v ->
                clearAllFilters()
        );

        etSearchTask.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadTasks();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        tvShowAll.setOnClickListener(v -> {
            showAllTasks = !showAllTasks;

            if (showAllTasks) {
                tvShowAll.setText("نمایش امروز");
                tvProgressTitle.setText("آمار همه فعالیت‌ها");
                tvTasksTitle.setText("تمام فعالیت‌ها");
                selectedDateMode = "همه روزها";
                spDateFilter.setSelection(0);
            } else {
                tvShowAll.setText("مشاهده همه");
                tvProgressTitle.setText("برنامه امروز");
                tvTasksTitle.setText("فعالیت‌های امروز");
                selectedDateMode = "امروز";
                spDateFilter.setSelection(1);
            }

            customDate = null;
            tvSelectedFilterDate.setText("تاریخی انتخاب نشده");
            loadTasks();
        });

        showCurrentDate();

        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddTaskActivity.class));
        });

        loadTasks();
    }

    private boolean isDarkTheme() {
        int nightMode = getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;

        return nightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    private void setupAllSpinners() {

        setupSpinner(spDateFilter, new String[]{
                "همه روزها",
                "امروز",
                "فردا",
                "این هفته",
                "هفته آینده",
                "انتخاب تاریخ"
        }, position -> {
            selectedDateMode = spDateFilter.getSelectedItem().toString();

            if (!selectedDateMode.equals("انتخاب تاریخ")) {
                customDate = null;
                tvSelectedFilterDate.setText("تاریخ انتخابی: ندارد");
            } else {
                showPersianDatePicker();
            }

            showAllTasks = selectedDateMode.equals("همه روزها");
            updateShowAllLabels();
            loadTasks();
        });

        setupSpinner(spTimeFilter, new String[]{
                "همه ساعات",
                "صبح (۵ تا ۱۲)",
                "ظهر (۱۲ تا ۱۵)",
                "عصر (۱۵ تا ۱۹)",
                "شب (۱۹ تا ۵)",
                "بازه دلخواه"
        }, position -> {
            selectedTimeMode = spTimeFilter.getSelectedItem().toString();

            if (selectedTimeMode.equals("بازه دلخواه")) {
                showCustomTimePicker();
            }

            loadTasks();
        });

        setupSpinner(spTaskFilter, new String[]{
                "همه دسته‌ها",
                "شخصی",
                "دانشگاه",
                "کار",
                "ورزش",
                "سایر"
        }, position -> {
            selectedCategory = spTaskFilter.getSelectedItem().toString();
            loadTasks();
        });

        setupSpinner(spPriorityFilter, new String[]{
                "همه اولویت‌ها",
                "زیاد",
                "متوسط",
                "کم"
        }, position -> {
            selectedPriority = spPriorityFilter.getSelectedItem().toString();
            loadTasks();
        });

        setupSpinner(spStatusFilter, new String[]{
                "همه وضعیت‌ها",
                "انجام‌شده",
                "انجام‌نشده"
        }, position -> {
            selectedStatus = spStatusFilter.getSelectedItem().toString();
            loadTasks();
        });
    }

    private interface SpinnerSelectionListener {
        void onSelected(int position);
    }

    private void setupSpinner(
            Spinner spinner,
            String[] items,
            SpinnerSelectionListener listener
    ) {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                items
        ) {
            private TextView createTextView(String text, boolean dropdown) {
                TextView textView = new TextView(MainActivity.this);
                textView.setText(text);
                textView.setTextColor(color(
                        dropdown ? R.color.dropdown_text : R.color.primary_text
                ));
                textView.setTextSize(13);
                textView.setGravity(Gravity.CENTER_VERTICAL);
                textView.setPadding(
                        dp(12),
                        dropdown ? dp(12) : dp(8),
                        dp(12),
                        dropdown ? dp(12) : dp(8)
                );

                if (dropdown) {
                    textView.setBackgroundColor(color(R.color.dropdown_background));
                }

                return textView;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                return createTextView(getItem(position), false);
            }

            @Override
            public View getDropDownView(
                    int position,
                    View convertView,
                    ViewGroup parent
            ) {
                return createTextView(getItem(position), true);
            }
        };

        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(
                    AdapterView<?> parent,
                    View view,
                    int position,
                    long id
            ) {
                if (listener != null) {
                    listener.onSelected(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void updateShowAllLabels() {
        if (showAllTasks) {
            tvShowAll.setText("نمایش امروز");
            tvProgressTitle.setText("آمار همه فعالیت‌ها");
            tvTasksTitle.setText("تمام فعالیت‌ها");
        } else {
            tvShowAll.setText("مشاهده همه");
            tvProgressTitle.setText("برنامه امروز");
            tvTasksTitle.setText("فعالیت‌های امروز");
        }
    }

    private void clearAllFilters() {
        etSearchTask.setText("");

        spDateFilter.setSelection(1);
        spTimeFilter.setSelection(0);
        spTaskFilter.setSelection(0);
        spPriorityFilter.setSelection(0);
        spStatusFilter.setSelection(0);

        selectedDateMode = "امروز";
        selectedTimeMode = "همه ساعات";
        selectedCategory = "همه دسته‌ها";
        selectedPriority = "همه اولویت‌ها";
        selectedStatus = "همه وضعیت‌ها";

        customDate = null;
        customStartTime = null;
        customEndTime = null;

        tvSelectedFilterDate.setText("تاریخی انتخاب نشده");
        tvSelectedTimeRange.setText("بازه‌ای انتخاب نشده");

        showAllTasks = false;
        updateShowAllLabels();

        loadTasks();
    }

    private void showCurrentDate() {
        SimpleDateFormat format =
                new SimpleDateFormat("EEEE، d MMMM", persianLocale);
        tvDate.setText(format.format(new Date()));
    }

    private String[] getDateRange() {

        if (selectedDateMode.equals("همه روزها")) {
            return new String[]{null, null};
        }

        Calendar calendar = Calendar.getInstance(persianLocale);
        calendar.setTime(new Date());

        if (selectedDateMode.equals("انتخاب تاریخ")) {
            if (customDate == null) {
                return new String[]{null, null};
            }
            return new String[]{customDate, customDate};
        }

        if (selectedDateMode.equals("فردا")) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            String date = formatIso(calendar.getTime());
            return new String[]{date, date};
        }

        if (selectedDateMode.equals("این هفته") ||
                selectedDateMode.equals("هفته آینده")) {

            int firstDay = calendar.getFirstDayOfWeek();
            int currentDay = calendar.get(Calendar.DAY_OF_WEEK);
            int offset = (currentDay - firstDay + 7) % 7;

            calendar.add(Calendar.DAY_OF_MONTH, -offset);

            if (selectedDateMode.equals("هفته آینده")) {
                calendar.add(Calendar.DAY_OF_MONTH, 7);
            }

            String start = formatIso(calendar.getTime());
            calendar.add(Calendar.DAY_OF_MONTH, 6);
            String end = formatIso(calendar.getTime());

            return new String[]{start, end};
        }

        String today = getTodayDate();
        return new String[]{today, today};
    }

    private String formatIso(Date date) {
        java.text.SimpleDateFormat format =
                new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return format.format(date);
    }

    private String getTodayDate() {
        return formatIso(new Date());
    }

    private void showPersianDatePicker() {

        Calendar calendar = Calendar.getInstance(persianLocale);

        if (customDate != null) {
            try {
                java.text.SimpleDateFormat format =
                        new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US);
                calendar.setTime(format.parse(customDate));
            } catch (Exception ignored) {
            }
        }

        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH);
        int currentDay = calendar.get(Calendar.DAY_OF_MONTH);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setPadding(dp(20), dp(20), dp(20), dp(20));
        layout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        NumberPicker dayPicker = new NumberPicker(this);
        NumberPicker monthPicker = new NumberPicker(this);
        NumberPicker yearPicker = new NumberPicker(this);

        dayPicker.setMinValue(1);
        dayPicker.setMaxValue(31);
        dayPicker.setValue(currentDay);

        monthPicker.setMinValue(0);
        monthPicker.setMaxValue(11);
        monthPicker.setDisplayedValues(persianMonths);
        monthPicker.setValue(currentMonth);

        yearPicker.setMinValue(currentYear - 5);
        yearPicker.setMaxValue(currentYear + 5);
        yearPicker.setValue(currentYear);

        layout.addView(dayPicker, new LinearLayout.LayoutParams(0, dp(150), 1));
        layout.addView(monthPicker, new LinearLayout.LayoutParams(0, dp(150), 1));
        layout.addView(yearPicker, new LinearLayout.LayoutParams(0, dp(150), 1));

        Runnable updateMaxDay = () -> {
            Calendar temp = Calendar.getInstance(persianLocale);
            temp.clear();
            temp.set(yearPicker.getValue(), monthPicker.getValue(), 1);

            int max = temp.getActualMaximum(Calendar.DAY_OF_MONTH);
            dayPicker.setMaxValue(max);

            if (dayPicker.getValue() > max) {
                dayPicker.setValue(max);
            }
        };

        monthPicker.setOnValueChangedListener(
                (picker, oldValue, newValue) -> updateMaxDay.run()
        );

        yearPicker.setOnValueChangedListener(
                (picker, oldValue, newValue) -> updateMaxDay.run()
        );

        new AlertDialog.Builder(this)
                .setTitle("انتخاب تاریخ شمسی")
                .setView(layout)
                .setPositiveButton("تأیید", (dialog, which) -> {

                    Calendar selected = Calendar.getInstance(persianLocale);
                    selected.clear();
                    selected.set(
                            yearPicker.getValue(),
                            monthPicker.getValue(),
                            dayPicker.getValue()
                    );

                    customDate = formatIso(selected.getTime());
                    selectedDateMode = "انتخاب تاریخ";

                    tvSelectedFilterDate.setText(
                            "تاریخ انتخابی: " +
                                    toPersianDigits(
                                            dayPicker.getValue() + " " +
                                                    persianMonths[monthPicker.getValue()] +
                                                    " " + yearPicker.getValue()
                                    )
                    );

                    loadTasks();
                })
                .setNegativeButton("انصراف", null)
                .show();
    }

    private void showCustomTimePicker() {

        TimePickerDialog startDialog = new TimePickerDialog(
                this,
                (TimePicker view, int hour, int minute) -> {

                    customStartTime = String.format(
                            Locale.US, "%02d:%02d", hour, minute
                    );

                    TimePickerDialog endDialog = new TimePickerDialog(
                            this,
                            (endView, endHour, endMinute) -> {

                                customEndTime = String.format(
                                        Locale.US,
                                        "%02d:%02d",
                                        endHour,
                                        endMinute
                                );

                                selectedTimeMode = "بازه دلخواه";

                                tvSelectedTimeRange.setText(
                                        "از " + toPersianDigits(customStartTime) +
                                                " تا " +
                                                toPersianDigits(customEndTime)
                                );

                                loadTasks();
                            },
                            18,
                            0,
                            true
                    );

                    endDialog.setTitle("ساعت پایان");
                    endDialog.show();
                },
                9,
                0,
                true
        );

        startDialog.setTitle("ساعت شروع");
        startDialog.show();
    }

    private String[] getTimeRange() {

        switch (selectedTimeMode) {
            case "صبح (۵ تا ۱۲)":
                return new String[]{"05:00", "11:59", "false"};

            case "ظهر (۱۲ تا ۱۵)":
                return new String[]{"12:00", "14:59", "false"};

            case "عصر (۱۵ تا ۱۹)":
                return new String[]{"15:00", "18:59", "false"};

            case "شب (۱۹ تا ۵)":
                return new String[]{"19:00", "05:00", "true"};

            case "بازه دلخواه":
                if (customStartTime != null && customEndTime != null) {
                    boolean wraps = customStartTime.compareTo(customEndTime) > 0;
                    return new String[]{
                            customStartTime,
                            customEndTime,
                            String.valueOf(wraps)
                    };
                }
                return new String[]{null, null, "false"};

            default:
                return new String[]{null, null, "false"};
        }
    }

    private void loadTasks() {

        if (taskContainer == null || databaseHelper == null) {
            return;
        }

        taskContainer.removeAllViews();

        String[] dates = getDateRange();
        String[] times = getTimeRange();

        Cursor cursor = databaseHelper.getTasksByFilter(
                dates[0],
                dates[1],
                selectedCategory,
                selectedPriority,
                selectedStatus,
                times[0],
                times[1],
                Boolean.parseBoolean(times[2]),
                etSearchTask.getText().toString().trim()
        );

        int total = 0;
        int completed = 0;

        try {
            if (cursor != null && cursor.moveToFirst()) {

                do {
                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)
                    );

                    String title = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TITLE)
                    );

                    String category = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY)
                    );

                    String priority = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRIORITY)
                    );

                    String date = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE)
                    );

                    String time = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TIME)
                    );

                    boolean isDone = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DONE)
                    ) == 1;

                    total++;

                    if (isDone) {
                        completed++;
                    }

                    addTaskCard(id, title, category, priority, date, time, isDone);

                } while (cursor.moveToNext());

            } else {
                TextView emptyView = new TextView(this);
                emptyView.setText("فعالیتی با این مشخصات پیدا نشد.");
                emptyView.setTextColor(color(R.color.task_empty_text));
                emptyView.setTextSize(14);
                emptyView.setGravity(Gravity.CENTER);
                emptyView.setPadding(0, dp(35), 0, dp(35));
                taskContainer.addView(emptyView);
            }

        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        updateDashboard(total, completed);
    }

    private void updateDashboard(int total, int completed) {

        int remaining = total - completed;
        int percentage = total > 0 ? (completed * 100) / total : 0;

        tvTotal.setText(toPersianDigits(String.valueOf(total)));
        tvCompleted.setText(toPersianDigits(completed + " از " + total));
        tvRemaining.setText(toPersianDigits(String.valueOf(remaining)));

        progressBar.setProgress(percentage);
    }

    private void addTaskCard(
            int id,
            String title,
            String category,
            String priority,
            String date,
            String time,
            boolean isDone
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackgroundResource(R.drawable.bg_card);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(12);
        card.setLayoutParams(cardParams);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        topRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        CheckBox checkBox = new CheckBox(this);
        checkBox.setButtonTintList(
                ColorStateList.valueOf(color(R.color.task_checkbox))
        );
        checkBox.setChecked(isDone);

        topRow.addView(checkBox, new LinearLayout.LayoutParams(dp(32), dp(42)));

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(
                color(isDone ? R.color.task_done_text : R.color.primary_text)
        );
        titleView.setTextSize(15);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setGravity(Gravity.CENTER_VERTICAL);

        if (isDone) {
            titleView.setPaintFlags(
                    titleView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
            );
        }

        topRow.addView(
                titleView,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        TextView deleteButton = new TextView(this);
        deleteButton.setText("×");
        deleteButton.setTextSize(25);
        deleteButton.setTextColor(color(R.color.task_delete));
        deleteButton.setGravity(Gravity.CENTER);

        topRow.addView(
                deleteButton,
                new LinearLayout.LayoutParams(dp(35), dp(42))
        );

        card.addView(topRow);

        TextView detailsView = new TextView(this);
        detailsView.setText(category + "    |    اولویت: " + priority);
        detailsView.setTextColor(color(R.color.task_meta_text));
        detailsView.setTextSize(12);
        detailsView.setPadding(0, dp(8), 0, 0);
        card.addView(detailsView);

        TextView dateView = new TextView(this);
        dateView.setText(
                convertToPersianDate(date) + "    |    " + toPersianDigits(time)
        );
        dateView.setTextColor(color(R.color.task_date_text));
        dateView.setTextSize(12);
        dateView.setPadding(0, dp(8), 0, 0);
        card.addView(dateView);

        // تغییر وضعیت فعالیت و مدیریت یادآوری آن
        checkBox.setOnCheckedChangeListener((buttonView, checked) -> {

            databaseHelper.updateTaskStatus(id, checked);

            updateTaskReminder(id);

            loadTasks();
        });

        // حذف فعالیت و لغو یادآوری‌های آن
        deleteButton.setOnClickListener(v -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("حذف فعالیت")
                    .setMessage("آیا از حذف این فعالیت مطمئن هستی؟")
                    .setPositiveButton("حذف", (dialog, which) -> {

                        boolean deleted = databaseHelper.deleteTask(id);

                        if (deleted) {

                            ReminderManager reminderManager =
                                    new ReminderManager(MainActivity.this);

                            reminderManager.cancelReminder(id);

                            Toast.makeText(
                                    MainActivity.this,
                                    "فعالیت حذف شد",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadTasks();

                        } else {
                            Toast.makeText(
                                    MainActivity.this,
                                    "حذف فعالیت انجام نشد",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    })
                    .setNegativeButton("انصراف", null)
                    .show();
        });

        card.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TaskDetailsActivity.class);
            intent.putExtra("task_id", id);
            startActivity(intent);
        });

        taskContainer.addView(card);
    }

    // تنظیم مجدد یادآوری پس از تغییر وضعیت فعالیت
    private void updateTaskReminder(int taskId) {

        ReminderManager reminderManager =
                new ReminderManager(this);

        // ابتدا یادآوری‌های قبلی لغو می‌شوند
        reminderManager.cancelReminder(taskId);

        Cursor cursor = databaseHelper.getTaskById(taskId);

        if (cursor == null) {
            return;
        }

        try {

            if (cursor.moveToFirst()) {

                boolean isDone = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_DONE
                        )
                ) == 1;

                boolean reminderEnabled = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_REMINDER_ENABLED
                        )
                ) == 1;

                // فعالیت انجام‌شده یا یادآوری خاموش: زمان‌بندی مجدد لازم نیست
                if (isDone || !reminderEnabled) {
                    return;
                }

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_TITLE
                        )
                );

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_DATE
                        )
                );

                String time = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_TIME
                        )
                );

                try {

                    java.text.SimpleDateFormat format =
                            new java.text.SimpleDateFormat(
                                    "yyyy-MM-dd HH:mm",
                                    Locale.US
                            );

                    format.setLenient(false);

                    Date taskDateTime = format.parse(date + " " + time);

                    if (taskDateTime != null) {

                        reminderManager.scheduleReminder(
                                taskId,
                                title,
                                taskDateTime.getTime()
                        );
                    }

                } catch (Exception e) {

                    Toast.makeText(
                            this,
                            "تنظیم یادآوری فعالیت انجام نشد",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

        } finally {
            cursor.close();
        }
    }

    private String convertToPersianDate(String date) {
        try {
            java.text.SimpleDateFormat gregorianFormat =
                    new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US);

            gregorianFormat.setLenient(false);

            Date gregorianDate = gregorianFormat.parse(date);

            SimpleDateFormat persianFormat =
                    new SimpleDateFormat("d MMMM yyyy", persianLocale);

            return persianFormat.format(gregorianDate);

        } catch (Exception e) {
            return date;
        }
    }

    private String toPersianDigits(String value) {
        if (value == null) {
            return "";
        }

        String[] english = {
                "0", "1", "2", "3", "4",
                "5", "6", "7", "8", "9"
        };

        String[] persian = {
                "۰", "۱", "۲", "۳", "۴",
                "۵", "۶", "۷", "۸", "۹"
        };

        for (int i = 0; i < english.length; i++) {
            value = value.replace(english[i], persian[i]);
        }

        return value;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && taskContainer != null) {
            loadTasks();
        }

        updateUserGreeting();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    private void updateUserGreeting() {

        android.content.SharedPreferences preferences =
                getSharedPreferences(ProfileActivity.PREFS_NAME, MODE_PRIVATE);

        String userName = preferences.getString(
                ProfileActivity.KEY_USER_NAME,
                ""
        );

        String userAvatar = preferences.getString("user_avatar", "👨🏻‍💻");

        TextView tvGreeting = findViewById(R.id.tvGreeting);

        if (tvGreeting == null) {
            return;
        }

        if (userName != null && !userName.trim().isEmpty()) {
            tvGreeting.setText("سلام، " + userName.trim() + " " + userAvatar);
        } else {
            tvGreeting.setText("سلام، خوش اومدی " + userAvatar);
        }
    }
}
