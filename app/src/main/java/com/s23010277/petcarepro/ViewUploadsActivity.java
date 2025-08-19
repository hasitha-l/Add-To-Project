package com.s23010277.petcarepro;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ViewUploadsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_uploads); // Ensure this layout file exists

        // Set up the toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Previous Uploads");
        }

        // A simple text view to indicate where the uploads will be displayed
        TextView tvPlaceholder = findViewById(R.id.tv_uploads_placeholder);
        tvPlaceholder.setText("Your uploaded health records will be displayed here.");

        // In a real application, you would add code here to:
        // 1. Fetch uploaded image URIs or file paths from your database or storage.
        // 2. Use an adapter to populate a RecyclerView or GridView with these images.
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle back button in toolbar
        if (item.getItemId() == android.R.id.home) {
            finish(); // Go back to the previous activity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}