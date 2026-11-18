package com.profix.app;

import com.profix.app.model.Booking;
import com.profix.app.model.Review;
import com.profix.app.model.Technician;
import com.profix.app.model.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * TEMPORARY database that keeps everything in the phone's memory, so every screen works
 * before Firebase is connected. Everything is lost when the app is closed.
 *
 * When Firebase is added, each method here is replaced by a Firebase call
 * (Firebase Authentication for login, Firestore for the lists), and this file is deleted.
 *
 * Demo accounts (password 123456 for all):
 *   customer   ali@profix.pk
 *   technician usman@profix.pk (Plumbing), kashif@profix.pk (AC), asif@profix.pk (Electrical)
 */
public class TempDatabase {

    private static final long HOUR = 60 * 60 * 1000L;
    private static final long DAY = 24 * HOUR;

    private static final List<User> users = new ArrayList<>();
    private static final Map<String, String> passwords = new HashMap<>(); // email -> password
    private static final List<Technician> technicians = new ArrayList<>();
    private static final List<Booking> bookings = new ArrayList<>();
    private static final List<Review> reviews = new ArrayList<>();

    // The user who is logged in, or null
    public static User currentUser;

    static {
        addDemoData();
    }

    // ---------- Accounts ----------

    // Returns the user when email and password match, otherwise null.
    public static User login(String email, String password) {
        if (!password.equals(passwords.get(email.toLowerCase()))) {
            return null;
        }
        for (User u : users) {
            if (u.email.equalsIgnoreCase(email)) {
                currentUser = u;
                return u;
            }
        }
        return null;
    }

    public static boolean emailTaken(String email) {
        return passwords.containsKey(email.toLowerCase());
    }

    public static User register(String name, String phone, String email, String password, String role) {
        User u = new User();
        u.id = newId();
        u.name = name;
        u.phone = phone;
        u.email = email.toLowerCase();
        u.role = role;
        users.add(u);
        passwords.put(u.email, password);
        currentUser = u;
        return u;
    }

    public static void logout() {
        currentUser = null;
    }

    // ---------- Technicians ----------

    public static List<Technician> techniciansIn(String category) {
        List<Technician> list = new ArrayList<>();
        for (Technician t : technicians) {
            if (t.category.equals(category)) {
                list.add(t);
            }
        }
        return list;
    }

    // Returns the technician's profile, or null if they have not filled it in yet.
    public static Technician technician(String id) {
        for (Technician t : technicians) {
            if (t.id.equals(id)) {
                return t;
            }
        }
        return null;
    }

    public static void saveTechnician(Technician t) {
        Technician old = technician(t.id);
        if (old != null) {
            technicians.remove(old);
        }
        technicians.add(t);
    }

    // ---------- Bookings ----------

    public static void addBooking(Booking b) {
        b.id = newId();
        b.createdAt = System.currentTimeMillis();
        b.status = Constants.PENDING;
        bookings.add(b);
    }

    public static Booking booking(String id) {
        for (Booking b : bookings) {
            if (b.id.equals(id)) {
                return b;
            }
        }
        return null;
    }

