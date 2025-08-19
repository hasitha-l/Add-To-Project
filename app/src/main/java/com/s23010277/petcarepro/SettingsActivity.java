package com.s23010277.petcarepro;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SettingsActivity extends AppCompatActivity {

    private Button btnEditProfile, btnNotificationPrefs, btnPrivacyPolicy, btnLogout;
    private Switch switchDarkMode;
    private BottomNavigationView bottomNavigationView;
    private SharedPreferences sharedPreferences;

    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_DARK_MODE = "darkModeEnabled";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        initializeViews();
        setButtonListeners();
        setupBottomNavigation();
        setupDarkModeSwitch();
    }

    private void initializeViews() {
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        btnNotificationPrefs = findViewById(R.id.btn_notifications);
        btnPrivacyPolicy = findViewById(R.id.btn_privacy);
        btnLogout = findViewById(R.id.btn_logout);
        switchDarkMode = findViewById(R.id.switch_dark_mode);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
    }

    private void setButtonListeners() {
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        btnNotificationPrefs.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, NotificationPreferencesActivity.class);
            startActivity(intent);
        });

        // This is the key change: Launch PrivacyPolicyActivity on button click
        btnPrivacyPolicy.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, PrivacyPolicyActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void setupDarkModeSwitch() {
        boolean isDarkModeEnabled = sharedPreferences.getBoolean(KEY_DARK_MODE, false);
        switchDarkMode.setChecked(isDarkModeEnabled);

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean(KEY_DARK_MODE, isChecked);
            editor.apply();

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            recreate();
        });
    }

    private void setupBottomNavigation() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.navigation_home) {
                    startActivity(new Intent(this, HomeActivity.class));
                } else if (itemId == R.id.navigation_maps) {
                    startActivity(new Intent(this, MapActivity.class));
                } else if (itemId == R.id.navigation_health_records) {
                    startActivity(new Intent(this, HealthRecordUploadActivity.class));
                } else if (itemId == R.id.navigation_reminders) {
                    startActivity(new Intent(this, RemindersActivity.class));
                } else if (itemId == R.id.navigation_activity_tracking) {
                    startActivity(new Intent(this, ActivityTrackingActivity.class));
                }
                return true;
            });
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_overflow_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            Toast.makeText(this, "Activity Tracking clicked from overflow menu", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(SettingsActivity.this, ActivityTrackingActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_settings) {
            Toast.makeText(this, "Settings clicked from overflow menu (already here)", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}