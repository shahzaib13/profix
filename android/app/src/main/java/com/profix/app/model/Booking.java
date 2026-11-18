package com.profix.app.model;

/**
 * One booking request from a customer to a technician. Saved in Firestore as bookings/{id}.
 * Names and phones are copied in, so each side can see the other's contact details.
 */
public class Booking {

    public String id;
    public String customerId;
    public String customerName;
    public String customerPhone;
    public String technicianId;
    public String technicianName;
    public String technicianPhone;
    public String category;
    public String problem;
    public String address;
    public String date;            // e.g. "Thu, 20 Nov"
    public String time;            // e.g. "10:00 AM"
    public String status;          // Constants.PENDING, ACCEPTED, ...
    public boolean rated;          // true after the customer has given a rating
    public long createdAt;         // time in milliseconds

    public Booking() {
    }
}
