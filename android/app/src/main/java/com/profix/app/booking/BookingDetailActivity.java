package com.profix.app.booking;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.profix.app.Constants;
import com.profix.app.Helper;
import com.profix.app.R;
import com.profix.app.Session;
import com.profix.app.model.Booking;
import com.profix.app.model.Review;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * One booking, seen by the customer or by the technician.
 * Shows the status steps, the job details, the other person, and the buttons that fit the status.
 */
public class BookingDetailActivity extends AppCompatActivity {

    private boolean isTechnician;
    private String bookingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_detail);
        if (Session.isMissing(this)) return;

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        isTechnician = Constants.ROLE_TECHNICIAN.equals(Session.user.role);
        bookingId = getIntent().getStringExtra(Constants.EXTRA_BOOKING_ID);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (Session.user == null) return;

        // Live: when the other person changes the booking, this screen updates by itself
        FirebaseFirestore.getInstance().collection(Constants.BOOKINGS).document(bookingId)
                .addSnapshotListener(this, (doc, error) -> {
                    if (doc == null || !doc.exists()) return;
                    showBooking(doc.toObject(Booking.class));
                });
    }

    private void showBooking(Booking booking) {
        findViewById(R.id.progress).setVisibility(View.GONE);
        findViewById(R.id.scroll_content).setVisibility(View.VISIBLE);

        ImageView categoryIcon = findViewById(R.id.image_category);
        categoryIcon.setImageResource(Helper.categoryIcon(booking.category));
        TextView category = findViewById(R.id.text_category);
        category.setText(booking.category);

        String requested = new SimpleDateFormat("d MMM, h:mm a", Locale.US).format(new Date(booking.createdAt));
        TextView requestedText = findViewById(R.id.text_requested);
        requestedText.setText(getString(R.string.requested_on, requested));
        TextView status = findViewById(R.id.text_status);
        Helper.showStatus(status, booking.status);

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
        titleText.setTextColor(getColor(R.color.ink)); // dark title, made grey below if not reached yet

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

        line.setBackgroundColor(getColor(number < current ? R.color.brand : R.color.line));
        line.setVisibility(number == 4 ? View.GONE : View.VISIBLE);
    }

    // Fills one detail row (layout/item_detail_row.xml): icon, small label, value
    private void setDetailRow(int rowId, int icon, int label, String value) {
        View row = findViewById(rowId);
        ImageView iconView = row.findViewById(R.id.image_icon);
        TextView labelText = row.findViewById(R.id.text_label);
        TextView valueText = row.findViewById(R.id.text_value);
        iconView.setImageResource(icon);
        labelText.setText(label);
        valueText.setText(value);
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

        // What each button does depends on the status
        second.setOnClickListener(v -> confirm(R.string.reject_confirm_title, R.string.reject_confirm_text,
                R.string.reject, Constants.REJECTED));
        main.setOnClickListener(v -> {
            if (Constants.PENDING.equals(booking.status)) {
                changeStatus(Constants.ACCEPTED);
            } else if (Constants.ACCEPTED.equals(booking.status)) {
                changeStatus(Constants.IN_PROGRESS);
            } else if (Constants.IN_PROGRESS.equals(booking.status)) {
                confirm(R.string.complete_confirm_title, R.string.complete_confirm_text,
                        R.string.mark_completed, Constants.COMPLETED);
            } else {
                showRateDialog(booking);
            }
        });
    }

    // Saves the new status. The live listener above then shows it.
    private void changeStatus(String newStatus) {
        Button main = findViewById(R.id.button_main);
        Button second = findViewById(R.id.button_second);
        // Grey out both buttons while saving, so they cannot be pressed twice
        main.setEnabled(false);
        second.setEnabled(false);
        FirebaseFirestore.getInstance().collection(Constants.BOOKINGS).document(bookingId)
                .update("status", newStatus)
                .addOnSuccessListener(done -> {
                    main.setEnabled(true);
                    second.setEnabled(true);
                })
                .addOnFailureListener(e -> {
                    main.setEnabled(true);
                    second.setEnabled(true);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                });
    }

    // Asks "Are you sure?" before a step that cannot be undone
    private void confirm(int title, int message, int yesButton, String newStatus) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(yesButton, (dialog, which) -> changeStatus(newStatus))
                .show();
    }

    // Dialog with 5 stars and a comment. Saves a review for the technician.
    private void showRateDialog(Booking booking) {
        View view = getLayoutInflater().inflate(R.layout.dialog_rate, null);
        RatingBar stars = view.findViewById(R.id.rating_stars);
        TextInputEditText comment = view.findViewById(R.id.input_comment);
        // Choosing stars hides the "Tap the stars" message
        stars.setOnRatingBarChangeListener((bar, rating, fromUser) ->
                view.findViewById(R.id.text_rate_error).setVisibility(View.GONE));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.rate_title, booking.technicianName))
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.submit, null)
                .show();

        // Set here (not above) so the dialog stays open when no star is chosen
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (stars.getRating() < 1) {
                view.findViewById(R.id.text_rate_error).setVisibility(View.VISIBLE);
                return;
            }
            Review review = new Review();
            review.id = booking.id; // one review per booking, so the review uses the booking's id
            review.technicianId = booking.technicianId;
            review.bookingId = booking.id;
            review.customerName = booking.customerName;
            review.stars = (int) stars.getRating();
            review.comment = comment.getText().toString().trim();
            review.createdAt = System.currentTimeMillis();

            // Three writes that must all happen together (a "batch"):
            // 1. save the review, 2. add the stars to the technician's rating, 3. mark the booking as rated
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            WriteBatch batch = db.batch();
            batch.set(db.collection(Constants.REVIEWS).document(review.id), review);
            batch.update(db.collection(Constants.TECHNICIANS).document(booking.technicianId),
                    "ratingTotal", FieldValue.increment(review.stars),
                    "reviewCount", FieldValue.increment(1));
            batch.update(db.collection(Constants.BOOKINGS).document(booking.id), "rated", true);

            Button submit = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            submit.setEnabled(false);
            batch.commit()
                    .addOnSuccessListener(done -> {
                        dialog.dismiss();
                        Toast.makeText(this, R.string.thanks_rating, Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        submit.setEnabled(true);
                        Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                    });
        });
    }

    // A colour from colors.xml, in the form setBackgroundTintList() and setImageTintList() need
    private ColorStateList color(int colorId) {
        return ColorStateList.valueOf(getColor(colorId));
    }
}
