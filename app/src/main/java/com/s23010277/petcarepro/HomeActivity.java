package com.s23010277.petcarepro;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout; // Ensure this is imported

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar; // Make sure this import is correct
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.IOException;

public class HomeActivity extends AppCompatActivity {

    private static final int EDIT_PET_REQUEST_CODE = 100;

    private TextView tvPetName, tvPetAge;
    private android.widget.ImageView imgPetPhoto;
    private LinearLayout layoutReminders; // Corrected type to LinearLayout

    private String petName;
    private String petAge;
    private Uri petPhotoUri;

    // Assuming DBHelper class exists and manages your database
    private DBHelper dbHelper;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "PetProfilePrefs";
    private static final String KEY_PET_NAME = "petName";
    private static final String KEY_PET_AGE = "petAge";
    private static final String KEY_PET_PHOTO_URI = "petPhotoUri";

    // Quick Action Buttons
    private Button btnHealthRecordsQuick;
    private Button btnAddReminderQuick;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Set up the MaterialToolbar
        MaterialToolbar topAppBar = findViewById(R.id.topAppBar); // ID from activity_home.xml
        setSupportActionBar(topAppBar);
        // The title "PetCare Pro" is now set in the XML, so no need to set it here programmatically

        // Initialize UI elements
        imgPetPhoto = findViewById(R.id.imgPetPhoto);
        tvPetName = findViewById(R.id.tvPetName);
        tvPetAge = findViewById(R.id.tvPetAge);
        layoutReminders = findViewById(R.id.layoutReminders);
        Button btnEditPet = findViewById(R.id.btn_edit_pet);

        // Initialize Quick Action Buttons
        btnHealthRecordsQuick = findViewById(R.id.btn_health_records_quick);
        btnAddReminderQuick = findViewById(R.id.btn_add_reminder_quick);

        // Initialize database helper and shared preferences
        dbHelper = new DBHelper(this); // Ensure DBHelper constructor is public
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Load and display pet profile and reminders
        loadPetProfile();
        displayPetInfo();
        displayReminders();

        // Set up click listeners for buttons
        btnEditPet.setOnClickListener(v -> {
            // Navigate to PetProfileActivity for editing/adding pet profile
            Intent intent = new Intent(HomeActivity.this, PetProfileActivity.class);
            intent.putExtra("petName", petName);
            intent.putExtra("petAge", petAge);
            if (petPhotoUri != null) {
                intent.putExtra("petPhotoUri", petPhotoUri.toString());
            }
            startActivityForResult(intent, EDIT_PET_REQUEST_CODE);
        });

