package com.profix.app.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.profix.app.Constants;
import com.profix.app.Helper;
import com.profix.app.R;
import com.profix.app.Session;
import com.profix.app.booking.BookingDetailActivity;
import com.profix.app.model.Booking;
import com.profix.app.model.Technician;
import com.profix.app.model.User;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * The customer describes the problem and picks a day and time, then sends the request
 * straight to the chosen technician.
 */
public class BookingFormActivity extends AppCompatActivity {

    private Technician technician;
    private TextInputLayout problemLayout, addressLayout;
    private TextInputEditText problemInput, addressInput;
    private ChipGroup dateGroup, timeGroup;
    private Button sendButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_form);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        if (Session.isMissing(this)) return;

        String id = getIntent().getStringExtra(Constants.EXTRA_TECHNICIAN_ID);
        FirebaseFirestore.getInstance().collection(Constants.TECHNICIANS).document(id).get()
                .addOnSuccessListener(doc -> {
                    technician = doc.toObject(Technician.class);
                    showTechnician();
                    sendButton.setEnabled(true);
                })
                .addOnFailureListener(e -> Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show());

        problemLayout = findViewById(R.id.layout_problem);
        addressLayout = findViewById(R.id.layout_address);
        problemInput = findViewById(R.id.input_problem);
        addressInput = findViewById(R.id.input_address);
        dateGroup = findViewById(R.id.group_date);
        timeGroup = findViewById(R.id.group_time);
        Helper.clearErrorWhenTyping(problemLayout, addressLayout);
        // Picking a day or a time removes the red "Choose a date and a time"
        dateGroup.setOnCheckedStateChangeListener((group, ids) -> resetTimeLabel());
        timeGroup.setOnCheckedStateChangeListener((group, ids) -> resetTimeLabel());
        addDateChips();

        sendButton = findViewById(R.id.button_bottom);
        sendButton.setText(R.string.send_request);
        sendButton.setEnabled(false); // until the technician has loaded
        sendButton.setOnClickListener(v -> send());
    }

    // The small card at the top: who the request goes to
    private void showTechnician() {
        TextView avatar = findViewById(R.id.text_avatar);
        TextView name = findViewById(R.id.text_name);
        TextView category = findViewById(R.id.text_category);
        TextView price = findViewById(R.id.text_price);
        TextView rateType = findViewById(R.id.text_rate_type);
        avatar.setText(technician.name.substring(0, 1));
        name.setText(technician.name);
        category.setText(technician.category);
        price.setText(getString(R.string.price, technician.rate));
        rateType.setText(technician.rateType);
    }

    // One chip for each of the next 7 days: "Today", "Tomorrow", "Sat 22", ...
    private void addDateChips() {
        SimpleDateFormat shortDay = new SimpleDateFormat("EEE d", Locale.US);
        SimpleDateFormat savedDay = new SimpleDateFormat("EEE, d MMM", Locale.US);
        Calendar day = Calendar.getInstance();
        for (int i = 0; i < 7; i++) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setCheckable(true);
            if (i == 0) {
                chip.setText(R.string.today);
            } else if (i == 1) {
                chip.setText(R.string.tomorrow);
            } else {
                chip.setText(shortDay.format(day.getTime()));
            }
            chip.setTag(savedDay.format(day.getTime())); // the date saved with the booking, e.g. "Sat, 22 Nov"
            dateGroup.addView(chip);
            day.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void resetTimeLabel() {
        TextView timeLabel = findViewById(R.id.text_time_label);
        timeLabel.setText(R.string.choose_time);
        timeLabel.setTextColor(getColor(R.color.ink));
    }

    private void send() {
        String problem = problemInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        Chip dateChip = findViewById(dateGroup.getCheckedChipId());
        Chip timeChip = findViewById(timeGroup.getCheckedChipId());

        // Check the form
        problemLayout.setError(problem.length() < 10 ? getString(R.string.error_problem_short) : null);
        addressLayout.setError(address.isEmpty() ? getString(R.string.error_required) : null);
        boolean noDateTime = dateChip == null || timeChip == null;
        TextView timeLabel = findViewById(R.id.text_time_label);
        timeLabel.setText(noDateTime ? R.string.error_choose_date_time : R.string.choose_time);
        timeLabel.setTextColor(getColor(noDateTime ? R.color.danger : R.color.ink));
        if (problemLayout.getError() != null || addressLayout.getError() != null || noDateTime) {
            return;
        }

        User me = Session.user;
        // A new document in "bookings"; its id is also saved inside the booking
        DocumentReference ref = FirebaseFirestore.getInstance().collection(Constants.BOOKINGS).document();
        Booking b = new Booking();
        b.id = ref.getId();
        b.customerId = me.id;
        b.customerName = me.name;
        b.customerPhone = me.phone;
        b.technicianId = technician.id;
        b.technicianName = technician.name;
        b.technicianPhone = technician.phone;
        b.category = technician.category;
        b.problem = problem;
        b.address = address;
        b.date = (String) dateChip.getTag();
        b.time = timeChip.getText().toString();
        b.status = Constants.PENDING;
        b.rated = false;
        b.createdAt = System.currentTimeMillis();

        Helper.setLoading(sendButton, true, R.string.send_request);
        ref.set(b)
                .addOnSuccessListener(done -> {
                    Toast.makeText(this, getString(R.string.request_sent, technician.name), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, BookingDetailActivity.class);
                    intent.putExtra(Constants.EXTRA_BOOKING_ID, b.id);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Helper.setLoading(sendButton, false, R.string.send_request);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                });
    }
}
