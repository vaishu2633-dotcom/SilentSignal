package com.example.silentsignal;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class EmergencySentActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST = 1001;
    private static final int SMS_PERMISSION_REQUEST = 1002;

    TextView tvEmergencyType, tvDescription, tvMapLink, tvLatLong;
    Button btnShare;

    FusedLocationProviderClient fusedLocationClient;
    double latitude, longitude;

    String emergencyType;

    // Emergency contacts
    String family, medical, fire, accident, kidnapping, scam;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_sent);

        tvEmergencyType = findViewById(R.id.tvEmergencyType);
        tvDescription = findViewById(R.id.tvDescription);
        tvMapLink = findViewById(R.id.tvMapLink);
        tvLatLong = findViewById(R.id.tvLatLong);
        btnShare = findViewById(R.id.btnShare);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        loadContacts();
        loadEmergencyInfo();
        fetchLocation();

        btnShare.setOnClickListener(v -> shareEmergency());
    }

    private void loadContacts() {
        SharedPreferences prefs = getSharedPreferences("SilentSignals", MODE_PRIVATE);
        family = prefs.getString("family", "");
        medical = prefs.getString("medical", "108");
        fire = prefs.getString("fire", "101");
        accident = prefs.getString("accident", "100");
        kidnapping = prefs.getString("kidnapping", "112");
        scam = prefs.getString("scam", "155");
    }

    private void loadEmergencyInfo() {
        emergencyType = getIntent().getStringExtra("EMERGENCY_TYPE");
        if (emergencyType == null) emergencyType = "Unknown";

        String description = getIntent().getStringExtra("DESCRIPTION");
        tvEmergencyType.setText("Emergency: " + emergencyType);
        if (description != null && !description.isEmpty()) {
            tvDescription.setText(description);
        } else {
            tvDescription.setText("No description provided");
        }
    }

    private boolean isLocationEnabled() {
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        return lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
                || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    private void fetchLocation() {
        if (!isLocationEnabled()) {
            Toast.makeText(this, "Enable GPS first", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
            return;
        }

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location == null) {
                        Toast.makeText(this, "Location not available", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    latitude = location.getLatitude();
                    longitude = location.getLongitude();

                    tvLatLong.setText("Lat: " + latitude + ", Lng: " + longitude);

                    if (isInternetAvailable()) {
                        tvMapLink.setText("Open in Google Maps");
                        tvMapLink.setOnClickListener(v -> {
                            String uri = "https://www.google.com/maps?q=" + latitude + "," + longitude;
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
                        });
                    }

                    sendEmergencySMS();
                });
    }

    private boolean isInternetAvailable() {
        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo ni = cm.getActiveNetworkInfo();
        return ni != null && ni.isConnected();
    }

    private void sendEmergencySMS() {
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_PERMISSION_REQUEST);
            return;
        }

        String message = "🚨 EMERGENCY: " + emergencyType +
                "\nLocation: https://maps.google.com/?q=" + latitude + "," + longitude +
                "\n" + tvDescription.getText();

        SmsManager smsManager = SmsManager.getDefault();

        if (!family.isEmpty()) smsManager.sendTextMessage(family, null, message, null, null);

        switch (emergencyType.toLowerCase()) {
            case "medical":
                smsManager.sendTextMessage(medical, null, message, null, null);
                break;
            case "fire":
                smsManager.sendTextMessage(fire, null, message, null, null);
                break;
            case "accident":
                smsManager.sendTextMessage(accident, null, message, null, null);
                break;
            case "kidnapping":
                smsManager.sendTextMessage(kidnapping, null, message, null, null);
                break;
            case "scam":
                smsManager.sendTextMessage(scam, null, message, null, null);
                break;
        }

        Toast.makeText(this, "Emergency SMS sent", Toast.LENGTH_LONG).show();
    }

    private void shareEmergency() {
        String text = "🚨 Emergency: " + emergencyType +
                "\nLocation: https://maps.google.com/?q=" + latitude + "," + longitude;

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(intent, "Share via"));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            fetchLocation();
        }

        if (requestCode == SMS_PERMISSION_REQUEST
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            sendEmergencySMS();
        }
    }
}