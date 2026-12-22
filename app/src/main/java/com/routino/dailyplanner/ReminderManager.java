
package com.routino.dailyplanner;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;

public class ReminderManager {

    public static final String ACTION_REMINDER =
            "com.routino.dailyplanner.ACTION_REMINDER";

    public static final String EXTRA_TASK_ID = "task_id";
    public static final String EXTRA_TITLE = "task_title";
    public static final String EXTRA_TYPE = "reminder_type";

    public static final int TYPE_BEFORE = 1;
    public static final int TYPE_START = 2;

    private final Context context;
    private final AlarmManager alarmManager;

    public ReminderManager(Context context) {
        this.context = context.getApplicationContext();

        alarmManager = (AlarmManager)
                this.context.getSystemService(Context.ALARM_SERVICE);
    }

    public void scheduleReminder(
            int taskId,
            String title,
            long taskTimeMillis
    ) {
        cancelReminder(taskId);

        if (alarmManager == null) return;

        long now = System.currentTimeMillis();

        // یادآوری ۱۰ دقیقه قبل
        scheduleOne(
                taskId,
                title,
                taskTimeMillis - (10 * 60 * 1000L),
                TYPE_BEFORE,
                now
        );

        // یادآوری در لحظه شروع
        scheduleOne(
                taskId,
                title,
                taskTimeMillis,
                TYPE_START,
                now
        );
    }

    private void scheduleOne(
            int taskId,
            String title,
            long triggerAt,
            int type,
            long now
    ) {
        if (triggerAt <= now) return;

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction(ACTION_REMINDER);

        intent.putExtra(EXTRA_TASK_ID, taskId);
        intent.putExtra(EXTRA_TITLE, title);
        intent.putExtra(EXTRA_TYPE, type);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                getRequestCode(taskId, type),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        (Build.VERSION.SDK_INT >= 23
                                ? PendingIntent.FLAG_IMMUTABLE : 0)
        );

        try {

            // اندروید ۱۲ به بالا
            if (Build.VERSION.SDK_INT >= 31) {

                if (alarmManager.canScheduleExactAlarms()) {

                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerAt,
                            pendingIntent
                    );

                } else {

                    // اگر دسترسی آلارم دقیق فعال نباشد
                    alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerAt,
                            pendingIntent
                    );
                }

            } else {

                // اندروید ۸.۱ تا ۱۱
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAt,
                        pendingIntent
                );
            }

        } catch (SecurityException e) {

            // جلوگیری از کرش در صورت نداشتن مجوز
            try {
                alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAt,
                        pendingIntent
                );
            } catch (Exception ignored) {
            }

        } catch (Exception ignored) {
        }
    }

    public void cancelReminder(int taskId) {
        if (alarmManager == null) return;

        cancelOne(taskId, TYPE_BEFORE);
        cancelOne(taskId, TYPE_START);
    }

    private void cancelOne(int taskId, int type) {

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction(ACTION_REMINDER);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                getRequestCode(taskId, type),
                intent,
                PendingIntent.FLAG_NO_CREATE |
                        (Build.VERSION.SDK_INT >= 23
                                ? PendingIntent.FLAG_IMMUTABLE : 0)
        );

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    private int getRequestCode(int taskId, int type) {
        return (taskId * 10) + type;
    }
}
