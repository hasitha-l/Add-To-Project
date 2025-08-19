package com.s23010277.petcarepro;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPhone;
    private Button btnSave;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        btnSave = findViewById(R.id.btnSave);

        // Load existing profile data (you can replace this with your actual data loading logic)
        loadUserProfile();

        btnSave.setOnClickListener(v -> {
            if (validateInput()) {
                // Save profile info to database or preferences
                saveUserProfile();

                Toast.makeText(EditProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                finish(); // close the activity
            }
        });
    }

    private void loadUserProfile() {
        // For demonstration, pre-fill fields with dummy data or fetch from storage/database
        etName.setText("John Doe");
        etEmail.setText("john@example.com");
        etPhone.setText("1234567890");
    }

    private boolean validateInput() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            return false;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            return false;
        }
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Phone number is required");
            return false;
        }
        if (phone.length() < 7) {
            etPhone.setError("Enter a valid phone number");
            return false;
        }
        return true;
    }

    private void saveUserProfile() {
        // Replace with your saving logic: database, shared preferences, or API call
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        // Example: Save in SharedPreferences (simple)
        getSharedPreferences("UserProfile", MODE_PRIVATE)
                .edit()
                .putString("name", name)
                .putString("email", email)
                .putString("phone", phone)
                .apply();
    }
}
