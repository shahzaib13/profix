package com.profix.app.model;

/**
 * A ProFix account (customer or technician). Saved in Firestore as users/{id}.
 * The password is not here: login is handled by Firebase Authentication.
 */
public class User {

    public String id;
    public String name;
    public String phone;
    public String email;
    public String role;            // Constants.ROLE_CUSTOMER or ROLE_TECHNICIAN

    public User() {
    }
}
