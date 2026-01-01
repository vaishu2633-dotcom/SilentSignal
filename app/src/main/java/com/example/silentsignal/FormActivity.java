package com.example.silentsignal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;

public class FormActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 101;

    ImageView imgProfile;
    Button btnSelectPhoto, btnSubmit;

    EditText etName, etAge, etEmail, etPhone, etFamily, etMedical,
            etFire, etAccident, etKidnapping, etScam,
            etAddress, etDiseases, etAllergies;

    Spinner spinnerGender, spinnerBlood;

    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        // Views
        imgProfile = findViewById(R.id.imgProfile);
        btnSelectPhoto = findViewById(R.id.btnSelectPhoto);
        btnSubmit = findViewById(R.id.btnSubmit);

        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etFamily = findViewById(R.id.etFamily);
        etMedical = findViewById(R.id.etMedical);
        etFire = findViewById(R.id.etFire);
        etAccident = findViewById(R.id.etAccident);
        etKidnapping = findViewById(R.id.etKidnapping);
        etScam = findViewById(R.id.etScam);
        etAddress = findViewById(R.id.etAddress);
        etDiseases = findViewById(R.id.etDiseases);
        etAllergies = findViewById(R.id.etAllergies);

        spinnerGender = findViewById(R.id.spinnerGender);
        spinnerBlood = findViewById(R.id.spinnerBlood);

        setupSpinners();

        // Select photo
        btnSelectPhoto.setOnClickListener(v -> openImagePicker());

        // Submit form
        btnSubmit.setOnClickListener(v -> saveForm());
    }

    private void setupSpinners() {
        String[] genders = {"Select Gender", "Male", "Female", "Other"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, genders);
        spinnerGender.setAdapter(genderAdapter);

        String[] bloodGroups = {"Select Blood Group", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> bloodAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, bloodGroups);
        spinnerBlood.setAdapter(bloodAdapter);
    }

    private void openImagePicker() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Profile Photo"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            imgProfile.setImageURI(selectedImageUri);
        }
    }

    private void saveForm() {
        if (etName.getText().toString().trim().isEmpty()) {
            toast("Enter Name");
            return;
        }
        if (etPhone.getText().toString().trim().isEmpty()) {
            toast("Enter Phone");
            return;
        }

        SharedPreferences prefs = getSharedPreferences("SilentSignalPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        // Save all fields
        editor.putString("name", etName.getText().toString());
        editor.putString("age", etAge.getText().toString());
        editor.putString("gender", spinnerGender.getSelectedItem().toString());
        editor.putString("email", etEmail.getText().toString());
        editor.putString("phone", etPhone.getText().toString());

        editor.putString("family", etFamily.getText().toString());
        editor.putString("medical", etMedical.getText().toString());
        editor.putString("fire", etFire.getText().toString());
        editor.putString("accident", etAccident.getText().toString());
        editor.putString("kidnapping", etKidnapping.getText().toString());
        editor.putString("scam", etScam.getText().toString());

        editor.putString("address", etAddress.getText().toString());
        editor.putString("blood", spinnerBlood.getSelectedItem().toString());
        editor.putString("diseases", etDiseases.getText().toString());
        editor.putString("allergies", etAllergies.getText().toString());

        // Save profile image URI
        if (selectedImageUri != null) {
            editor.putString("profileImagePath", selectedImageUri.toString());
        }

        editor.putBoolean("formCompleted", true);
        editor.apply();

        toast("Details Saved Successfully");

        // Open MainActivity
        Intent intent = new Intent(FormActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}