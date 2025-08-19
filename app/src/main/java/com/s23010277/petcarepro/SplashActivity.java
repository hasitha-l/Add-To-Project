package com.s23010277.petcarepro;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AlphaAnimation;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * The first screen shown to the user when the app starts.
 * It displays a logo and branding for a brief period.
 */
public class SplashActivity extends AppCompatActivity {

    // Set the duration of the splash screen in milliseconds (e.g., 2.5 seconds)
    private static final int SPLASH_DURATION = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // --- Professional Animation ---
        // Find the logo in the layout
        ImageView logo = findViewById(R.id.ivLogo);
        // Create a simple fade-in animation
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(1500); // Animation lasts 1.5 seconds
        fadeIn.setFillAfter(true); // The view will stay visible after the animation
        // Start the animation on the logo
        logo.startAnimation(fadeIn);


        // --- Navigation to the next screen ---
        // Use a Handler to delay the navigation
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Create an Intent to navigate to the next screen.
            // OnboardingActivity is the standard first screen for a new user.
            // You can change this to LoginActivity.class to go directly to login.
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);

            // Finish this activity so the user cannot navigate back to it
            finish();
        }, SPLASH_DURATION);
    }
}
