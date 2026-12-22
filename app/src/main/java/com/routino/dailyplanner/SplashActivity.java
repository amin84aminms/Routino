
package com.routino.dailyplanner;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // اعمال تم قبل از ساخته شدن Activity
        ThemeManager.applyDarkTheme(this);

        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(0xFF0B1424);
        window.setNavigationBarColor(0xFF0B1424);

        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.logoMark);
        TextView name = findViewById(R.id.appName);
        TextView slogan = findViewById(R.id.appSlogan);
        TextView persianSlogan = findViewById(R.id.persianSlogan);

        logo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(800)
                .start();

        name.animate()
                .alpha(1f)
                .setStartDelay(350)
                .setDuration(700)
                .start();

        slogan.animate()
                .alpha(1f)
                .setStartDelay(650)
                .setDuration(700)
                .start();

        persianSlogan.animate()
                .alpha(1f)
                .setStartDelay(850)
                .setDuration(700)
                .start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            SharedPreferences preferences =
                    getSharedPreferences(
                            ProfileActivity.PREFS_NAME,
                            MODE_PRIVATE
                    );

            String userName = preferences.getString(
                    ProfileActivity.KEY_USER_NAME,
                    ""
            );

            Intent intent;

            if (userName == null || userName.trim().isEmpty()) {

                intent = new Intent(
                        SplashActivity.this,
                        ProfileActivity.class
                );

            } else {

                intent = new Intent(
                        SplashActivity.this,
                        MainActivity.class
                );
            }

            startActivity(intent);

            overridePendingTransition(
                    android.R.anim.fade_in,
                    android.R.anim.fade_out
            );

            finish();

        }, 2600);
    }
}
