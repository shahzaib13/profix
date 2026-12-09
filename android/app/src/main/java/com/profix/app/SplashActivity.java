package com.profix.app;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * First screen of the app: shows the logo for a moment, then opens Login or the user's home screen.
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Wait 0.8 seconds so the logo is seen, then decide where to go
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Firebase remembers who logged in last time
            FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
            if (firebaseUser == null) {
                Session.openLogin(this);
            } else {
                Session.loadUserAndOpenHome(this, firebaseUser.getUid(), () -> Session.openLogin(this));
            }
        }, 800);
    }
}
