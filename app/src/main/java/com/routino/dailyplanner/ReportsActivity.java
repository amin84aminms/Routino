
package com.routino.dailyplanner;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ReportsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private TextView tvTotalTasks;
    private TextView tvCompletedTasks;
    private TextView tvRemainingTasks;
    private TextView tvCompletionPercent;
    private TextView tvProgressDescription;
    private TextView tvChartSubtitle;

    private ProgressBar progressCompletion;

    private LinearLayout chartContainer;
    private LinearLayout priorityContainer;
    private LinearLayout categoryContainer;

    private TextView btnPeriodWeek;
    private TextView btnPeriodMonth;
    private TextView btnPeriodAll;

    private static final int PERIOD_WEEK = 0;
    private static final int PERIOD_MONTH = 1;
    private static final int PERIOD_ALL = 2;

    private int selectedPeriod = PERIOD_WEEK;

    private final ArrayList<TaskData> allTasks = new ArrayList<>();

    private final int COLOR_MINT = Color.parseColor("#80DCC1");
    private final int COLOR_YELLOW = Color.parseColor("#F2C879");
    private final int COLOR_RED = Color.parseColor("#F17B78");
    private final int COLOR_TEXT = Color.parseColor("#FFFFFF");
    private final int COLOR_MUTED = Color.parseColor("#91A2B8");
    private final int COLOR_TRACK = Color.parseColor("#2A3A50");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        databaseHelper = new DatabaseHelper(this);

        bindViews();
        setupBottomNavigation();
        setupPeriodButtons();

        loadTasksFromDatabase();
        updateReports();
    }

    private void bindViews() {

        tvTotalTasks = findViewById(R.id.tvTotalTasks);
        tvCompletedTasks = findViewById(R.id.tvCompletedTasks);
        tvRemainingTasks = findViewById(R.id.tvRemainingTasks);
        tvCompletionPercent = findViewById(R.id.tvCompletionPercent);
        tvProgressDescription = findViewById(R.id.tvProgressDescription);
        tvChartSubtitle = findViewById(R.id.tvChartSubtitle);

        progressCompletion = findViewById(R.id.progressCompletion);

        chartContainer = findViewById(R.id.chartContainer);
        priorityContainer = findViewById(R.id.priorityContainer);
        categoryContainer = findViewById(R.id.categoryContainer);

        btnPeriodWeek = findViewById(R.id.btnPeriodWeek);
        btnPeriodMonth = findViewById(R.id.btnPeriodMonth);
        btnPeriodAll = findViewById(R.id.btnPeriodAll);
    }

    private void setupBottomNavigation() {

        findViewById(R.id.btnHome).setOnClickListener(v -> finish());

        findViewById(R.id.btnCalendar).setOnClickListener(v -> {
            Intent intent = new Intent(
                    ReportsActivity.this,
                    CalendarActivity.class
            );
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            Intent intent = new Intent(
                    ReportsActivity.this,
                    AddTaskActivity.class
            );
            startActivity(intent);
        });
        findViewById(R.id.btnSettings).setOnClickListener(v -> {
            Intent intent = new Intent(
                    ReportsActivity.this,
                    SettingsActivity.class
            );
            startActivity(intent);
        });

    }

    private void setupPeriodButtons() {

        btnPeriodWeek.setOnClickListener(v -> {
            selectedPeriod = PERIOD_WEEK;
            updatePeriodButtons();
            updateReports();
        });

        btnPeriodMonth.setOnClickListener(v -> {
            selectedPeriod = PERIOD_MONTH;
            updatePeriodButtons();
            updateReports();
        });

        btnPeriodAll.setOnClickListener(v -> {
            selectedPeriod = PERIOD_ALL;
            updatePeriodButtons();
            updateReports();
        });

        updatePeriodButtons();
    }

    private void updatePeriodButtons() {

        stylePeriodButton(btnPeriodWeek, selectedPeriod == PERIOD_WEEK);
        stylePeriodButton(btnPeriodMonth, selectedPeriod == PERIOD_MONTH);
        stylePeriodButton(btnPeriodAll, selectedPeriod == PERIOD_ALL);
    }

    private void stylePeriodButton(TextView button, boolean active) {

        if (active) {
            button.setBackgroundColor(COLOR_MINT);
            button.setTextColor(Color.parseColor("#0B1424"));
            button.setTypeface(null, Typeface.BOLD);
        } else {
            button.setBackgroundColor(Color.TRANSPARENT);
            button.setTextColor(COLOR_MUTED);
            button.setTypeface(null, Typeface.NORMAL);
        }
    }

    private void loadTasksFromDatabase() {

        allTasks.clear();

        Cursor cursor = databaseHelper.getAllTasks();

        if (cursor == null) {
            return;
        }

        try {

            int idIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID);
            int titleIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TITLE);
            int dateIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE);
            int priorityIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRIORITY);
            int categoryIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY);
            int doneIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DONE);

            while (cursor.moveToNext()) {

                TaskData task = new TaskData();

                task.id = cursor.getInt(idIndex);
                task.title = cursor.getString(titleIndex);
                task.date = cursor.getString(dateIndex);
                task.priority = cursor.getString(priorityIndex);
                task.category = cursor.getString(categoryIndex);
                task.done = cursor.getInt(doneIndex) == 1;

                allTasks.add(task);
            }

        } finally {
            cursor.close();
        }
    }

    private void updateReports() {

        ArrayList<TaskData> filteredTasks = getFilteredTasks();

        int total = filteredTasks.size();
        int completed = 0;

        for (TaskData task : filteredTasks) {
            if (task.done) {
                completed++;
            }
        }

        int remaining = total - completed;

        int percentage = total == 0
                ? 0
                : Math.round(completed * 100f / total);

        tvTotalTasks.setText(toPersianDigits(String.valueOf(total)));
        tvCompletedTasks.setText(toPersianDigits(String.valueOf(completed)));
        tvRemainingTasks.setText(toPersianDigits(String.valueOf(remaining)));

        tvCompletionPercent.setText(
                toPersianDigits(percentage + "٪")
        );

        progressCompletion.setProgress(percentage);

        if (total == 0) {
            tvProgressDescription.setText(
                    selectedPeriod == PERIOD_ALL
                            ? "هنوز فعالیتی ثبت نشده است."
                            : "در این بازه فعالیتی ثبت نشده است."
            );
        } else {
            tvProgressDescription.setText(
                    toPersianDigits(
                            completed + " فعالیت از " + total
                                    + " فعالیت انجام شده است."
                    )
            );
        }

        updateChart(filteredTasks);
        updatePriorityStatistics(filteredTasks);
        updateCategoryStatistics(filteredTasks);
    }

    private ArrayList<TaskData> getFilteredTasks() {

        ArrayList<TaskData> result = new ArrayList<>();

        if (selectedPeriod == PERIOD_ALL) {
            result.addAll(allTasks);
            return result;
        }

        Calendar start = Calendar.getInstance();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);

        if (selectedPeriod == PERIOD_WEEK) {
            start.add(Calendar.DAY_OF_YEAR, -6);
        } else {
            start.add(Calendar.DAY_OF_YEAR, -29);
        }

        String startDate = formatDate(start.getTime());
        String endDate = formatDate(new Date());

        for (TaskData task : allTasks) {

            if (task.date == null || task.date.trim().isEmpty()) {
                continue;
            }

            if (task.date.compareTo(startDate) >= 0
                    && task.date.compareTo(endDate) <= 0) {
                result.add(task);
            }
        }

        return result;
    }

    private void updateChart(ArrayList<TaskData> tasks) {

        chartContainer.removeAllViews();

        tvChartSubtitle.setText(
                selectedPeriod == PERIOD_WEEK
                        ? "فعالیت‌های انجام‌شده در ۷ روز اخیر"
                        : selectedPeriod == PERIOD_MONTH
                        ? "فعالیت‌های انجام‌شده در ۳۰ روز اخیر"
                        : "روند فعالیت‌های انجام‌شده در کل زمان"
        );

        int[] completedCounts = new int[7];
        String[] labels = new String[7];

        Calendar today = Calendar.getInstance();

        if (selectedPeriod == PERIOD_WEEK) {

            for (int i = 0; i < 7; i++) {
                Calendar day = (Calendar) today.clone();
                day.add(Calendar.DAY_OF_YEAR, i - 6);
                labels[i] = getPersianWeekday(day.get(Calendar.DAY_OF_WEEK));
            }

            for (TaskData task : tasks) {

                int difference = getDayDifference(task.date, today);

                if (difference >= 0 && difference <= 6 && task.done) {
                    completedCounts[6 - difference]++;
                }
            }

        } else if (selectedPeriod == PERIOD_MONTH) {

            for (int i = 0; i < 7; i++) {
                labels[i] = "بازه " + toPersianDigits(String.valueOf(i + 1));
            }

            for (TaskData task : tasks) {

                int difference = getDayDifference(task.date, today);

                if (difference >= 0 && difference <= 29 && task.done) {
                    int bucket = 6 - (difference * 7 / 30);
                    if (bucket >= 0 && bucket < 7) {
                        completedCounts[bucket]++;
                    }
                }
            }

        } else {

            for (int i = 0; i < 7; i++) {
                labels[i] = toPersianDigits(String.valueOf(i + 1));
            }

            Date earliestDate = null;
            Date latestDate = null;

            for (TaskData task : tasks) {

                Date date = parseDate(task.date);

                if (date == null) {
                    continue;
                }

                if (earliestDate == null || date.before(earliestDate)) {
                    earliestDate = date;
                }

                if (latestDate == null || date.after(latestDate)) {
                    latestDate = date;
                }
            }

            if (earliestDate != null && latestDate != null) {

                long totalDays = Math.max(
                        1,
                        (latestDate.getTime() - earliestDate.getTime())
                                / (24 * 60 * 60 * 1000) + 1
                );

                for (TaskData task : tasks) {

                    if (!task.done) {
                        continue;
                    }

                    Date date = parseDate(task.date);

                    if (date == null) {
                        continue;
                    }

                    long elapsed = (date.getTime() - earliestDate.getTime())
                            / (24 * 60 * 60 * 1000);

                    int bucket = (int) (elapsed * 7 / totalDays);

                    if (bucket < 0) bucket = 0;
                    if (bucket > 6) bucket = 6;

                    completedCounts[bucket]++;
                }
            }
        }

        int maxCount = 1;

        for (int count : completedCounts) {
            if (count > maxCount) {
                maxCount = count;
            }
        }

        for (int i = 0; i < 7; i++) {

            LinearLayout column = new LinearLayout(this);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            LinearLayout.LayoutParams columnParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            1
                    );

            columnParams.setMargins(dp(2), 0, dp(2), 0);

            TextView countText = new TextView(this);
            countText.setText(toPersianDigits(
                    String.valueOf(completedCounts[i])
            ));
            countText.setTextColor(COLOR_MUTED);
            countText.setTextSize(10);
            countText.setGravity(Gravity.CENTER);

            column.addView(countText);

            View bar = new View(this);

            int barHeight = completedCounts[i] == 0
                    ? dp(4)
                    : Math.max(
                    dp(8),
                    (int) (dp(82) * completedCounts[i] / (float) maxCount)
            );

            LinearLayout.LayoutParams barParams =
                    new LinearLayout.LayoutParams(dp(19), barHeight);

            barParams.gravity = Gravity.CENTER_HORIZONTAL;
            barParams.topMargin = dp(5);
            barParams.bottomMargin = dp(7);

            GradientDrawable barBackground = new GradientDrawable();
            barBackground.setColor(COLOR_MINT);
            barBackground.setCornerRadius(dp(7));

            bar.setBackground(barBackground);

            column.addView(bar, barParams);

            TextView label = new TextView(this);
            label.setText(labels[i]);
            label.setTextColor(COLOR_MUTED);
            label.setTextSize(9);
            label.setGravity(Gravity.CENTER);

            column.addView(label);

            chartContainer.addView(column, columnParams);
        }
    }

    private void updatePriorityStatistics(ArrayList<TaskData> tasks) {

        priorityContainer.removeAllViews();

        HashMap<String, Integer> counts = new HashMap<>();

        counts.put("زیاد", 0);
        counts.put("متوسط", 0);
        counts.put("کم", 0);
        counts.put("نامشخص", 0);

        for (TaskData task : tasks) {

            String priority = normalizePriority(task.priority);

            counts.put(priority, counts.get(priority) + 1);
        }

        addStatisticRow(
                priorityContainer,
                "زیاد",
                counts.get("زیاد"),
                tasks.size(),
                COLOR_RED
        );

        addStatisticRow(
                priorityContainer,
                "متوسط",
                counts.get("متوسط"),
                tasks.size(),
                COLOR_YELLOW
        );

        addStatisticRow(
                priorityContainer,
                "کم",
                counts.get("کم"),
                tasks.size(),
                COLOR_MINT
        );

        if (counts.get("نامشخص") > 0) {
            addStatisticRow(
                    priorityContainer,
                    "نامشخص",
                    counts.get("نامشخص"),
                    tasks.size(),
                    COLOR_MUTED
            );
        }
    }

    private void updateCategoryStatistics(ArrayList<TaskData> tasks) {

        categoryContainer.removeAllViews();

        HashMap<String, Integer> counts = new HashMap<>();

        for (TaskData task : tasks) {

            String category = task.category;

            if (category == null || category.trim().isEmpty()) {
                category = "بدون دسته‌بندی";
            }

            counts.put(category, counts.containsKey(category)
                    ? counts.get(category) + 1
                    : 1);
        }

        ArrayList<Map.Entry<String, Integer>> entries =
                new ArrayList<>(counts.entrySet());

        Collections.sort(entries, (a, b) ->
                b.getValue().compareTo(a.getValue())
        );

        if (entries.isEmpty()) {

            TextView empty = createText(
                    "هنوز دسته‌بندی‌ای برای نمایش وجود ندارد.",
                    12,
                    COLOR_MUTED
            );

            categoryContainer.addView(empty);
            return;
        }

        for (Map.Entry<String, Integer> entry : entries) {

            addStatisticRow(
                    categoryContainer,
                    entry.getKey(),
                    entry.getValue(),
                    tasks.size(),
                    COLOR_MINT
            );
        }
    }

    private void addStatisticRow(
            LinearLayout parent,
            String title,
            int count,
            int total,
            int color
    ) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView name = createText(title, 12, COLOR_MUTED);

        LinearLayout.LayoutParams nameParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        header.addView(name, nameParams);

        TextView value = createText(
                toPersianDigits(String.valueOf(count)),
                12,
                COLOR_TEXT
        );

        header.addView(value);

        row.addView(header);

        ProgressBar progress = new ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
        );

        progress.setMax(100);
        progress.setProgress(
                total == 0 ? 0 : Math.round(count * 100f / total)
        );
        progress.setProgressTintList(
                android.content.res.ColorStateList.valueOf(color)
        );
        progress.setProgressBackgroundTintList(
                android.content.res.ColorStateList.valueOf(COLOR_TRACK)
        );

        LinearLayout.LayoutParams progressParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(7)
                );

        progressParams.topMargin = dp(8);

        row.addView(progress, progressParams);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        rowParams.bottomMargin = dp(17);

        parent.addView(row, rowParams);
    }

    private TextView createText(String value, int size, int color) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);

        return text;
    }

    private String normalizePriority(String priority) {

        if (priority == null) {
            return "نامشخص";
        }

        String value = priority.trim().toLowerCase(Locale.ROOT);

        if (value.contains("زیاد")
                || value.contains("بالا")
                || value.contains("high")) {
            return "زیاد";
        }

        if (value.contains("متوسط")
                || value.contains("medium")) {
            return "متوسط";
        }

        if (value.contains("کم")
                || value.contains("پایین")
                || value.contains("low")) {
            return "کم";
        }

        return "نامشخص";
    }

    private String getPersianWeekday(int day) {

        switch (day) {
            case Calendar.SATURDAY:
                return "ش";
            case Calendar.SUNDAY:
                return "ی";
            case Calendar.MONDAY:
                return "د";
            case Calendar.TUESDAY:
                return "س";
            case Calendar.WEDNESDAY:
                return "چ";
            case Calendar.THURSDAY:
                return "پ";
            case Calendar.FRIDAY:
                return "ج";
            default:
                return "";
        }
    }

    private int getDayDifference(String dateString, Calendar today) {

        Date date = parseDate(dateString);

        if (date == null) {
            return -1;
        }

        Calendar taskCalendar = Calendar.getInstance();
        taskCalendar.setTime(date);
        taskCalendar.set(Calendar.HOUR_OF_DAY, 0);
        taskCalendar.set(Calendar.MINUTE, 0);
        taskCalendar.set(Calendar.SECOND, 0);
        taskCalendar.set(Calendar.MILLISECOND, 0);

        Calendar current = (Calendar) today.clone();
        current.set(Calendar.HOUR_OF_DAY, 0);
        current.set(Calendar.MINUTE, 0);
        current.set(Calendar.SECOND, 0);
        current.set(Calendar.MILLISECOND, 0);

        return (int) ((current.getTimeInMillis()
                - taskCalendar.getTimeInMillis())
                / (24 * 60 * 60 * 1000));
    }

    private String formatDate(Date date) {

        SimpleDateFormat format =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        return format.format(date);
    }

    private Date parseDate(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            SimpleDateFormat format =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.US);

            format.setLenient(false);

            return format.parse(value);

        } catch (Exception e) {
            return null;
        }
    }

    private String toPersianDigits(String value) {

        String[] digits = {
                "۰", "۱", "۲", "۳", "۴",
                "۵", "۶", "۷", "۸", "۹"
        };

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {

            char c = value.charAt(i);

            if (c >= '0' && c <= '9') {
                result.append(digits[c - '0']);
            } else {
                result.append(c);
            }
        }

        return result.toString();
    }

    private int dp(float value) {

        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            loadTasksFromDatabase();
            updateReports();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    private static class TaskData {

        int id;
        String title;
        String date;
        String priority;
        String category;
        boolean done;
    }
}
