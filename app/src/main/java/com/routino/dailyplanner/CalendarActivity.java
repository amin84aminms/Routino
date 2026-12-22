
package com.routino.dailyplanner;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.icu.text.SimpleDateFormat;
import android.icu.util.Calendar;
import android.icu.util.ULocale;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CalendarActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private TextView tvCalendarMonth;
    private TextView tvSelectedDate;
    private GridLayout calendarGrid;
    private LinearLayout calendarTaskContainer;

    private Calendar displayedMonth;
    private String selectedDate;

    private Set<String> taskDates = new HashSet<>();
    private Map<String, Integer> taskCounts = new HashMap<>();

    private final ULocale persianLocale =
            new ULocale("fa_IR@calendar=persian;numbers=arabext");

    private final String[] persianMonths = {
            "فروردین", "اردیبهشت", "خرداد",
            "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر",
            "دی", "بهمن", "اسفند"
    };

    private static class TaskItem {
        int id;
        String title;
        String time;
        String category;
        String priority;
        int done;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        databaseHelper = new DatabaseHelper(this);

        tvCalendarMonth = findViewById(R.id.tvCalendarMonth);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        calendarGrid = findViewById(R.id.calendarGrid);
        calendarTaskContainer = findViewById(R.id.calendarTaskContainer);

        Calendar today = Calendar.getInstance(persianLocale);
        displayedMonth = (Calendar) today.clone();
        selectedDate = formatIso(today.getTime());

        findViewById(R.id.btnPreviousMonth).setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, -1);
            renderCalendar();
        });

        findViewById(R.id.btnNextMonth).setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, 1);
            renderCalendar();
        });

        findViewById(R.id.btnToday).setOnClickListener(v -> {
            Calendar todayCalendar =
                    Calendar.getInstance(persianLocale);

            displayedMonth = (Calendar) todayCalendar.clone();
            selectedDate = formatIso(todayCalendar.getTime());

            renderCalendar();
        });

        findViewById(R.id.btnHome).setOnClickListener(v -> finish());

        findViewById(R.id.btnReports).setOnClickListener(v -> {
            Intent intent = new Intent(CalendarActivity.this, ReportsActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            Intent intent = new Intent(
                    CalendarActivity.this,
                    AddTaskActivity.class
            );
            startActivity(intent);
        });
        findViewById(R.id.btnSettings).setOnClickListener(v -> {
            Intent intent = new Intent(
                    CalendarActivity.this,
                    SettingsActivity.class
            );
            startActivity(intent);
        });


        renderCalendar();
    }

    // ---------------- CALENDAR ----------------

    private void renderCalendar() {

        calendarGrid.removeAllViews();

        Calendar firstDay = (Calendar) displayedMonth.clone();
        firstDay.set(Calendar.DAY_OF_MONTH, 1);

        int monthLength =
                displayedMonth.getActualMaximum(Calendar.DAY_OF_MONTH);

        int firstWeekDay = firstDay.get(Calendar.DAY_OF_WEEK);

        // شروع هفته از شنبه
        int offset = firstWeekDay % 7;

        int year = displayedMonth.get(Calendar.YEAR);
        int month = displayedMonth.get(Calendar.MONTH);

        tvCalendarMonth.setText(
                persianMonths[month] + " " + toPersianDigits(year)
        );

        Calendar startCalendar = (Calendar) firstDay.clone();
        startCalendar.add(Calendar.DAY_OF_MONTH, -offset);

        Calendar endCalendar = (Calendar) startCalendar.clone();
        endCalendar.add(Calendar.DAY_OF_MONTH, 41);

        String startIso = formatIso(startCalendar.getTime());
        String endIso = formatIso(endCalendar.getTime());

        taskDates = databaseHelper.getTaskDatesInRange(
                startIso,
                endIso
        );

        // دریافت تعداد فعالیت‌های هر روز
        taskCounts.clear();

        Calendar countCalendar = (Calendar) startCalendar.clone();

        for (int i = 0; i < 42; i++) {

            String dateIso = formatIso(countCalendar.getTime());

            Cursor cursor = databaseHelper.getTasksByDate(dateIso);

            int count = 0;

            if (cursor != null) {
                try {
                    count = cursor.getCount();
                } finally {
                    cursor.close();
                }
            }

            if (count > 0) {
                taskCounts.put(dateIso, count);
            }

            countCalendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        Calendar today = Calendar.getInstance(persianLocale);
        String todayIso = formatIso(today.getTime());

        for (int i = 0; i < 42; i++) {

            Calendar cellDate = (Calendar) startCalendar.clone();
            cellDate.add(Calendar.DAY_OF_MONTH, i);

            int day = cellDate.get(Calendar.DAY_OF_MONTH);

            String cellIso = formatIso(cellDate.getTime());

            boolean isCurrentMonth =
                    cellDate.get(Calendar.MONTH) == month &&
                            cellDate.get(Calendar.YEAR) == year;

            boolean isSelected = cellIso.equals(selectedDate);
            boolean isToday = cellIso.equals(todayIso);

            int count = taskCounts.containsKey(cellIso)
                    ? taskCounts.get(cellIso)
                    : 0;

            addCalendarCell(
                    day,
                    cellIso,
                    isCurrentMonth,
                    isSelected,
                    isToday,
                    count
            );
        }

        loadTasksForSelectedDate();
    }

    private void addCalendarCell(
            int day,
            String dateIso,
            boolean isCurrentMonth,
            boolean isSelected,
            boolean isToday,
            int taskCount
    ) {

        LinearLayout cell = new LinearLayout(this);

        GridLayout.LayoutParams params =
                new GridLayout.LayoutParams();

        params.width = 0;
        params.height = dp(48);
        params.columnSpec = GridLayout.spec(
                GridLayout.UNDEFINED,
                1f
        );

        params.setMargins(dp(2), dp(2), dp(2), dp(2));

        cell.setLayoutParams(params);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER);

        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.RECTANGLE);
        background.setCornerRadius(dp(12));

        if (isSelected) {
            background.setColor(Color.parseColor("#35CDBD"));
        } else if (isToday) {
            background.setColor(Color.parseColor("#263A50"));
            background.setStroke(
                    dp(1),
                    Color.parseColor("#80DCC1")
            );
        } else {
            background.setColor(Color.TRANSPARENT);
        }

        cell.setBackground(background);

        TextView dayText = new TextView(this);
        dayText.setText(toPersianDigits(day));
        dayText.setTextSize(14);
        dayText.setGravity(Gravity.CENTER);

        if (!isCurrentMonth) {
            dayText.setTextColor(Color.parseColor("#526176"));
        } else if (isSelected) {
            dayText.setTextColor(Color.parseColor("#0B1424"));
            dayText.setTypeface(null, Typeface.BOLD);
        } else {
            dayText.setTextColor(Color.WHITE);
        }

        cell.addView(dayText);

        if (taskCount > 0) {

            TextView countText = new TextView(this);

            countText.setText(
                    toPersianDigits(taskCount)
            );

            countText.setTextSize(8);
            countText.setGravity(Gravity.CENTER);
            countText.setTypeface(null, Typeface.BOLD);

            countText.setTextColor(
                    isSelected
                            ? Color.parseColor("#0B1424")
                            : Color.parseColor("#80DCC1")
            );

            cell.addView(countText);

        } else {
            View spacer = new View(this);

            LinearLayout.LayoutParams spacerParams =
                    new LinearLayout.LayoutParams(dp(5), dp(5));

            cell.addView(spacer, spacerParams);
        }

        cell.setOnClickListener(v -> {

            selectedDate = dateIso;

            Calendar clickedDate =
                    Calendar.getInstance(persianLocale);

            clickedDate.setTime(parseIso(dateIso));
            displayedMonth = clickedDate;

            renderCalendar();
        });

        calendarGrid.addView(cell);
    }

    // ---------------- DAILY TASKS ----------------

    private void loadTasksForSelectedDate() {

        calendarTaskContainer.removeAllViews();

        Date selected = parseIso(selectedDate);

        SimpleDateFormat persianFormat =
                new SimpleDateFormat(
                        "EEEE d MMMM yyyy",
                        persianLocale
                );

        tvSelectedDate.setText(
                "فعالیت‌های " + persianFormat.format(selected)
        );

        Cursor cursor = databaseHelper.getTasksByDate(selectedDate);

        ArrayList<TaskItem> tasks = new ArrayList<>();

        if (cursor != null) {

            try {

                while (cursor.moveToNext()) {

                    TaskItem task = new TaskItem();

                    task.id = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_ID
                            )
                    );

                    task.title = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_TITLE
                            )
                    );

                    task.time = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_TIME
                            )
                    );

                    task.category = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_CATEGORY
                            )
                    );

                    task.priority = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_PRIORITY
                            )
                    );

                    task.done = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_DONE
                            )
                    );

                    tasks.add(task);
                }

            } finally {
                cursor.close();
            }
        }

        // مرتب‌سازی براساس اولویت و سپس ساعت
        Collections.sort(tasks, (first, second) -> {

            int priorityResult = Integer.compare(
                    getPriorityRank(first.priority),
                    getPriorityRank(second.priority)
            );

            if (priorityResult != 0) {
                return priorityResult;
            }

            String firstTime =
                    first.time == null ? "99:99" : first.time;

            String secondTime =
                    second.time == null ? "99:99" : second.time;

            return firstTime.compareTo(secondTime);
        });

        int total = tasks.size();
        int completed = 0;

        for (TaskItem task : tasks) {
            if (task.done == 1) {
                completed++;
            }
        }

        int remaining = total - completed;

        addDailySummary(total, completed, remaining);

        if (tasks.isEmpty()) {

            TextView emptyText = new TextView(this);
            emptyText.setText(
                    "برای این روز فعالیتی ثبت نشده است."
            );
            emptyText.setTextColor(Color.parseColor("#91A2B8"));
            emptyText.setTextSize(13);
            emptyText.setGravity(Gravity.CENTER);
            emptyText.setPadding(0, dp(24), 0, dp(24));

            calendarTaskContainer.addView(emptyText);
            return;
        }

        for (TaskItem task : tasks) {
            addTaskCard(task);
        }
    }

    private int getPriorityRank(String priority) {

        if (priority == null) {
            return 3;
        }

        String value = priority.trim().toLowerCase(Locale.ROOT);

        if (value.contains("بالا") ||
                value.contains("زیاد") ||
                value.contains("high")) {
            return 1;
        }

        if (value.contains("متوسط") ||
                value.contains("medium")) {
            return 2;
        }

        if (value.contains("پایین") ||
                value.contains("کم") ||
                value.contains("low")) {
            return 3;
        }

        return 3;
    }

    // ---------------- DAILY SUMMARY ----------------

    private void addDailySummary(
            int total,
            int completed,
            int remaining
    ) {

        LinearLayout summary = new LinearLayout(this);
        summary.setOrientation(LinearLayout.HORIZONTAL);
        summary.setGravity(Gravity.CENTER);
        summary.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout.LayoutParams summaryParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(90)
                );

        summaryParams.bottomMargin = dp(14);
        summary.setLayoutParams(summaryParams);

        addSummaryItem(summary, "کل فعالیت‌ها", total, "#80DCC1");
        addSummaryItem(summary, "انجام‌شده", completed, "#35CDBD");
        addSummaryItem(summary, "باقی‌مانده", remaining, "#F2B66D");

        calendarTaskContainer.addView(summary);
    }

    private void addSummaryItem(
            LinearLayout parent,
            String label,
            int count,
            String color
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.parseColor("#16243A"));
        background.setCornerRadius(dp(12));

        card.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        1f
                );

        params.setMargins(dp(3), 0, dp(3), 0);
        card.setLayoutParams(params);

        TextView number = new TextView(this);
        number.setText(toPersianDigits(count));
        number.setTextColor(Color.parseColor(color));
        number.setTextSize(21);
        number.setTypeface(null, Typeface.BOLD);
        number.setGravity(Gravity.CENTER);

        TextView title = new TextView(this);
        title.setText(label);
        title.setTextColor(Color.parseColor("#91A2B8"));
        title.setTextSize(10);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(5), 0, 0);

        card.addView(number);
        card.addView(title);

        parent.addView(card);
    }

    // ---------------- TASK CARD ----------------

    private void addTaskCard(TaskItem task) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.parseColor("#16243A"));
        background.setCornerRadius(dp(14));

        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(10);
        card.setLayoutParams(cardParams);

        TextView titleText = new TextView(this);
        titleText.setText(task.title);
        titleText.setTextSize(15);
        titleText.setTypeface(null, Typeface.BOLD);

        titleText.setTextColor(
                task.done == 1
                        ? Color.parseColor("#91A2B8")
                        : Color.WHITE
        );

        card.addView(titleText);

        StringBuilder details = new StringBuilder();

        if (task.time != null && !task.time.isEmpty()) {
            details.append(toPersianDigits(task.time));
        }

        if (task.category != null && !task.category.isEmpty()) {
            if (details.length() > 0) {
                details.append("  •  ");
            }
            details.append(task.category);
        }

        if (task.priority != null && !task.priority.isEmpty()) {
            if (details.length() > 0) {
                details.append("  •  ");
            }
            details.append(task.priority);
        }

        if (details.length() > 0) {
            details.append("  •  ");
        }

        details.append(
                task.done == 1 ? "انجام شده" : "در انتظار انجام"
        );

        TextView detailsText = new TextView(this);
        detailsText.setText(details.toString());
        detailsText.setTextSize(12);
        detailsText.setTextColor(Color.parseColor("#91A2B8"));
        detailsText.setPadding(0, dp(7), 0, 0);

        card.addView(detailsText);

        card.setOnClickListener(v -> {

            Intent intent = new Intent(
                    CalendarActivity.this,
                    TaskDetailsActivity.class
            );

            intent.putExtra("task_id", task.id);
            startActivity(intent);
        });

        calendarTaskContainer.addView(card);
    }

    // ---------------- DATE HELPERS ----------------

    private String formatIso(Date date) {

        java.text.SimpleDateFormat format =
                new java.text.SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.US
                );

        return format.format(date);
    }

    private Date parseIso(String value) {

        try {

            java.text.SimpleDateFormat format =
                    new java.text.SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.US
                    );

            format.setLenient(false);

            return format.parse(value);

        } catch (Exception e) {
            return new Date();
        }
    }

    private String toPersianDigits(String value) {

        return value
                .replace('0', '۰')
                .replace('1', '۱')
                .replace('2', '۲')
                .replace('3', '۳')
                .replace('4', '۴')
                .replace('5', '۵')
                .replace('6', '۶')
                .replace('7', '۷')
                .replace('8', '۸')
                .replace('9', '۹');
    }

    private String toPersianDigits(int number) {
        return toPersianDigits(String.valueOf(number));
    }

    private int dp(float value) {

        return (int) (
                value *
                        getResources().getDisplayMetrics().density + 0.5f
        );
    }

    // ---------------- LIFECYCLE ----------------

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && calendarGrid != null) {
            renderCalendar();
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
