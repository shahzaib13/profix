package com.profix.app.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.profix.app.Constants;
import com.profix.app.R;
import com.profix.app.SampleData;
import com.profix.app.booking.BookingDetailActivity;
import com.profix.app.booking.StatusChip;
import com.profix.app.model.Booking;

/**
 * The customer's main screen: current booking, the three services and My bookings.
 */
public class CustomerHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_home);

        // TODO Phase 2: the name comes from the logged-in user
        String name = SampleData.CUSTOMER_NAME;
        TextView greeting = findViewById(R.id.text_greeting);
        greeting.setText(getString(R.string.greeting, name));
        TextView avatar = findViewById(R.id.text_avatar);
        avatar.setText(name.substring(0, 1));

        // The three services. Tapping one opens the list of its technicians.
        setUpRow(R.id.card_plumbing, R.drawable.ic_plumbing_filled, R.string.plumbing, R.string.plumbing_hint);
        setUpRow(R.id.card_ac, R.drawable.ic_ac_unit_filled, R.string.ac_repair, R.string.ac_repair_hint);
        setUpRow(R.id.card_electrical, R.drawable.ic_electrical_services_filled, R.string.electrical, R.string.electrical_hint);
        setUpRow(R.id.card_my_bookings, R.drawable.ic_receipt_long_filled, R.string.my_bookings, R.string.my_bookings_hint);

        findViewById(R.id.card_plumbing).setOnClickListener(v -> openTechnicians(Constants.PLUMBING));
        findViewById(R.id.card_ac).setOnClickListener(v -> openTechnicians(Constants.AC_REPAIR));
        findViewById(R.id.card_electrical).setOnClickListener(v -> openTechnicians(Constants.ELECTRICAL));
        // TODO Phase 4: My bookings opens MyBookingsActivity

        // TODO Phase 4: the current booking comes from Firestore
        showCurrentBooking(SampleData.currentBooking());
    }

    // Fills one row (icon, title and hint) of the home screen.
    private void setUpRow(int rowId, int icon, int title, int hint) {
        View row = findViewById(rowId);
        ((ImageView) row.findViewById(R.id.image_icon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.text_title)).setText(title);
        ((TextView) row.findViewById(R.id.text_hint)).setText(hint);
    }

    private void openTechnicians(String category) {
        Intent intent = new Intent(this, TechnicianListActivity.class);
        intent.putExtra(Constants.EXTRA_CATEGORY, category);
        startActivity(intent);
    }

    private void showCurrentBooking(Booking booking) {
        View card = findViewById(R.id.card_current_booking);
        if (booking == null) {
            card.setVisibility(View.GONE);
            return;
        }
        ImageView icon = findViewById(R.id.image_booking_icon);
        icon.setImageResource(BookingDetailActivity.categoryIcon(booking.category));
        TextView title = findViewById(R.id.text_booking_title);
        title.setText(getString(R.string.booking_with, booking.category, booking.technicianName));
        TextView time = findViewById(R.id.text_booking_time);
        time.setText(getString(R.string.date_time_value, booking.date, booking.time));
        StatusChip.show(findViewById(R.id.text_booking_status), booking.status);

        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingDetailActivity.class);
            intent.putExtra(Constants.EXTRA_BOOKING_ID, booking.id);
            startActivity(intent);
        });
    }
}
