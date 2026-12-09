package com.profix.app.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.firestore.FirebaseFirestore;
import com.profix.app.Constants;
import com.profix.app.Helper;
import com.profix.app.R;
import com.profix.app.model.Review;
import com.profix.app.model.Technician;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * A technician's public profile, seen by customers before they book.
 */
public class TechnicianProfileActivity extends AppCompatActivity {

    private Technician technician;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician_profile);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        Button bookButton = findViewById(R.id.button_bottom);
        bookButton.setText(R.string.request_booking);
        bookButton.setEnabled(false); // until the profile has loaded
        bookButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingFormActivity.class);
            intent.putExtra(Constants.EXTRA_TECHNICIAN_ID, technician.id);
            startActivity(intent);
        });

        String id = getIntent().getStringExtra(Constants.EXTRA_TECHNICIAN_ID);
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // 1. The profile: technicians/{id}
        db.collection(Constants.TECHNICIANS).document(id).get()
                .addOnSuccessListener(doc -> {
                    technician = doc.toObject(Technician.class);
                    showTechnician();
                    bookButton.setEnabled(true);
                })
                .addOnFailureListener(e -> Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show());

        // 2. The reviews, newest first
        db.collection(Constants.REVIEWS).whereEqualTo("technicianId", id).get()
                .addOnSuccessListener(snapshot -> {
                    List<Review> reviews = snapshot.toObjects(Review.class);
                    Collections.sort(reviews, (a, b) -> Long.compare(b.createdAt, a.createdAt));
                    showReviews(reviews);
                });
    }

    private void showTechnician() {
        Technician t = technician;
        TextView avatar = findViewById(R.id.text_avatar);
        TextView name = findViewById(R.id.text_name);
        TextView categoryArea = findViewById(R.id.text_category_area);
        avatar.setText(t.name.substring(0, 1));
        name.setText(t.name);
        categoryArea.setText(getString(R.string.category_in_area, t.category, t.area));

        // Three stat boxes: rating, experience, rate
        String reviews = getResources().getQuantityString(R.plurals.review_count, t.reviewCount, t.reviewCount);
        reviews = reviews.replace("(", "").replace(")", ""); // "(3 reviews)" -> "3 reviews"
        String experience = getResources().getQuantityString(R.plurals.experience_short, t.experienceYears, t.experienceYears);
        Helper.setStat(findViewById(R.id.stat_rating), Helper.ratingText(this, t), reviews);
        Helper.setStat(findViewById(R.id.stat_experience), experience, getString(R.string.experience_label));
        Helper.setStat(findViewById(R.id.stat_rate), getString(R.string.price, t.rate), t.rateType);

        // A gold star in front of the rating
        TextView ratingValue = findViewById(R.id.stat_rating).findViewById(R.id.text_value);
        ratingValue.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_star_gold, 0, 0, 0);

        // The "About" card only when the technician wrote something
        boolean hasAbout = t.about != null && !t.about.isEmpty();
        findViewById(R.id.card_about).setVisibility(hasAbout ? View.VISIBLE : View.GONE);
        TextView about = findViewById(R.id.text_about);
        about.setText(t.about);
    }

    // Adds one row per review (item_review.xml) into the reviews card.
    private void showReviews(List<Review> reviews) {
        TextView title = findViewById(R.id.text_reviews_title);
        title.setText(getString(R.string.tab_with_count, getString(R.string.reviews), reviews.size()));
        findViewById(R.id.text_no_reviews).setVisibility(reviews.isEmpty() ? View.VISIBLE : View.GONE);

        LinearLayout list = findViewById(R.id.list_reviews);
        list.removeAllViews();
        SimpleDateFormat format = new SimpleDateFormat("d MMM", Locale.US);
        for (int i = 0; i < reviews.size(); i++) {
            Review r = reviews.get(i);
            View row = getLayoutInflater().inflate(R.layout.item_review, list, false);

            TextView avatar = row.findViewById(R.id.text_avatar);
            TextView name = row.findViewById(R.id.text_name);
            RatingBar stars = row.findViewById(R.id.rating_stars);
            TextView date = row.findViewById(R.id.text_date);
            TextView comment = row.findViewById(R.id.text_comment);

            avatar.setText(r.customerName.substring(0, 1));
            name.setText(r.customerName);
            stars.setRating(r.stars);
            date.setText(format.format(new Date(r.createdAt)));
            comment.setText(r.comment);
            comment.setVisibility(r.comment.isEmpty() ? View.GONE : View.VISIBLE);

            // No line under the last review
            boolean isLast = i == reviews.size() - 1;
            row.findViewById(R.id.view_divider).setVisibility(isLast ? View.INVISIBLE : View.VISIBLE);
            list.addView(row);
        }
    }
}
