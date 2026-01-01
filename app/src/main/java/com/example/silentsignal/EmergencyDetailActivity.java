package com.example.silentsignal;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class EmergencyDetailActivity extends AppCompatActivity {

    private Button btnHighAlert, btnProceed;
    private EditText etDescription;
    private TextView tvCountdown;
    private CountDownTimer countDownTimer;

    private String emergencyType; // store selected type

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_detail);

        btnHighAlert = findViewById(R.id.btnHighAlert);
        btnProceed = findViewById(R.id.btnProceed);
        etDescription = findViewById(R.id.etDescription);
        tvCountdown = findViewById(R.id.tvCountdown);

        // Get emergency type from intent
        emergencyType = getIntent().getStringExtra("EMERGENCY_TYPE");
        if (emergencyType == null) emergencyType = "Unknown";

        // Start 10-second countdown automatically
        startCountdown(10);

        btnHighAlert.setOnClickListener(v -> {
            cancelCountdown();
            goToNextScreen(true, "", emergencyType);
        });

        btnProceed.setOnClickListener(v -> {
            cancelCountdown();
            goToNextScreen(false, etDescription.getText().toString().trim(), emergencyType);
        });
    }

    private void startCountdown(int seconds) {
        tvCountdown.setVisibility(TextView.VISIBLE);
        countDownTimer = new CountDownTimer(seconds * 1000L, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvCountdown.setText("Auto proceeding in " + millisUntilFinished / 1000 + "s...");
            }

            @Override
            public void onFinish() {
                goToNextScreen(false, etDescription.getText().toString().trim(), emergencyType);
            }
        }.start();
    }

    private void cancelCountdown() {
        if (countDownTimer != null) countDownTimer.cancel();
    }

    private void goToNextScreen(boolean highAlert, String description, String type) {
        cancelCountdown();
        Intent intent = new Intent(EmergencyDetailActivity.this, CancelConfirmActivity.class);
        intent.putExtra("HIGH_ALERT", highAlert);
        intent.putExtra("DESCRIPTION", description);
        intent.putExtra("EMERGENCY_TYPE", type); // pass type
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelCountdown();
    }
}