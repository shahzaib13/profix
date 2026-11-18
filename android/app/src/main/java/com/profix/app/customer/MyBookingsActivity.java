package com.profix.app.customer;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.profix.app.R;
import com.profix.app.TempDatabase;
import com.profix.app.adapter.BookingAdapter;
import com.profix.app.model.Booking;

import java.util.List;

/**
 * All bookings of the logged-in customer with their status. Tapping one opens it.
 */
public class MyBookingsActivity extends AppCompatActivity {

    private final BookingAdapter adapter = new BookingAdapter(false);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView list = findViewById(R.id.list_bookings);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        ((TextView) findViewById(R.id.text_empty_title)).setText(R.string.no_bookings);
        ((TextView) findViewById(R.id.text_empty_hint)).setText(R.string.no_bookings_hint);
    }

    // Runs every time the screen comes back, so new statuses show
    @Override
    protected void onResume() {
        super.onResume();
        // TODO Firebase: listen to bookings where customerId == my id
        List<Booking> bookings = TempDatabase.bookingsOfCustomer(TempDatabase.currentUser.id);
        adapter.setBookings(bookings);
        findViewById(R.id.view_empty).setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
