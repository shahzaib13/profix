package com.profix.app.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.profix.app.Constants;
import com.profix.app.Helper;
import com.profix.app.R;
import com.profix.app.Session;
import com.profix.app.booking.BookingDetailActivity;
import com.profix.app.model.Booking;
import com.profix.app.model.User;

/**
 * The customer's main screen: current booking, the three services and My bookings.
 */
public class CustomerHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_home);
        if (Session.isMissing(this)) return;

        User user = Session.user;
        TextView greeting = findViewById(R.id.text_greeting);
        greeting.setText(getString(R.string.greeting, user.name));
        TextView avatar = findViewById(R.id.text_avatar);
        avatar.setText(user.name.substring(0, 1));
        avatar.setOnClickListener(v -> showMenu(v));

        // The three services and My bookings
        setUpRow(R.id.card_plumbing, R.drawable.ic_plumbing_filled, R.string.plumbing, R.string.plumbing_hint);
        setUpRow(R.id.card_ac, R.drawable.ic_ac_unit_filled, R.string.ac_repair, R.string.ac_repair_hint);
        setUpRow(R.id.card_electrical, R.drawable.ic_electrical_services_filled, R.string.electrical, R.string.electrical_hint);
        setUpRow(R.id.card_my_bookings, R.drawable.ic_receipt_long_filled, R.string.my_bookings, R.string.my_bookings_hint);

        findViewById(R.id.card_plumbing).setOnClickListener(v -> openTechnicians(Constants.PLUMBING));
        findViewById(R.id.card_ac).setOnClickListener(v -> openTechnicians(Constants.AC_REPAIR));
        findViewById(R.id.card_electrical).setOnClickListener(v -> openTechnicians(Constants.ELECTRICAL));
        findViewById(R.id.card_my_bookings).setOnClickListener(v -> startActivity(new Intent(this, MyBookingsActivity.class)));

        findViewById(R.id.card_current_booking).setVisibility(View.GONE);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (Session.user == null) return;

        // Live: runs now and again whenever one of my bookings changes (e.g. the technician accepts).
        // Passing "this" stops listening automatically when the screen is hidden.
        FirebaseFirestore.getInstance().collection(Constants.BOOKINGS)
                .whereEqualTo("customerId", Session.user.id)
                .addSnapshotListener(this, (snapshot, error) -> {
                    if (snapshot == null) return;
                    // Find the newest booking that is not finished yet
                    Booking current = null;
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Booking b = doc.toObject(Booking.class);
                        boolean active = Constants.PENDING.equals(b.status)
                                || Constants.ACCEPTED.equals(b.status)
                                || Constants.IN_PROGRESS.equals(b.status);
                        if (active && (current == null || b.createdAt > current.createdAt)) {
                            current = b;
                        }
                    }
                    showCurrentBooking(current);
                });
    }

    // Fills one row (icon, title and hint) of the home screen.
    private void setUpRow(int rowId, int icon, int title, int hint) {
        View row = findViewById(rowId);
        ImageView iconView = row.findViewById(R.id.image_icon);
        TextView titleText = row.findViewById(R.id.text_title);
        TextView hintText = row.findViewById(R.id.text_hint);
        iconView.setImageResource(icon);
        titleText.setText(title);
        hintText.setText(hint);
    }

    private void openTechnicians(String category) {
        Intent intent = new Intent(this, TechnicianListActivity.class);
        intent.putExtra(Constants.EXTRA_CATEGORY, category);
        startActivity(intent);
    }

    // The blue card at the top with the booking that is still going on
    private void showCurrentBooking(Booking booking) {
        View card = findViewById(R.id.card_current_booking);
        if (booking == null) {
            card.setVisibility(View.GONE);
            return;
        }
        card.setVisibility(View.VISIBLE);
        ImageView icon = findViewById(R.id.image_booking_icon);
        icon.setImageResource(Helper.categoryIcon(booking.category));
        TextView title = findViewById(R.id.text_booking_title);
        title.setText(getString(R.string.booking_with, booking.category, booking.technicianName));
        TextView time = findViewById(R.id.text_booking_time);
        time.setText(getString(R.string.date_time_value, booking.date, booking.time));
        TextView status = findViewById(R.id.text_booking_status);
        Helper.showStatus(status, booking.status);

        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingDetailActivity.class);
            intent.putExtra(Constants.EXTRA_BOOKING_ID, booking.id);
            startActivity(intent);
        });
    }

    // Small menu under the avatar with Log out
    private void showMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(R.string.log_out);
        menu.setOnMenuItemClickListener(item -> {
            Session.logout(this);
            return true;
        });
        menu.show();
    }
}