    // Newest first
    public static List<Booking> bookingsOfCustomer(String customerId) {
        List<Booking> list = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.customerId.equals(customerId)) {
                list.add(b);
            }
        }
        Collections.sort(list, (a, b) -> Long.compare(b.createdAt, a.createdAt));
        return list;
    }

    // Newest first
    public static List<Booking> bookingsOfTechnician(String technicianId) {
        List<Booking> list = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.technicianId.equals(technicianId)) {
                list.add(b);
            }
        }
        Collections.sort(list, (a, b) -> Long.compare(b.createdAt, a.createdAt));
        return list;
    }

    public static void setStatus(String bookingId, String status) {
        booking(bookingId).status = status;
    }

    // ---------- Reviews ----------

    // Newest first
    public static List<Review> reviewsOf(String technicianId) {
        List<Review> list = new ArrayList<>();
        for (Review r : reviews) {
            if (r.technicianId.equals(technicianId)) {
                list.add(r);
            }
        }
        Collections.sort(list, (a, b) -> Long.compare(b.createdAt, a.createdAt));
        return list;
    }

    // Saves the review, adds the stars to the technician's average and marks the booking as rated.
    public static void addReview(Review r) {
        r.id = newId();
        r.createdAt = System.currentTimeMillis();
        reviews.add(r);

        Technician t = technician(r.technicianId);
        t.ratingTotal += r.stars;
        t.reviewCount += 1;
        booking(r.bookingId).rated = true;
    }

    private static String newId() {
        return UUID.randomUUID().toString();
    }

    // ---------- Demo data ----------

    private static void addDemoData() {
        User ali = register("Ali Raza", "03001234567", "ali@profix.pk", "123456", Constants.ROLE_CUSTOMER);
        User sara = register("Sara Ahmed", "03214567890", "sara@profix.pk", "123456", Constants.ROLE_CUSTOMER);

        Technician usman = demoTechnician("Usman Khan", "03127654321", "usman@profix.pk", Constants.PLUMBING, 800, "per visit", 6, "Farid Town",
                "Fixes leaks, blocked drains and geysers. Brings his own tools and gives a price before starting.");
        demoTechnician("Bilal Ahmed", "03331122334", "bilal@profix.pk", Constants.PLUMBING, 600, "per visit", 3, "Jahaz Ground",
                "Quick and careful. Available in the evening and on Sundays.");
        demoTechnician("Hamza Iqbal", "03451239876", "hamza@profix.pk", Constants.PLUMBING, 500, "per hour", 1, "Fateh Sher Colony",
                "New on ProFix. Fair rates and neat work.");
        Technician kashif = demoTechnician("Kashif Mehmood", "03019988776", "kashif@profix.pk", Constants.AC_REPAIR, 1500, "per visit", 12, "Model Town",
                "Split and inverter AC service, gas refill and installation. Twelve years with homes and shops in Sahiwal.");
        demoTechnician("Naveed Akhtar", "03124455667", "naveed@profix.pk", Constants.AC_REPAIR, 1200, "per visit", 8, "Civil Lines",
                "AC cleaning and cooling problems. Explains the fault before fixing it.");
        demoTechnician("Imran Shah", "03067788990", "imran@profix.pk", Constants.AC_REPAIR, 900, "per visit", 4, "Ghalla Mandi",
                "Seasonal servicing and deep cleaning at a fair price.");
        Technician asif = demoTechnician("Asif Ali", "03215566778", "asif@profix.pk", Constants.ELECTRICAL, 700, "per visit", 9, "Farid Town",
                "Wiring, breakers, UPS installation and short-circuit repair.");
        demoTechnician("Waqas Javed", "03336677889", "waqas@profix.pk", Constants.ELECTRICAL, 400, "per hour", 2, "Jahaz Ground",
                "Fans, lights, switches and sockets. Same-day visits.");
        demoTechnician("Farhan Saeed", "03458899001", "farhan@profix.pk", Constants.ELECTRICAL, 1000, "per visit", 15, "Model Town",
                "House re-wiring and full electrical checks for older homes.");

        // Finished and rated jobs, so the technicians have reviews
        demoReview(usman, ali, 5, "Fixed the kitchen leak in half an hour. Very neat work.", 20);
        demoReview(usman, sara, 5, "Came on time and the price was what he said.", 12);
        demoReview(usman, sara, 4, "Good work, but came a bit late.", 5);
        demoReview(kashif, ali, 5, "AC is cooling like new after the service.", 30);
        demoReview(kashif, sara, 5, "Very experienced. Found the gas leak quickly.", 9);
        demoReview(asif, ali, 4, "Changed the breaker and checked all the wiring.", 15);
        demoReview(asif, sara, 5, "Polite and careful. Installed our UPS properly.", 3);
        demoReview(technicians.get(1), ali, 4, "Cleared the blocked drain. Fair price.", 8);
        demoReview(technicians.get(4), sara, 3, "Work was fine but took longer than expected.", 6);
        demoReview(technicians.get(6), ali, 5, "Great service, will call again.", 2);

        // Ali's current booking (accepted) and a new request from Sara for Kashif
        demoBooking(ali, kashif, "Split AC in the bedroom is not cooling and makes a loud noise when it starts.",
                "House 14, Street 3, Farid Town, Sahiwal", "Thu, 20 Nov", "10:00 AM", Constants.ACCEPTED, 3 * HOUR);
        demoBooking(sara, kashif, "Need a full service of two split ACs before guests arrive.",
                "House 7, Block B, Model Town, Sahiwal", "Fri, 21 Nov", "3:00 PM", Constants.PENDING, HOUR);

        currentUser = null;
    }

    private static Technician demoTechnician(String name, String phone, String email, String category, int rate,
                                             String rateType, int years, String area, String about) {
        User u = register(name, phone, email, "123456", Constants.ROLE_TECHNICIAN);
        Technician t = new Technician();
        t.id = u.id;
        t.name = name;
        t.phone = phone;
        t.category = category;
        t.rate = rate;
        t.rateType = rateType;
        t.experienceYears = years;
        t.area = area;
        t.about = about;
        technicians.add(t);
        return t;
    }

    private static void demoReview(Technician t, User customer, int stars, String comment, int daysAgo) {
        String date = new SimpleDateFormat("EEE, d MMM", Locale.US).format(new Date(System.currentTimeMillis() - daysAgo * DAY));
        String problem = Constants.PLUMBING.equals(t.category) ? "Kitchen tap is leaking and the drain is slow."
                : Constants.AC_REPAIR.equals(t.category) ? "AC is not cooling properly and needs a service."
                : "Breaker keeps tripping when the iron is switched on.";
        Booking b = demoBooking(customer, t, problem, "House 22, Street 5, Farid Town, Sahiwal", date, "11:00 AM", Constants.COMPLETED, daysAgo * DAY);
        Review r = new Review();
        r.technicianId = t.id;
        r.bookingId = b.id;
        r.customerName = customer.name;
        r.stars = stars;
        r.comment = comment;
        addReview(r);
        r.createdAt = b.createdAt + HOUR;
    }

    private static Booking demoBooking(User customer, Technician t, String problem, String address,
                                       String date, String time, String status, long ago) {
        Booking b = new Booking();
        b.customerId = customer.id;
        b.customerName = customer.name;
        b.customerPhone = customer.phone;
        b.technicianId = t.id;
        b.technicianName = t.name;
        b.technicianPhone = t.phone;
        b.category = t.category;
        b.problem = problem;
        b.address = address;
        b.date = date;
        b.time = time;
        addBooking(b);
        b.status = status;
        b.createdAt = System.currentTimeMillis() - ago;
        return b;
    }
}
