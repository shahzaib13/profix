package com.profix.app;

import android.app.Activity;
import android.content.Intent;

import com.profix.app.model.User;

/**
 * Remembers the logged-in user's profile (name, phone, role) while the app is open.
 * It is filled by the Splash screen, Login and Register.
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
        Intent intent = new Intent(activity, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
        return true;
    }
}
