package com.s23010277.petcarepro;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
// import android.widget.ImageView; // No longer needed
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private static final int LOCATION_PERMISSION_REQUEST = 100;

    private SearchView searchView;
    private BottomNavigationView bottomNavigationView;

    private MaterialCardView vetDetailsBottomSheet;
    // private ImageView ivClinicImage; // Removed: ImageView no longer in XML
    private TextView tvClinicNameSheet;
    private TextView tvClinicRatingSheet;
    private Button btnDetails;

    private String selectedVetName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        initializeViews();
        setupBottomNavigation();
        setupSearchListener();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        checkLocationPermission();

        btnDetails.setOnClickListener(v -> {
            if (!selectedVetName.isEmpty()) {
                Intent intent = new Intent(MapActivity.this, NearbyVetsActivity.class);
                intent.putExtra("spot_name", selectedVetName);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Please select a vet clinic first.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initializeViews() {
        searchView = findViewById(R.id.search_view);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        vetDetailsBottomSheet = findViewById(R.id.vet_details_bottom_sheet);
        // ivClinicImage = findViewById(R.id.iv_clinic_image); // Removed: ImageView no longer in XML
        tvClinicNameSheet = findViewById(R.id.tv_clinic_name_sheet);
        tvClinicRatingSheet = findViewById(R.id.tv_clinic_rating_sheet);
        btnDetails = findViewById(R.id.btn_details);

        vetDetailsBottomSheet.setVisibility(View.GONE);
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.navigation_maps);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_maps) {
                return true;
            }

            Intent intent = null;
            if (itemId == R.id.navigation_home) {
                intent = new Intent(this, HomeActivity.class);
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
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
            return true;
        });
    }

    private void setupSearchListener() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                Toast.makeText(MapActivity.this, "Searching for: " + query, Toast.LENGTH_SHORT).show();
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        enableMyLocation();
        addSampleMarkers();

        mMap.setOnMarkerClickListener(marker -> {
            selectedVetName = marker.getTitle();

            tvClinicNameSheet.setText(selectedVetName);
            tvClinicRatingSheet.setText("4.8 ★ (120 reviews)");
            // ivClinicImage.setImageResource(R.drawable.vet_clinic_placeholder); // Removed: ImageView no longer in XML

            vetDetailsBottomSheet.setVisibility(View.VISIBLE);

            return true;
        });

        mMap.setOnMapClickListener(latLng -> {
            vetDetailsBottomSheet.setVisibility(View.GONE);
        });
    }

    private void addSampleMarkers() {
        LatLng colombo = new LatLng(6.9271, 79.8612);
        LatLng nugegoda = new LatLng(6.8650, 79.8997);
        LatLng kandy = new LatLng(7.2906, 80.6337);

        mMap.addMarker(new MarkerOptions().position(colombo).title("Colombo City Vet Clinic"));
        mMap.addMarker(new MarkerOptions().position(nugegoda).title("Nugegoda Public Vet"));
        mMap.addMarker(new MarkerOptions().position(kandy).title("Kandy Animal Hospital"));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(colombo, 12f));
    }

    private void checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
        }
    }

    private void enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {
            if (mMap != null) {
                mMap.setMyLocationEnabled(true);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
                Toast.makeText(this, "Location permission granted.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Location permission is required to show your position.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.navigation_maps);
        }
    }
}