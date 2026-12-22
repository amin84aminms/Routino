
package com.routino.dailyplanner;

import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;

public class ThemeManager {

    public static void applyDarkTheme(Context context) {

        // حذف تنظیمات قدیمی انتخاب تم
        context.getSharedPreferences(
                        "routino_user",
                        Context.MODE_PRIVATE
                ).edit()
                .remove("app_theme")
                .apply();

        // اجرای دائمی حالت تاریک
        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_YES
        );
    }
}
