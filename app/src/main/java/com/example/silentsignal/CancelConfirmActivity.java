package com.example.silentsignal;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CancelConfirmActivity extends AppCompatActivity {

    private TextView tvCountdown, tvInfo;
    private Button btnCancel;

    private CountDownTimer countDownTimer;
    private final long countdownTime = 5000; // 5 seconds
    private final long interval = 1000; // 1 second

    private String emergencyType; // store emergency type

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cancel_confirm);

        tvCountdown = findViewById(R.id.tvCountdown);
        tvInfo = findViewById(R.id.tvInfo);
        btnCancel = findViewById(R.id.btnCancel);

        // Get emergency type from intent
        emergencyType = getIntent().getStringExtra("EMERGENCY_TYPE");
        if (emergencyType == null) emergencyType = "Unknown";

        startCountdown();

        btnCancel.setOnClickListener(v -> {
            if (countDownTimer != null) countDownTimer.cancel();
            tvInfo.setText("Alert Cancelled ✅");
            finish();
        });
    }

    private void startCountdown() {
        countDownTimer = new CountDownTimer(countdownTime, interval) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvCountdown.setText(String.valueOf(millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                tvCountdown.setText("0");
                proceedAfterCountdown();
            }
        }.start();
    }

    private void proceedAfterCountdown() {
        // Pass emergency type to EmergencySentActivity
        Intent intent = new Intent(CancelConfirmActivity.this, EmergencySentActivity.class);
        intent.putExtra("EMERGENCY_TYPE", emergencyType);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}