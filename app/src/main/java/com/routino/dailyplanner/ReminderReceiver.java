
package com.routino.dailyplanner;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "routino_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent == null) return;

        int taskId = intent.getIntExtra(
                ReminderManager.EXTRA_TASK_ID, -1
        );

        String title = intent.getStringExtra(
                ReminderManager.EXTRA_TITLE
        );

        int type = intent.getIntExtra(
                ReminderManager.EXTRA_TYPE, 0
        );

        if (taskId == -1 || title == null) return;

        // اگر فعالیت حذف شده، انجام شده یا یادآوری آن خاموش شده باشد،
        // اعلان نمایش داده نمی‌شود.
        DatabaseHelper databaseHelper = new DatabaseHelper(context);

        try {
            android.database.Cursor cursor =
                    databaseHelper.getTaskById(taskId);

            try {
                if (!cursor.moveToFirst()) return;

                int doneIndex = cursor.getColumnIndexOrThrow(
                        DatabaseHelper.COL_DONE
                );

                int reminderIndex = cursor.getColumnIndexOrThrow(
                        DatabaseHelper.COL_REMINDER_ENABLED
                );

                if (cursor.getInt(doneIndex) == 1 ||
                        cursor.getInt(reminderIndex) != 1) {
                    return;
                }

            } finally {
                cursor.close();
            }

        } finally {
            databaseHelper.close();
        }

        createNotificationChannel(context);

        if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        String message;

        if (type == ReminderManager.TYPE_BEFORE) {
            message = "۱۰ دقیقه تا شروع این فعالیت باقی مانده است.";
        } else {
            message = "زمان شروع این فعالیت فرا رسیده است.";
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(message)
                        )
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(
                (taskId * 10) + type,
                builder.build()
        );
    }

    private void createNotificationChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "یادآوری فعالیت‌ها",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription(
                    "اعلان‌های مربوط به زمان شروع فعالیت‌های Routino"
            );

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
