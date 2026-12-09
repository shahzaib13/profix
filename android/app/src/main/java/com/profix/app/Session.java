package com.profix.app;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.profix.app.auth.LoginActivity;
import com.profix.app.customer.CustomerHomeActivity;
import com.profix.app.model.User;
import com.profix.app.technician.EditProfileActivity;
import com.profix.app.technician.TechnicianHomeActivity;

/**
 * Everything about the logged-in user:
 * - user: their profile (name, phone, role) while the app is open
 * - loadUserAndOpenHome(), openHome(), logout(): used by Splash, Login, Register and the home screens
 */
public class Session {

    public static User user;

    /**
     * Android can close the app in the background and later reopen a screen directly.
     * Then the profile is gone, so we start again from the Splash screen, which loads it.
     * Use at the top of onCreate:  if (Session.isMissing(this)) return;
     */
    public static boolean isMissing(Activity activity) {
        if (user != null) {
            return false;
        }
        startFresh(activity, new Intent(activity, SplashActivity.class));
        activity.finish();
        return true;
    }

    /**
     * Reads users/{uid} from Firestore, keeps it in Session.user and opens the right home screen.
     * onFailure runs when the profile cannot be read (for example no internet).
     */
    public static void loadUserAndOpenHome(Activity from, String uid, Runnable onFailure) {
        FirebaseFirestore.getInstance().collection(Constants.USERS).document(uid).get()
                .addOnSuccessListener(doc -> {
                    User loaded = doc.toObject(User.class);
                    if (loaded == null) {
                        // Logged in, but the profile was never saved (register stopped half-way)
                        Toast.makeText(from, R.string.error_no_profile, Toast.LENGTH_LONG).show();
                        logout(from);
                        return;
                    }
                    user = loaded;
                    openHome(from, loaded);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(from, R.string.error_network, Toast.LENGTH_LONG).show();
                    onFailure.run();
                });
    }

    /**
     * Opens the right home screen for this user.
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

    // Logs out and goes back to Login.
    public static void logout(Activity from) {
        FirebaseAuth.getInstance().signOut();
        user = null;
        openLogin(from);
    }

    public static void openLogin(Activity from) {
        startFresh(from, new Intent(from, LoginActivity.class));
    }

    // Opens a screen and closes all screens behind it, so the back button cannot go back to them.
    public static void startFresh(Activity from, Intent intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(intent);
    }
}
