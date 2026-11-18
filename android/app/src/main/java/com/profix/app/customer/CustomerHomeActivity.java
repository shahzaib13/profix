package com.profix.app.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.profix.app.Constants;
import com.profix.app.R;
import com.profix.app.SplashActivity;
import com.profix.app.TempDatabase;
import com.profix.app.booking.BookingDetailActivity;
import com.profix.app.booking.StatusChip;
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

        User user = TempDatabase.currentUser;
        TextView greeting = findViewById(R.id.text_greeting);
        greeting.setText(getString(R.string.greeting, user.name));
        TextView avatar = findViewById(R.id.text_avatar);
        avatar.setText(user.name.substring(0, 1));
        avatar.setOnClickListener(this::showMenu);

        // The three services and My bookings
        setUpRow(R.id.card_plumbing, R.drawable.ic_plumbing_filled, R.string.plumbing, R.string.plumbing_hint);
        setUpRow(R.id.card_ac, R.drawable.ic_ac_unit_filled, R.string.ac_repair, R.string.ac_repair_hint);
        setUpRow(R.id.card_electrical, R.drawable.ic_electrical_services_filled, R.string.electrical, R.string.electrical_hint);
        setUpRow(R.id.card_my_bookings, R.drawable.ic_receipt_long_filled, R.string.my_bookings, R.string.my_bookings_hint);

        findViewById(R.id.card_plumbing).setOnClickListener(v -> openTechnicians(Constants.PLUMBING));
        findViewById(R.id.card_ac).setOnClickListener(v -> openTechnicians(Constants.AC_REPAIR));
        findViewById(R.id.card_electrical).setOnClickListener(v -> openTechnicians(Constants.ELECTRICAL));
        findViewById(R.id.card_my_bookings).setOnClickListener(v -> startActivity(new Intent(this, MyBookingsActivity.class)));
    }

    // Runs every time the screen comes back, so the banner shows the latest status
    @Override
    protected void onResume() {
        super.onResume();
        showCurrentBooking(findCurrentBooking());
    }

    // The newest booking that is not finished yet, or null
    private Booking findCurrentBooking() {
        // TODO Firebase: listen to bookings where customerId == my id
        for (Booking b : TempDatabase.bookingsOfCustomer(TempDatabase.currentUser.id)) {
            if (Constants.PENDING.equals(b.status) || Constants.ACCEPTED.equals(b.status)
                    || Constants.IN_PROGRESS.equals(b.status)) {
                return b;
            }
        }
        return null;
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
        card.setVisibility(View.VISIBLE);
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

    // Small menu under the avatar with Log out
    private void showMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(R.string.log_out);
        menu.setOnMenuItemClickListener(item -> {
            SplashActivity.logout(this);
            return true;
        });
        menu.show();
    }
}
