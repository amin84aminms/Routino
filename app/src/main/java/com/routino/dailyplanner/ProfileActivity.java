package com.routino.dailyplanner;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "routino_user";
    public static final String KEY_USER_NAME = "user_name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(0xFF0B1424);
        getWindow().setNavigationBarColor(0xFF0B1424);

        setContentView(R.layout.activity_profile);

        EditText etUserName = findViewById(R.id.etUserName);
        Button btnSaveProfile = findViewById(R.id.btnSaveProfile);

        btnSaveProfile.setOnClickListener(v -> {

            String userName = etUserName.getText()
                    .toString()
                    .trim();

            if (userName.isEmpty()) {
                etUserName.setError("لطفاً اسمت رو وارد کن");
                etUserName.requestFocus();
                return;
            }

            SharedPreferences preferences =
                    getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

            preferences.edit()
                    .putString(KEY_USER_NAME, userName)
                    .apply();

            Toast.makeText(
                    ProfileActivity.this,
                    "خوش اومدی " + userName + "!",
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(
                    ProfileActivity.this,
                    MainActivity.class
            );

            startActivity(intent);

            finish();
        });
    }
}