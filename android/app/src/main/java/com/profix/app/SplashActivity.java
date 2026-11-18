package com.profix.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.profix.app.customer.CustomerHomeActivity;

/**
 * First screen of the app: shows the logo for a moment, then opens the home screen.
 * Phase 2: it will check who is logged in and open Login, Customer Home or Technician Home.
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(this, CustomerHomeActivity.class));
            finish();
        }, 1200);
    }
}
