package com.s23010277.petcarepro;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

public class PetProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private ImageView ivPetPhoto;
    private EditText etPetName, etPetAge;
    private Button btnChangePhoto, btnSavePetProfile;

    private Uri petPhotoUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_profile);

        ivPetPhoto = findViewById(R.id.ivPetPhoto);
        etPetName = findViewById(R.id.etPetName);
        etPetAge = findViewById(R.id.etPetAge);
        btnChangePhoto = findViewById(R.id.btnChangePhoto);
        btnSavePetProfile = findViewById(R.id.btnSavePetProfile);

        // Get data passed from HomeActivity
        Intent intent = getIntent();
        if (intent != null) {
            String petName = intent.getStringExtra("petName");
            String petAge = intent.getStringExtra("petAge");
            String photoUri = intent.getStringExtra("petPhotoUri");

            if (petName != null) etPetName.setText(petName);
            if (petAge != null && petAge.contains(":")) {
                etPetAge.setText(petAge.replace("Age: ", "").replace(" years", ""));
            }

            if (photoUri != null) {
                petPhotoUri = Uri.parse(photoUri);
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), petPhotoUri);
                    ivPetPhoto.setImageBitmap(bitmap);
                } catch (IOException e) {
                    e.printStackTrace();
                    ivPetPhoto.setImageResource(R.drawable.pet_icon);
                }
            }
        }

        // Handle image change
        btnChangePhoto.setOnClickListener(v -> {
            Intent pickImageIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(pickImageIntent, PICK_IMAGE_REQUEST);
        });

        // Handle save
        btnSavePetProfile.setOnClickListener(v -> {
            String newName = etPetName.getText().toString().trim();
            String newAge = etPetAge.getText().toString().trim();

            if (newName.isEmpty() || newAge.isEmpty()) {
                Toast.makeText(this, "Please enter both name and age", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent resultIntent = new Intent();
            resultIntent.putExtra("petName", newName);
            resultIntent.putExtra("petAge", "Age: " + newAge + " years");

            if (petPhotoUri != null) {
                resultIntent.putExtra("petPhotoUri", petPhotoUri.toString());
            }

            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            petPhotoUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), petPhotoUri);
                ivPetPhoto.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

