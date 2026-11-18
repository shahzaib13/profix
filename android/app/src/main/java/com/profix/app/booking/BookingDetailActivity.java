package com.profix.app.booking;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.profix.app.Constants;
import com.profix.app.R;
import com.profix.app.SampleData;
import com.profix.app.model.Booking;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * One booking, seen by the customer or by the technician.
 * Shows the status steps, the job details, the other person, and the buttons that fit the status.
 */
public class BookingDetailActivity extends AppCompatActivity {

    private boolean isTechnician;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // TODO Phase 2: the role comes from the logged-in user
        isTechnician = SampleData.VIEW_AS_TECHNICIAN;
        // TODO Phase 4: listen to bookings/{id} in Firestore, so changes show at once
        showBooking(SampleData.currentBooking());
    }

    private void showBooking(Booking booking) {
        ImageView categoryIcon = findViewById(R.id.image_category);
        categoryIcon.setImageResource(categoryIcon(booking.category));
        TextView category = findViewById(R.id.text_category);
        category.setText(booking.category);

        String requested = new SimpleDateFormat("d MMM, h:mm a", Locale.US).format(new Date(booking.createdAt));
        TextView requestedText = findViewById(R.id.text_requested);
        requestedText.setText(getString(R.string.requested_on, requested));
        StatusChip.show(findViewById(R.id.text_status), booking.status);

        // A rejected booking shows a message instead of the steps
        boolean rejected = Constants.REJECTED.equals(booking.status);
        findViewById(R.id.text_rejected).setVisibility(rejected ? View.VISIBLE : View.GONE);
        findViewById(R.id.card_progress).setVisibility(rejected ? View.GONE : View.VISIBLE);
        if (!rejected) {
            showSteps(booking.status);
        }

        setDetailRow(R.id.row_problem, R.drawable.ic_description, R.string.problem, booking.problem);
        setDetailRow(R.id.row_address, R.drawable.ic_location_on, R.string.address, booking.address);
        setDetailRow(R.id.row_date, R.drawable.ic_calendar_today, R.string.date_time,
                getString(R.string.date_time_value, booking.date, booking.time));

        // The customer sees the technician, the technician sees the customer
        String personName = isTechnician ? booking.customerName : booking.technicianName;
        String personPhone = isTechnician ? booking.customerPhone : booking.technicianPhone;
        TextView label = findViewById(R.id.text_person_label);
        label.setText(isTechnician ? R.string.customer : R.string.technician);
        TextView avatar = findViewById(R.id.text_person_avatar);
        avatar.setText(personName.substring(0, 1));
        TextView name = findViewById(R.id.text_person_name);
        name.setText(personName);
        TextView phone = findViewById(R.id.text_person_phone);
        phone.setText(personPhone);
        phone.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + personPhone))));

        showButtons(booking);
    }

    // Marks steps before the current one as done, the current one as active, the rest as waiting.
    private void showSteps(String status) {
        int current = 1;
        if (Constants.ACCEPTED.equals(status)) current = 2;
        if (Constants.IN_PROGRESS.equals(status)) current = 3;
        if (Constants.COMPLETED.equals(status)) current = 5; // all four steps done

        setStep(R.id.step_1, 1, current, R.string.step_sent, R.string.step_sent_hint);
        setStep(R.id.step_2, 2, current, R.string.step_accepted, R.string.step_accepted_hint);
        setStep(R.id.step_3, 3, current, R.string.step_in_progress, R.string.step_in_progress_hint);
        setStep(R.id.step_4, 4, current, R.string.step_completed, R.string.step_completed_hint);
    }

    private void setStep(int stepId, int number, int current, int title, int hint) {
        View step = findViewById(stepId);
        ImageView dot = step.findViewById(R.id.image_dot);
        View line = step.findViewById(R.id.view_line);
        TextView titleText = step.findViewById(R.id.text_step_title);
        TextView hintText = step.findViewById(R.id.text_step_hint);
        titleText.setText(title);
        hintText.setText(hint);
        hintText.setVisibility(number == current ? View.VISIBLE : View.GONE);

        if (number < current) {
            // Done: blue circle with a tick
            dot.setBackgroundResource(R.drawable.bg_circle);
            dot.setBackgroundTintList(color(R.color.brand));
            dot.setImageResource(R.drawable.ic_check);
            dot.setImageTintList(color(R.color.surface));
        } else if (number == current) {
            // Current: light blue circle with a clock
            dot.setBackgroundResource(R.drawable.bg_circle);
            dot.setBackgroundTintList(color(R.color.brand_soft));
            dot.setImageResource(R.drawable.ic_schedule);
            dot.setImageTintList(color(R.color.brand));
        } else {
            // Not reached yet: empty grey ring, grey title
            dot.setBackgroundResource(R.drawable.bg_step_ring);
            dot.setImageDrawable(null);
            titleText.setTextColor(color(R.color.ink_3));
        }

        line.setBackgroundColor(ContextCompat.getColor(this, number < current ? R.color.brand : R.color.line));
        line.setVisibility(number == 4 ? View.GONE : View.VISIBLE);
    }

    private void setDetailRow(int rowId, int icon, int label, String value) {
        View row = findViewById(rowId);
        ((ImageView) row.findViewById(R.id.image_icon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.text_label)).setText(label);
        ((TextView) row.findViewById(R.id.text_value)).setText(value);
    }

    // Shows only the buttons that make sense for this role and status.
    private void showButtons(Booking booking) {
        View bar = findViewById(R.id.bar_actions);
        Button main = findViewById(R.id.button_main);
        Button second = findViewById(R.id.button_second);
        bar.setVisibility(View.VISIBLE);
        second.setVisibility(View.GONE);

        if (isTechnician && Constants.PENDING.equals(booking.status)) {
            second.setVisibility(View.VISIBLE);
            second.setText(R.string.reject);
            main.setText(R.string.accept);
        } else if (isTechnician && Constants.ACCEPTED.equals(booking.status)) {
            main.setText(R.string.start_job);
        } else if (isTechnician && Constants.IN_PROGRESS.equals(booking.status)) {
            main.setText(R.string.mark_completed);
        } else if (!isTechnician && Constants.COMPLETED.equals(booking.status) && !booking.rated) {
            main.setText(R.string.rate_job);
        } else {
            bar.setVisibility(View.GONE);
        }
        // TODO Phase 4: the buttons change the status in Firestore; Phase 5: Rate opens the rating dialog
    }

    // Icon of a service, also used by the home screen banner
    public static int categoryIcon(String category) {
        if (Constants.PLUMBING.equals(category)) return R.drawable.ic_plumbing_filled;
        if (Constants.AC_REPAIR.equals(category)) return R.drawable.ic_ac_unit_filled;
        return R.drawable.ic_electrical_services_filled;
    }

    private ColorStateList color(int colorId) {
        return ColorStateList.valueOf(ContextCompat.getColor(this, colorId));
    }
}
