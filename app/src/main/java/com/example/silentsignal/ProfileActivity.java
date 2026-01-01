package com.example.silentsignal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;

public class ProfileActivity extends AppCompatActivity {

    ImageView imgProfile;
    TextView tvName, tvAge, tvEmail, tvPhone, tvEmergency,
            tvAddress, tvGender, tvBlood, tvDiseases, tvAllergies;
    Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();
        loadData();
        setupLogout();
    }

    private void initViews() {
        imgProfile = findViewById(R.id.imgProfile);
        tvName = findViewById(R.id.tvName);
        tvAge = findViewById(R.id.tvAge);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvEmergency = findViewById(R.id.tvEmergency);
        tvAddress = findViewById(R.id.tvAddress);
        tvGender = findViewById(R.id.tvGender);
        tvBlood = findViewById(R.id.tvBlood);
        tvDiseases = findViewById(R.id.tvDiseases);
        tvAllergies = findViewById(R.id.tvAllergies);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void loadData() {
        SharedPreferences prefs = getSharedPreferences("SilentSignalPrefs", MODE_PRIVATE);

        // Basic info
        tvName.setText("Name: " + prefs.getString("name", ""));
        tvAge.setText("Age: " + prefs.getString("age", ""));
        tvEmail.setText("Email: " + prefs.getString("email", ""));
        tvPhone.setText("Phone: " + prefs.getString("phone", ""));

        // Emergency contacts
        String emergencyContacts = "Family: " + prefs.getString("family", "") +
                ", Medical: " + prefs.getString("medical", "108") +
                ", Fire: " + prefs.getString("fire", "101") +
                ", Accident: " + prefs.getString("accident", "100") +
                ", Kidnapping: " + prefs.getString("kidnapping", "112") +
                ", Scam: " + prefs.getString("scam", "155");
        tvEmergency.setText("Emergency: " + emergencyContacts);

        // Other info
        tvAddress.setText("Address: " + prefs.getString("address", ""));
        tvGender.setText("Gender: " + prefs.getString("gender", ""));
        tvBlood.setText("Blood: " + prefs.getString("blood", ""));
        tvDiseases.setText("Diseases: " + prefs.getString("diseases", ""));
        tvAllergies.setText("Allergies: " + prefs.getString("allergies", ""));

        // Load profile image
        String path = prefs.getString("profileImagePath", "");
        if (!path.isEmpty()) {
            File file = new File(path);
            if (file.exists()) {
                imgProfile.setImageURI(Uri.fromFile(file));
            } else {
                imgProfile.setImageResource(R.drawable.ic_profile);
            }
        } else {
            imgProfile.setImageResource(R.drawable.ic_profile);
        }
    }

    private void setupLogout() {
        btnLogout.setOnClickListener(v -> {
            // Clear all saved data
            getSharedPreferences("SilentSignalPrefs", MODE_PRIVATE).edit().clear().apply();

            // Navigate to RegistrationActivity
            startActivity(new Intent(ProfileActivity.this, RegistrationActivity.class));
            finishAffinity();
        });
    }
}