package com.profix.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * First screen of the app: shows the logo.
 * Later (Phase 2) it checks who is logged in and opens the right home screen.
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
    }
}
