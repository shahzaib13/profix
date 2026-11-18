package com.profix.app;

/**
 * Fixed values used in many places, so they are written only once.
 */
public class Constants {

    // Firestore collection names
    public static final String USERS = "users";
    public static final String TECHNICIANS = "technicians";
    public static final String BOOKINGS = "bookings";
    public static final String REVIEWS = "reviews";

    // User roles
    public static final String ROLE_CUSTOMER = "customer";
    public static final String ROLE_TECHNICIAN = "technician";

    // Service categories (the three services on the slides)
    public static final String PLUMBING = "Plumbing";
    public static final String AC_REPAIR = "AC Repair";
    public static final String ELECTRICAL = "Electrical";

    // Booking status, in the order a job moves through them
    public static final String PENDING = "PENDING";
    public static final String ACCEPTED = "ACCEPTED";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String COMPLETED = "COMPLETED";
    public static final String REJECTED = "REJECTED";

    // Keys for passing data from one screen to the next (Intent extras)
    public static final String EXTRA_CATEGORY = "category";
    public static final String EXTRA_TECHNICIAN_ID = "technician_id";
    public static final String EXTRA_BOOKING_ID = "booking_id";
}
