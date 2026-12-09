package com.profix.app.customer;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.firestore.FirebaseFirestore;
import com.profix.app.Constants;
import com.profix.app.R;
import com.profix.app.Session;
import com.profix.app.adapter.BookingAdapter;
import com.profix.app.model.Booking;

import java.util.Collections;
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
        if (Session.isMissing(this)) return;

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView list = findViewById(R.id.list_bookings);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        TextView emptyTitle = findViewById(R.id.text_empty_title);
        TextView emptyHint = findViewById(R.id.text_empty_hint);
        emptyTitle.setText(R.string.no_bookings);
        emptyHint.setText(R.string.no_bookings_hint);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (Session.user == null) return;

        // Live list of my bookings: updates by itself when a technician changes a status
        FirebaseFirestore.getInstance().collection(Constants.BOOKINGS)
                .whereEqualTo("customerId", Session.user.id)
                .addSnapshotListener(this, (snapshot, error) -> {
                    if (snapshot == null) return;
                    findViewById(R.id.progress).setVisibility(View.GONE);
                    List<Booking> bookings = snapshot.toObjects(Booking.class);
                    Collections.sort(bookings, (a, b) -> Long.compare(b.createdAt, a.createdAt)); // newest first
                    adapter.setBookings(bookings);
                    // No bookings yet: show the "No bookings" message
                    findViewById(R.id.view_empty).setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }
}
