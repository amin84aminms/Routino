
package com.routino.dailyplanner;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private EditText etSettingsName;
    private TextView tvSelectedAvatar;

    private String selectedAvatar = "👨🏻‍💻";

    private final String[] avatars = {
            "👨🏻‍💻",
            "🧑🏻‍🎨",
            "👨🏻‍🚀",
            "🧑🏻‍🎓",
            "🦊",
            "🐼",
            "🐱",
            "🤖"
    };

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(0xFF0B1424);
        getWindow().setNavigationBarColor(0xFF0B1424);

        setContentView(R.layout.activity_settings);

        etSettingsName = findViewById(R.id.etSettingsName);
        tvSelectedAvatar = findViewById(R.id.tvSelectedAvatar);

        Button btnSaveName = findViewById(R.id.btnSaveName);
        Button btnChooseAvatar = findViewById(R.id.btnChooseAvatar);

        TextView btnBack = findViewById(R.id.btnBack);

        preferences = getSharedPreferences(
                ProfileActivity.PREFS_NAME,
                MODE_PRIVATE
        );

        String currentName = preferences.getString(
                ProfileActivity.KEY_USER_NAME,
                ""
        );

        selectedAvatar = preferences.getString(
                "user_avatar",
                "👨🏻‍💻"
        );

        etSettingsName.setText(currentName);
        tvSelectedAvatar.setText(selectedAvatar);

        btnBack.setOnClickListener(v -> finish());

        btnChooseAvatar.setOnClickListener(v -> showAvatarDialog());

        btnSaveName.setOnClickListener(v -> {

            String newName = etSettingsName.getText()
                    .toString()
                    .trim();

            if (newName.isEmpty()) {
                etSettingsName.setError("نام نمی‌تواند خالی باشد");
                etSettingsName.requestFocus();
                return;
            }

            preferences.edit()
                    .putString(ProfileActivity.KEY_USER_NAME, newName)
                    .putString("user_avatar", selectedAvatar)
                    .apply();

            Toast.makeText(
                    SettingsActivity.this,
                    "تنظیمات حساب کاربری ذخیره شد",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        });
    }

    private void showAvatarDialog() {

        AlertDialog.Builder builder =
                new AlertDialog.Builder(this);

        builder.setTitle("انتخاب آواتار");

        builder.setItems(avatars, (dialog, which) -> {

            selectedAvatar = avatars[which];
            tvSelectedAvatar.setText(selectedAvatar);
        });

        builder.setNegativeButton("انصراف", null);

        builder.show();
    }
}
