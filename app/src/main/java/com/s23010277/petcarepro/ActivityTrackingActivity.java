package com.s23010277.petcarepro;

import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ActivityTrackingActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private TextView tvActivityStatus, tvMovementCount;
    private ProgressBar pbActivity;
    private Button btnReset;

    private float lastX, lastY, lastZ;
    private static final float SHAKE_THRESHOLD = 5.0f;
    private int movementCount = 0;
    private boolean isFirstRun = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tracking);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Activity Tracking");
        }

        tvActivityStatus = findViewById(R.id.tvActivityStatus);
        tvMovementCount = findViewById(R.id.tvMovementCount);
        pbActivity = findViewById(R.id.pbActivity);
        btnReset = findViewById(R.id.btnReset); // Assuming you have a reset button in your layout

        // Initialize sensor manager and accelerometer
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accelerometer == null) {
                Toast.makeText(this, "Accelerometer not available on this device.", Toast.LENGTH_SHORT).show();
            }
        }

        // Set up the reset button functionality
        btnReset.setOnClickListener(v -> {
            movementCount = 0;
            tvMovementCount.setText("0");
            pbActivity.setProgress(0);
            tvActivityStatus.setText("Tracking reset. Start moving!");
            Toast.makeText(this, "Activity tracking reset.", Toast.LENGTH_SHORT).show();
        });

        // Initialize Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_activity_tracking);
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
                return true; // Already on this page
            }
            overridePendingTransition(0, 0);
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (accelerometer != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            if (isFirstRun) {
                lastX = x;
                lastY = y;
                lastZ = z;
                isFirstRun = false;
                return;
            }

            float delta = (float) Math.sqrt(Math.pow(x - lastX, 2) + Math.pow(y - lastY, 2) + Math.pow(z - lastZ, 2));

            int progress = (int) (delta * 10);
            pbActivity.setProgress(Math.min(progress, 100));

            if (delta > SHAKE_THRESHOLD) {
                tvActivityStatus.setText("Pet is moving!");
                movementCount++;
                tvMovementCount.setText(String.valueOf(movementCount));
            } else {
                tvActivityStatus.setText("Pet is still.");
            }

            lastX = x;
            lastY = y;
            lastZ = z;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // This method is not used for simple accelerometer tracking.
    }
}