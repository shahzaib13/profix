package com.profix.app.technician;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.FirebaseFirestore;
import com.profix.app.Constants;
import com.profix.app.Helper;
import com.profix.app.R;
import com.profix.app.Session;
import com.profix.app.adapter.BookingAdapter;
import com.profix.app.model.Booking;
import com.profix.app.model.Technician;
import com.profix.app.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The technician's main screen: rating, jobs done and rate at the top,
 * then booking requests in three groups: New (pending), Active (accepted or in progress), Done.
 */
public class TechnicianHomeActivity extends AppCompatActivity {

    private final BookingAdapter adapter = new BookingAdapter(true);
    private List<Booking> allBookings = new ArrayList<>();
    private ChipGroup tabs;
    private Chip newChip, activeChip, doneChip;
    private Technician technician;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician_home);
        if (Session.isMissing(this)) return;

        User user = Session.user;
        TextView greeting = findViewById(R.id.text_greeting);
        greeting.setText(getString(R.string.greeting, user.name));
        TextView avatar = findViewById(R.id.text_avatar);
        avatar.setText(user.name.substring(0, 1));
        avatar.setOnClickListener(v -> showMenu(v));

        RecyclerView list = findViewById(R.id.list_bookings);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        tabs = findViewById(R.id.group_tabs);
        newChip = findViewById(R.id.chip_new);
        activeChip = findViewById(R.id.chip_active);
        doneChip = findViewById(R.id.chip_done);
        tabs.setOnCheckedStateChangeListener((group, checkedIds) -> showList());

        TextView emptyTitle = findViewById(R.id.text_empty_title);
        TextView emptyHint = findViewById(R.id.text_empty_hint);
        emptyTitle.setText(R.string.no_requests);
        emptyHint.setText(R.string.no_requests_hint);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (Session.user == null) return;
        String myId = Session.user.id;
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Live: my profile (for the rating and rate at the top)
        db.collection(Constants.TECHNICIANS).document(myId)
                .addSnapshotListener(this, (doc, error) -> {
                    if (doc == null || !doc.exists()) return;
                    technician = doc.toObject(Technician.class);
                    showStats();
                });

        // Live: bookings sent to me. A new request appears here by itself.
        db.collection(Constants.BOOKINGS).whereEqualTo("technicianId", myId)
                .addSnapshotListener(this, (snapshot, error) -> {
                    if (snapshot == null) return;
                    findViewById(R.id.progress).setVisibility(View.GONE);
                    allBookings = snapshot.toObjects(Booking.class);
                    Collections.sort(allBookings, (a, b) -> Long.compare(b.createdAt, a.createdAt)); // newest first
                    showStats();
                    showList();
                });
    }

    // The three boxes at the top: rating, jobs done, rate
    private void showStats() {
        if (technician == null) return;

        int jobsDone = 0;
        for (Booking b : allBookings) {
            if (Constants.COMPLETED.equals(b.status)) {
                jobsDone++;
            }
        }

        Helper.setStat(findViewById(R.id.stat_rating), Helper.ratingText(this, technician), getString(R.string.rating));
        Helper.setStat(findViewById(R.id.stat_jobs), String.valueOf(jobsDone), getString(R.string.jobs_done));
        Helper.setStat(findViewById(R.id.stat_rate), getString(R.string.price, technician.rate), getString(R.string.your_rate_short));

        // A gold star in front of the rating
        TextView ratingValue = findViewById(R.id.stat_rating).findViewById(R.id.text_value);
        ratingValue.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_star_gold, 0, 0, 0);
    }

    // Shows the bookings of the chosen tab, and the count on each tab.
    private void showList() {
        // Put every booking in one of the three groups
        List<Booking> newOnes = new ArrayList<>();
        List<Booking> active = new ArrayList<>();
        List<Booking> done = new ArrayList<>();
        for (Booking b : allBookings) {
            if (Constants.PENDING.equals(b.status)) {
                newOnes.add(b);
            } else if (Constants.ACCEPTED.equals(b.status) || Constants.IN_PROGRESS.equals(b.status)) {
                active.add(b);
            } else {
                done.add(b);
            }
        }
        newChip.setText(getString(R.string.tab_with_count, getString(R.string.tab_new), newOnes.size()));
        activeChip.setText(getString(R.string.tab_with_count, getString(R.string.tab_active), active.size()));
        doneChip.setText(getString(R.string.tab_with_count, getString(R.string.tab_done), done.size()));

        // Show the group of the chosen tab
        List<Booking> shown;
        int tab = tabs.getCheckedChipId();
        if (tab == R.id.chip_active) {
            shown = active;
        } else if (tab == R.id.chip_done) {
            shown = done;
        } else {
            shown = newOnes;
        }
        adapter.setBookings(shown);
        findViewById(R.id.view_empty).setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // Small menu under the avatar: Edit profile and Log out
    private void showMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, R.string.edit_profile); // item id 1
        menu.getMenu().add(0, 2, 1, R.string.log_out);      // item id 2
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                startActivity(new Intent(this, EditProfileActivity.class));
            } else {
                Session.logout(this);
            }
            return true;
        });
        menu.show();
    }
}
