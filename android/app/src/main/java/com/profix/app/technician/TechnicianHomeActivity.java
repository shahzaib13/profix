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
import com.profix.app.Constants;
import com.profix.app.R;
import com.profix.app.SplashActivity;
import com.profix.app.TempDatabase;
import com.profix.app.adapter.BookingAdapter;
import com.profix.app.model.Booking;
import com.profix.app.model.Technician;
import com.profix.app.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The technician's main screen: rating, jobs done and rate at the top,
 * then booking requests in three groups: New (pending), Active (accepted or in progress), Done.
 */
public class TechnicianHomeActivity extends AppCompatActivity {

    private final BookingAdapter adapter = new BookingAdapter(true);
    private List<Booking> allBookings = new ArrayList<>();
    private ChipGroup tabs;
    private Chip newChip, activeChip, doneChip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician_home);

        User user = TempDatabase.currentUser;
        TextView greeting = findViewById(R.id.text_greeting);
        greeting.setText(getString(R.string.greeting, user.name));
        TextView avatar = findViewById(R.id.text_avatar);
        avatar.setText(user.name.substring(0, 1));
        avatar.setOnClickListener(this::showMenu);

        RecyclerView list = findViewById(R.id.list_bookings);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        tabs = findViewById(R.id.group_tabs);
        newChip = findViewById(R.id.chip_new);
        activeChip = findViewById(R.id.chip_active);
        doneChip = findViewById(R.id.chip_done);
        tabs.setOnCheckedStateChangeListener((group, checkedIds) -> showList());

        ((TextView) findViewById(R.id.text_empty_title)).setText(R.string.no_requests);
        ((TextView) findViewById(R.id.text_empty_hint)).setText(R.string.no_requests_hint);
    }

    // Runs every time the screen comes back, so changes made on the booking screen show here.
    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        String myId = TempDatabase.currentUser.id;
        // TODO Firebase: listen to bookings where technicianId == myId, and read technicians/{myId}
        allBookings = TempDatabase.bookingsOfTechnician(myId);
        showStats(TempDatabase.technician(myId));
        showList();
    }

    private void showStats(Technician t) {
        int jobsDone = 0;
        for (Booking b : allBookings) {
            if (Constants.COMPLETED.equals(b.status)) jobsDone++;
        }
        String rating = t.reviewCount == 0 ? getString(R.string.new_technician)
                : String.format(Locale.US, "%.1f", t.averageRating());

        setStat(R.id.stat_rating, rating, R.string.rating);
        setStat(R.id.stat_jobs, String.valueOf(jobsDone), R.string.jobs_done);
        setStat(R.id.stat_rate, getString(R.string.price, t.rate), R.string.your_rate_short);

        TextView ratingValue = findViewById(R.id.stat_rating).findViewById(R.id.text_value);
        ratingValue.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_star_gold, 0, 0, 0);
    }

    private void setStat(int statId, String value, int label) {
        View stat = findViewById(statId);
        ((TextView) stat.findViewById(R.id.text_value)).setText(value);
        ((TextView) stat.findViewById(R.id.text_label)).setText(label);
    }

    // Shows the bookings of the chosen tab, and the count on each tab.
    private void showList() {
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

        int tab = tabs.getCheckedChipId();
        List<Booking> shown = tab == R.id.chip_active ? active : tab == R.id.chip_done ? done : newOnes;
        adapter.setBookings(shown);
        findViewById(R.id.view_empty).setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // Small menu under the avatar: Edit profile and Log out
    private void showMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, R.string.edit_profile);
        menu.getMenu().add(0, 2, 1, R.string.log_out);
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                startActivity(new Intent(this, EditProfileActivity.class));
            } else {
                SplashActivity.logout(this);
            }
            return true;
        });
        menu.show();
    }
}
