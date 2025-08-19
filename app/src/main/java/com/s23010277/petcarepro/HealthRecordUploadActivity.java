package com.s23010277.petcarepro;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HealthRecordUploadActivity extends AppCompatActivity {
    Button btnUploadFromGallery, btnScanDocument, btnViewUploads;
    BottomNavigationView bottomNavigationView;

    // Define a request code for the camera intent
    private static final int REQUEST_IMAGE_CAPTURE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_record);

        btnUploadFromGallery = findViewById(R.id.btn_upload_from_gallery);
        btnScanDocument = findViewById(R.id.btn_scan_document);
        btnViewUploads = findViewById(R.id.btn_view_uploads);

        // Listener for "Upload from Gallery" button
        btnUploadFromGallery.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 1);
        });

        // Listener for "Scan a Document" button
        btnScanDocument.setOnClickListener(v -> {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            // Check if there is a camera app to handle the intent
            if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            } else {
                Toast.makeText(this, "No camera application found.", Toast.LENGTH_SHORT).show();
            }
        });

        // Listener for "View Previous Uploads" button
        btnViewUploads.setOnClickListener(v -> {
            // Start the new activity to show uploaded records
            startActivity(new Intent(HealthRecordUploadActivity.this, ViewUploadsActivity.class));
        });

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_health_records);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.navigation_home) {
                startActivity(new Intent(this, HomeActivity.class));
            } else if (id == R.id.navigation_maps) {
                startActivity(new Intent(this, MapActivity.class));
            } else if (id == R.id.navigation_health_records) {
                return true;
            } else if (id == R.id.navigation_reminders) {
                startActivity(new Intent(this, RemindersActivity.class));
            }

            overridePendingTransition(0, 0);
            finish();
            return true;
        });
    }

    // Handle results from both gallery and camera intents
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == 1 && data != null) {
                // Image selected from gallery
                Toast.makeText(this, "Image selected from gallery!", Toast.LENGTH_SHORT).show();
                // You can get the URI and process the image here:
                // Uri selectedImageUri = data.getData();
            } else if (requestCode == REQUEST_IMAGE_CAPTURE && data != null) {
                // Image captured from camera
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
                if (imageBitmap != null) {
                    Toast.makeText(this, "Document scanned!", Toast.LENGTH_SHORT).show();
                    // You can process the imageBitmap here for upload
                }
            }
        }
    }
}