        btnHealthRecordsQuick.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, HealthRecordUploadActivity.class));
        });

        btnAddReminderQuick.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, RemindersActivity.class)); // Assuming RemindersActivity can handle adding
        });

        // Set up Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_home); // Highlight home icon

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Intent intent = null;

            if (id == R.id.navigation_home) {
                return true; // Already on this page
            } else if (id == R.id.navigation_maps) {
                intent = new Intent(this, MapActivity.class);
            } else if (id == R.id.navigation_health_records) {
                intent = new Intent(this, HealthRecordUploadActivity.class);
            } else if (id == R.id.navigation_reminders) {
                intent = new Intent(this, RemindersActivity.class);
            } else if (id == R.id.navigation_activity_tracking) {
                intent = new Intent(this, ActivityTrackingActivity.class);
            }

            if (intent != null) {
                // Use FLAG_ACTIVITY_REORDER_TO_FRONT for main navigation activities
                // This brings an existing instance to the front instead of creating a new one.
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                overridePendingTransition(0, 0); // Disable activity transition animation
            }
            return true;
        });
    }

    /**
     * Inflates the overflow menu (home_overflow_menu.xml) into the MaterialToolbar.
     * This makes the three-dot icon visible.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_overflow_menu, menu);
        return true;
    }

    /**
     * Handles clicks on the items in the overflow menu.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) { // Matches ID in home_overflow_menu.xml
            startActivity(new Intent(this, ActivityTrackingActivity.class));
            return true;
        } else if (id == R.id.action_settings) { // Matches ID in home_overflow_menu.xml
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        // Add more else if blocks for other items you might add to home_overflow_menu.xml

        return super.onOptionsItemSelected(item);
    }

    /**
     * Loads pet name, age, and photo URI from SharedPreferences.
     */
    private void loadPetProfile() {
        petName = sharedPreferences.getString(KEY_PET_NAME, "Buddy"); // Default name
        petAge = sharedPreferences.getString(KEY_PET_AGE, "Age: 3 years"); // Default age
        String photoUriStr = sharedPreferences.getString(KEY_PET_PHOTO_URI, null);
        if (photoUriStr != null) {
            petPhotoUri = Uri.parse(photoUriStr);
        } else {
            petPhotoUri = null; // No photo saved
        }
    }

    /**
     * Saves pet name, age, and photo URI to SharedPreferences.
     */
    private void savePetProfile(String name, String age, Uri photoUri) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_PET_NAME, name);
        editor.putString(KEY_PET_AGE, age);
        if (photoUri != null) {
            editor.putString(KEY_PET_PHOTO_URI, photoUri.toString());
        } else {
            editor.remove(KEY_PET_PHOTO_URI); // Remove if no photo
        }
        editor.apply();
    }

    /**
     * Updates the UI (TextViews and ImageView) with pet information.
     */
    private void displayPetInfo() {
        tvPetName.setText(petName);
        tvPetAge.setText(petAge);

        if (petPhotoUri != null) {
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), petPhotoUri);
                imgPetPhoto.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
                imgPetPhoto.setImageResource(R.drawable.pet_icon); // Fallback if image loading fails
            }
        } else {
            imgPetPhoto.setImageResource(R.drawable.pet_icon); // Default icon if no photo URI
        }
    }

    /**
     * Fetches and displays upcoming reminders from the database.
     */
    private void displayReminders() {
        layoutReminders.removeAllViews(); // Clear existing views before adding new ones

        // Create a default placeholder message
        TextView defaultReminderView = new TextView(this);
        defaultReminderView.setText("No reminders yet.");
        defaultReminderView.setTextSize(16);
        defaultReminderView.setPadding(0, 12, 0, 12);
        defaultReminderView.setTextColor(getResources().getColor(R.color.text_secondary, getTheme()));

        Cursor cursor = dbHelper.getAllReminders(); // Fetch all reminders from DB

        if (cursor != null && cursor.moveToFirst()) {
            // Reminders found, remove the default placeholder if it was added
            // (The default placeholder is initially in XML, but also added programmatically if cursor is empty)
            // A more robust check might be needed if other views can exist
            // For now, assume if cursor has data, we remove the explicit TextView.
            if (layoutReminders.getChildCount() == 1 && ((TextView)layoutReminders.getChildAt(0)).getText().equals("No reminders yet.")) {
                layoutReminders.removeAllViews(); // Clear the single placeholder if present
            }

            do {
                String type = cursor.getString(cursor.getColumnIndexOrThrow("Type"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("Date"));
                String time = cursor.getString(cursor.getColumnIndexOrThrow("Time"));

                TextView reminderView = new TextView(this);
                reminderView.setText("• " + type + " on " + date + " at " + time);
                reminderView.setTextSize(16);
                reminderView.setPadding(0, 8, 0, 8);
                reminderView.setTextColor(getResources().getColor(R.color.text_primary, getTheme()));

                layoutReminders.addView(reminderView); // Add to layout
            } while (cursor.moveToNext());
            cursor.close(); // Close cursor
        } else {
            // No reminders found, add the default placeholder if it's not already there
            if (layoutReminders.getChildCount() == 0) { // Only add if the layout is truly empty
                layoutReminders.addView(defaultReminderView);
            }
        }
    }

    /**
     * Handles the result from activities started with startActivityForResult (e.g., PetProfileActivity).
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Handle result from PetProfileActivity (after editing pet profile)
        if (requestCode == EDIT_PET_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            petName = data.getStringExtra("petName");
            petAge = data.getStringExtra("petAge");
            String uriStr = data.getStringExtra("petPhotoUri");
            if (uriStr != null) {
                petPhotoUri = Uri.parse(uriStr);
            } else {
                petPhotoUri = null; // No photo selected/removed
            }
            displayPetInfo(); // Update UI with new pet info
            savePetProfile(petName, petAge, petPhotoUri); // Save new pet info
        }
    }

    /**
     * Called when the activity is becoming visible to the user.
     * Used to refresh data that might have changed in other activities.
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadPetProfile(); // Ensure latest data from shared preferences is loaded
        displayPetInfo(); // Update pet info display
        displayReminders(); // Refresh reminders (in case they were added/edited in RemindersActivity)
    }
}