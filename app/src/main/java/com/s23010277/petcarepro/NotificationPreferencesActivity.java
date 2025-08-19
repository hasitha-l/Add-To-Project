package com.s23010277.petcarepro;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class NotificationPreferencesActivity extends AppCompatActivity {

    private Switch switchReminderNotifications;
    private Switch switchHealthRecordUpdates;
    private SharedPreferences sharedPreferences;

    private static final String PREFS_NAME = "NotificationPrefs";
    private static final String KEY_REMINDER_NOTIFICATIONS = "reminderNotifications";
    private static final String KEY_HEALTH_RECORD_UPDATES = "healthRecordUpdates";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_preferences); // Ensure you have activity_notification_preferences.xml layout

        // Set up the toolbar
        Toolbar toolbar = findViewById(R.id.toolbar); // Assuming a toolbar with id 'toolbar'
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Enable back button
            getSupportActionBar().setTitle("Notification Preferences");
        }

        // Initialize views
        switchReminderNotifications = findViewById(R.id.switchReminderNotifications);
        switchHealthRecordUpdates = findViewById(R.id.switchHealthRecordUpdates);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Load saved preferences
        loadNotificationPreferences();

        // Set listeners for switches
        switchReminderNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveNotificationPreference(KEY_REMINDER_NOTIFICATIONS, isChecked);
            Toast.makeText(NotificationPreferencesActivity.this,
                    "Reminder Notifications: " + (isChecked ? "On" : "Off"),
                    Toast.LENGTH_SHORT).show();
        });

        switchHealthRecordUpdates.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveNotificationPreference(KEY_HEALTH_RECORD_UPDATES, isChecked);
            Toast.makeText(NotificationPreferencesActivity.this,
                    "Health Record Updates: " + (isChecked ? "On" : "Off"),
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void loadNotificationPreferences() {
        boolean reminderNotifications = sharedPreferences.getBoolean(KEY_REMINDER_NOTIFICATIONS, true); // Default to true
        boolean healthRecordUpdates = sharedPreferences.getBoolean(KEY_HEALTH_RECORD_UPDATES, true); // Default to true

        switchReminderNotifications.setChecked(reminderNotifications);
        switchHealthRecordUpdates.setChecked(healthRecordUpdates);
    }

    private void saveNotificationPreference(String key, boolean value) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key, value);
        editor.apply();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle back button in toolbar
        if (item.getItemId() == android.R.id.home) {
            finish(); // Go back to the previous activity (SettingsActivity)
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
