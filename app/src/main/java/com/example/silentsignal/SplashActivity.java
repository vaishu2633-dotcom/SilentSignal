package com.example.silentsignal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash); // your splash XML

        new Handler().postDelayed(() -> {

            SharedPreferences prefs = getSharedPreferences("SilentSignalPrefs", MODE_PRIVATE);

            boolean registrationCompleted = prefs.getBoolean("registrationCompleted", false);
            boolean formCompleted = prefs.getBoolean("formCompleted", false);

            if (!registrationCompleted) {
                // First time, open RegistrationActivity
                startActivity(new Intent(SplashActivity.this, RegistrationActivity.class));
            } else if (!formCompleted) {
                // Registration done but form not yet filled
                startActivity(new Intent(SplashActivity.this, FormActivity.class));
            } else {
                // Already done both, open MainActivity
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            }

            finish();
        }, SPLASH_DELAY);
    }
}