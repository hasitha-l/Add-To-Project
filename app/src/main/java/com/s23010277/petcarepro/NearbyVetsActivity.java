package com.s23010277.petcarepro;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.util.Log; // Added for debugging

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NearbyVetsActivity extends AppCompatActivity {

    private TextView vetNameView, addressView, phoneView;
    private Button callButton;
    private String vetName;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nearby_vets);

        // Initialize toolbar
        Toolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Nearby Vet Details");
        }

        // Initialize views
        vetNameView = findViewById(R.id.textVetName);
        addressView = findViewById(R.id.textAddress);
        phoneView = findViewById(R.id.textPhone);
        callButton = findViewById(R.id.buttonCallVet);

        // Get vet name from intent, and provide a fallback
        vetName = getIntent().getStringExtra("spot_name");
        // Log the received vet name for debugging
        Log.d("NearbyVetsActivity", "Received vet name: " + vetName);

        if (vetName == null || vetName.isEmpty()) {
            vetName = "Unknown Vet";
        }

        // Set UI content based on vet name
        vetNameView.setText(vetName);

        // Populate address and phone based on vet name (sample data)
        switch (vetName.toLowerCase()) {
            case "colombo city vet clinic":
                addressView.setText("12 Flower St, Colombo");
                phoneView.setText("+94 112 222 333");
                break;
            case "nugegoda public vet":
                addressView.setText("78 Green Rd, Nugegoda");
                phoneView.setText("+94 115 444 555");
                break;
            case "kandy animal hospital":
                addressView.setText("15 Temple St, Kandy");
                phoneView.setText("+94 118 777 888");
                break;
            case "happy paws veterinary clinic": // Example added in earlier prompt
                addressView.setText("12 Flower St, Colombo");
                phoneView.setText("+94 112 222 333");
                break;
            case "green valley animal hospital": // Example added in earlier prompt
                addressView.setText("78 Green Rd, Nugegoda");
                phoneView.setText("+94 115 444 555");
                break;
            case "care & cure vets": // Example added in earlier prompt
                addressView.setText("50 Main St, Maharagama");
                phoneView.setText("+94 117 666 777");
                break;
            default:
                addressView.setText("Unknown Address");
                phoneView.setText("N/A");
                Log.w("NearbyVetsActivity", "Vet name not found in switch: " + vetName);
                break;
        }

        // Call button → initiate phone call intent
        callButton.setOnClickListener(v -> {
            String phoneNumber = phoneView.getText().toString();
            if (!phoneNumber.equals("N/A") && !phoneNumber.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phoneNumber));
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "No phone app available to make calls.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Phone number not available.", Toast.LENGTH_SHORT).show();
            }
        });

        // Initialize Bottom Navigation
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        // Corrected logic: No finish() here to ensure proper bottom nav stack
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Intent intent = null;

            if (itemId == R.id.navigation_home) {
                intent = new Intent(this, HomeActivity.class);
            } else if (itemId == R.id.navigation_maps) {
                // Already on the Maps activity (or returning to it), do nothing special
                return true;
            } else if (itemId == R.id.navigation_health_records) {
                intent = new Intent(this, HealthRecordUploadActivity.class);
            } else if (itemId == R.id.navigation_reminders) {
                intent = new Intent(this, RemindersActivity.class);
            } else if (itemId == R.id.navigation_activity_tracking) {
                intent = new Intent(this, ActivityTrackingActivity.class);
            }

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                overridePendingTransition(0, 0); // Disable transition animation
            }
            return true;
        });
    }

    // Handle toolbar back button click
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // This `finish()` is correct for the toolbar back button
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Set the selected item in onResume to handle back navigation correctly
    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigationView != null) {
            // Highlight the Maps icon when this activity is resumed
            bottomNavigationView.setSelectedItemId(R.id.navigation_maps);
        }
    }
}