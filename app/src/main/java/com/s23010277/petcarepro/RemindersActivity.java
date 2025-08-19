package com.s23010277.petcarepro;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class RemindersActivity extends AppCompatActivity {

    private static final String TAG = "RemindersActivity";

    private Spinner spinnerType;
    private EditText etDate, etTime;
    private Switch switchNotify;
    private Button btnAddReminder;

    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminders); // Ensure this layout file exists

        dbHelper = new DBHelper(this);

        spinnerType = findViewById(R.id.spinner_type);
        etDate = findViewById(R.id.et_date);
        etTime = findViewById(R.id.et_time);
        switchNotify = findViewById(R.id.switch_notify);
        btnAddReminder = findViewById(R.id.btn_add_reminder);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.reminder_types, // Ensure you have this string array in res/values/strings.xml
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        btnAddReminder.setOnClickListener(v -> {
            String type = spinnerType.getSelectedItem().toString();
            String date = etDate.getText().toString().trim();
            String time = etTime.getText().toString().trim();
            boolean notify = switchNotify.isChecked();

            Log.d(TAG, "Adding reminder: type=" + type + ", date=" + date + ", time=" + time + ", notify=" + notify);

            if (TextUtils.isEmpty(date)) {
                Toast.makeText(this, "Please enter a date", Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(time)) {
                Toast.makeText(this, "Please enter a time", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.addReminder(type, date, time, notify);
            if (success) {
                Toast.makeText(this, "Reminder saved successfully!", Toast.LENGTH_SHORT).show();

                // Clear inputs (optional)
                etDate.setText("");
                etTime.setText("");
                switchNotify.setChecked(false);

                // Navigate back to HomeActivity and refresh reminders there
                Intent intent = new Intent(RemindersActivity.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                intent.putExtra("refreshReminders", true); // You might use this in HomeActivity's onResume
                startActivity(intent);
                finish(); // Close this activity

                Log.d(TAG, "Reminder saved and navigating back to HomeActivity");
            } else {
                Toast.makeText(this, "Failed to save reminder.", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "DB insert failed");
            }
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_reminders);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.navigation_home) {
                startActivity(new Intent(this, HomeActivity.class));
            } else if (id == R.id.navigation_health_records) {
                startActivity(new Intent(this, HealthRecordUploadActivity.class));
            } else if (id == R.id.navigation_maps) {
                startActivity(new Intent(this, MapActivity.class));
            } else if (id == R.id.navigation_activity_tracking) { // Added for Community Feed navigation
                startActivity(new Intent(this, ActivityTrackingActivity.class));
            } else if (id == R.id.navigation_reminders) {
                return true; // Already on this page
            }

            overridePendingTransition(0, 0); // Disable activity transition animation
            finish(); // Finish current activity to prevent back stack growth
            return true;
        });
    }
}
