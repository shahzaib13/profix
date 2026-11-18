package com.profix.app.model;

/**
 * A technician's public profile. Saved in Firestore as technicians/{id}.
 * Firestore fills the public fields by name, so it needs the empty constructor.
 */
public class Technician {

    public String id;
    public String name;
    public String phone;
    public String category;        // Constants.PLUMBING, AC_REPAIR or ELECTRICAL
    public int rate;               // in rupees
    public String rateType;        // "per visit" or "per hour"
    public int experienceYears;
    public String area;            // e.g. "Farid Town"
    public String about;
    public double ratingTotal;     // sum of all stars received
    public int reviewCount;

    public Technician() {
    }

    // Average stars, or 0 when there are no reviews yet.
    // (Not called getAverage... so Firestore does not save it as a field.)
    public double averageRating() {
        if (reviewCount == 0) {
            return 0;
        }
        return ratingTotal / reviewCount;
    }
}
