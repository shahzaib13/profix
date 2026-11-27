package com.profix.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.profix.app.auth.LoginActivity;
import com.profix.app.customer.CustomerHomeActivity;
import com.profix.app.model.User;
import com.profix.app.technician.EditProfileActivity;
import com.profix.app.technician.TechnicianHomeActivity;

/**
 * First screen of the app: shows the logo, then opens Login or the user's home screen.
 * Also has the shared helpers loadUserAndOpenHome(), openHome() and logout().
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Firebase remembers who logged in last time
            FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
            if (firebaseUser == null) {
                openLogin(this);
            } else {
                loadUserAndOpenHome(this, firebaseUser.getUid(), () -> openLogin(this));
            }
        }, 800);
    }

    /**
     * Reads users/{uid} from Firestore, keeps it in Session and opens the right home screen.
     * onFailure runs when the profile cannot be read (for example no internet).
     */
    public static void loadUserAndOpenHome(Activity from, String uid, Runnable onFailure) {
        FirebaseFirestore.getInstance().collection(Constants.USERS).document(uid).get()
                .addOnSuccessListener(doc -> {
                    User user = doc.toObject(User.class);
                    if (user == null) {
                        // Logged in, but the profile was never saved (register stopped half-way)
                        Toast.makeText(from, R.string.error_no_profile, Toast.LENGTH_LONG).show();
                        logout(from);
                        return;
                    }
                    Session.user = user;
                    openHome(from, user);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(from, R.string.error_network, Toast.LENGTH_LONG).show();
                    onFailure.run();
                });
    }

    /**
     * Opens the right home screen for this user and closes all screens behind it,
     * so the back button does not go back to Login.
     * A technician who has not filled in their profile goes to Edit Profile first.
     */
    public static void openHome(Activity from, User user) {
        if (Constants.ROLE_CUSTOMER.equals(user.role)) {
            startFresh(from, new Intent(from, CustomerHomeActivity.class));
            return;
        }
        // Technician: does technicians/{uid} exist yet?
        FirebaseFirestore.getInstance().collection(Constants.TECHNICIANS).document(user.id).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        startFresh(from, new Intent(from, TechnicianHomeActivity.class));
                    } else {
                        Intent intent = new Intent(from, EditProfileActivity.class);
                        intent.putExtra(EditProfileActivity.EXTRA_FIRST_TIME, true);
                        startFresh(from, intent);
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(from, R.string.error_network, Toast.LENGTH_LONG).show());
    }

    // Logs out and goes back to Login, closing every other screen.
    public static void logout(Activity from) {
        FirebaseAuth.getInstance().signOut();
        Session.user = null;
        openLogin(from);
    }

    private static void openLogin(Activity from) {
        startFresh(from, new Intent(from, LoginActivity.class));
    }

    // Starts a screen and removes all screens behind it
    private static void startFresh(Activity from, Intent intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(intent);
    }
}
