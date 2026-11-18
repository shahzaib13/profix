package com.profix.app;

import com.profix.app.model.Booking;
import com.profix.app.model.Technician;

import java.util.ArrayList;
import java.util.List;

/**
 * TEMPORARY: example data so the screens can be designed before Firebase is connected.
 * Delete this file in Phase 3, when the lists come from Firestore.
 */
public class SampleData {

    public static final String CUSTOMER_NAME = "Ali Raza";
    public static final boolean VIEW_AS_TECHNICIAN = false;

    public static List<Technician> technicians(String category) {
        List<Technician> list = new ArrayList<>();
        list.add(technician("Usman Khan", category, 800, "per visit", 6, "Farid Town", 4.8, 23,
                "Fixes leaks, blocked drains and geysers. Brings his own tools and gives a price before starting."));
        list.add(technician("Bilal Ahmed", category, 600, "per visit", 3, "Jahaz Ground", 4.5, 11,
                "Quick and careful. Available in the evening and on Sundays."));
        list.add(technician("Kashif Mehmood", category, 1200, "per visit", 12, "Model Town", 4.9, 41,
                "Twelve years of experience with homes and small shops in Sahiwal."));
        list.add(technician("Hamza Iqbal", category, 500, "per hour", 1, "Fateh Sher Colony", 0, 0,
                "New on ProFix. Fair rates and neat work."));
        list.add(technician("Naveed Akhtar", category, 700, "per visit", 8, "Civil Lines", 3.6, 9,
                "Experienced with older houses and wiring."));
        return list;
    }

    public static Booking currentBooking() {
        Booking b = new Booking();
        b.id = "sample";
        b.customerName = CUSTOMER_NAME;
        b.customerPhone = "03001234567";
        b.technicianName = "Usman Khan";
        b.technicianPhone = "03127654321";
        b.category = Constants.AC_REPAIR;
        b.problem = "Split AC in the bedroom is not cooling and makes a loud noise when it starts.";
        b.address = "House 14, Street 3, Farid Town, Sahiwal";
        b.date = "Thu, 20 Nov";
        b.time = "10:00 AM";
        b.status = Constants.ACCEPTED;
        b.createdAt = System.currentTimeMillis() - 3 * 60 * 60 * 1000;
        return b;
    }

    private static Technician technician(String name, String category, int rate, String rateType,
                                         int years, String area, double average, int reviews, String about) {
        Technician t = new Technician();
        t.id = name;
        t.name = name;
        t.category = category;
        t.rate = rate;
        t.rateType = rateType;
        t.experienceYears = years;
        t.area = area;
        t.ratingTotal = average * reviews;
        t.reviewCount = reviews;
        t.about = about;
        return t;
    }
}
