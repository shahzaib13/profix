package com.profix.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.profix.app.auth.LoginActivity;
import com.profix.app.customer.CustomerHomeActivity;
import com.profix.app.model.User;
import com.profix.app.technician.EditProfileActivity;
import com.profix.app.technician.TechnicianHomeActivity;

/**
 * First screen of the app: shows the logo for a moment, then opens Login or the user's home screen.
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // TODO Firebase: FirebaseAuth.getInstance().getCurrentUser(), then read users/{uid}
            User user = TempDatabase.currentUser;
            if (user == null) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            } else {
                openHome(this, user);
            }
        }, 1200);
    }

    /**
     * Opens the right home screen for this user and closes all screens behind it,
     * so the back button does not go back to Login.
     * A technician who has not filled in their profile goes to Edit Profile first.
     */
    public static void openHome(Activity from, User user) {
        Intent intent;
        if (Constants.ROLE_CUSTOMER.equals(user.role)) {
            intent = new Intent(from, CustomerHomeActivity.class);
        } else if (TempDatabase.technician(user.id) == null) {
            intent = new Intent(from, EditProfileActivity.class);
            intent.putExtra(EditProfileActivity.EXTRA_FIRST_TIME, true);
        } else {
            intent = new Intent(from, TechnicianHomeActivity.class);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(intent);
    }

    // Logs out and goes back to Login, closing every other screen.
    public static void logout(Activity from) {
        TempDatabase.logout(); // TODO Firebase: FirebaseAuth.getInstance().signOut()
        Intent intent = new Intent(from, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(intent);
    }
}
