package com.s23010277.petcarepro;

import android.os.Bundle;
import android.text.Html;
import android.view.MenuItem;
import android.widget.TextView;
import android.text.method.ScrollingMovementMethod;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class PrivacyPolicyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy_policy);

        // Set up the toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Privacy Policy");
        }

        // Display the privacy policy text
        TextView tvPrivacyPolicy = findViewById(R.id.tv_privacy_policy);

        // This makes the text view scrollable
        tvPrivacyPolicy.setMovementMethod(new ScrollingMovementMethod());

        // Use Html.fromHtml() to parse the HTML tags in your string resource
        String privacyText = getString(R.string.privacy_policy_text);
        tvPrivacyPolicy.setText(Html.fromHtml(privacyText, Html.FROM_HTML_MODE_LEGACY));
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle the back button in the toolbar
        if (item.getItemId() == android.R.id.home) {
            finish(); // Go back to the previous activity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}