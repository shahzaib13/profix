package com.profix.app.model;

/**
 * A customer's rating of a finished job. Saved in Firestore as reviews/{id}.
 */
public class Review {

    public String id;
    public String technicianId;
    public String bookingId;
    public String customerName;
    public int stars;              // 1 to 5
    public String comment;
    public long createdAt;         // time in milliseconds

    public Review() {
    }
}
