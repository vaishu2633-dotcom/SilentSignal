package com.example.silentsignal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ImageView imgProfile;
    private ImageButton btnMedical, btnFire, btnAccident, btnKidnapping, btnScam;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imgProfile = findViewById(R.id.imgProfile);
        btnMedical = findViewById(R.id.btnMedical);
        btnFire = findViewById(R.id.btnFire);
        btnAccident = findViewById(R.id.btnAccident);
        btnKidnapping = findViewById(R.id.btnKidnapping);
        btnScam = findViewById(R.id.btnScam);

        // Load profile photo
        loadProfilePhoto();

        // Profile icon click
        imgProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        // Emergency icon clicks
        btnMedical.setOnClickListener(v -> openEmergencyDetail("Medical"));
        btnFire.setOnClickListener(v -> openEmergencyDetail("Fire"));
        btnAccident.setOnClickListener(v -> openEmergencyDetail("Accident"));
        btnKidnapping.setOnClickListener(v -> openEmergencyDetail("Kidnapping"));
        btnScam.setOnClickListener(v -> openEmergencyDetail("Scam"));
    }

    private void openEmergencyDetail(String type) {
        Intent intent = new Intent(MainActivity.this, EmergencyDetailActivity.class);
        intent.putExtra("EMERGENCY_TYPE", type);
        startActivity(intent);
    }

    private void loadProfilePhoto() {
        SharedPreferences prefs = getSharedPreferences("SilentSignals", MODE_PRIVATE);
        String path = prefs.getString("profileImagePath", "");

        if (!path.isEmpty()) {
            Uri profileUri = Uri.parse(path);
            imgProfile.setImageURI(profileUri);
        } else {
            imgProfile.setImageResource(R.drawable.ic_profile); // default profile icon
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh profile photo in case user updated it in FormActivity
        loadProfilePhoto();
    }
}