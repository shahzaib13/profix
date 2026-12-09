package com.profix.app.technician;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.profix.app.Constants;
import com.profix.app.Helper;
import com.profix.app.R;
import com.profix.app.Session;
import com.profix.app.model.Technician;
import com.profix.app.model.User;

/**
 * The technician fills in their public profile: service, rate, experience, area and about.
 * Opened right after a technician registers (first time) and later from Technician Home.
 */
public class EditProfileActivity extends AppCompatActivity {

    public static final String EXTRA_FIRST_TIME = "first_time";

    private boolean firstTime;
    private ChipGroup categoryGroup, rateTypeGroup;
    private TextInputLayout rateLayout, experienceLayout, areaLayout;
    private TextInputEditText rateInput, experienceInput, areaInput, aboutInput;
    private TextView serviceLabel;
    private Button saveButton;
    private Technician old; // the saved profile, or null the first time

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
        if (Session.isMissing(this)) return;

        firstTime = getIntent().getBooleanExtra(EXTRA_FIRST_TIME, false);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        if (firstTime) {
            toolbar.setNavigationIcon(null); // the profile must be filled in before using the app
        } else {
            toolbar.setNavigationOnClickListener(v -> finish());
            TextView title = findViewById(R.id.text_title);
            title.setText(R.string.edit_profile);
        }

        serviceLabel = findViewById(R.id.text_service_label);
        categoryGroup = findViewById(R.id.group_category);
        rateTypeGroup = findViewById(R.id.group_rate_type);
        rateLayout = findViewById(R.id.layout_rate);
        experienceLayout = findViewById(R.id.layout_experience);
        areaLayout = findViewById(R.id.layout_area);
        rateInput = findViewById(R.id.input_rate);
        experienceInput = findViewById(R.id.input_experience);
        areaInput = findViewById(R.id.input_area);
        aboutInput = findViewById(R.id.input_about);
        Helper.clearErrorWhenTyping(rateLayout, experienceLayout, areaLayout);
        // Choosing a service removes the red "Choose your service"
        categoryGroup.setOnCheckedStateChangeListener((group, ids) -> {
            serviceLabel.setTextColor(getColor(R.color.ink_3));
            serviceLabel.setText(R.string.your_service);
        });

        saveButton = findViewById(R.id.button_bottom);
        saveButton.setText(R.string.save_profile);
        saveButton.setEnabled(false); // until the saved profile has loaded
        saveButton.setOnClickListener(v -> save());

        loadProfile();
    }

    // Reads technicians/{my id} and puts it into the form (when editing)
    private void loadProfile() {
        FirebaseFirestore.getInstance().collection(Constants.TECHNICIANS).document(Session.user.id).get()
                .addOnSuccessListener(doc -> {
                    old = doc.toObject(Technician.class); // null when there is no profile yet
                    if (old != null) {
                        fillForm(old);
                    }
                    saveButton.setEnabled(true);
                })
                .addOnFailureListener(e -> Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show());
    }

    private void fillForm(Technician t) {
        if (Constants.PLUMBING.equals(t.category)) categoryGroup.check(R.id.chip_plumbing);
        if (Constants.AC_REPAIR.equals(t.category)) categoryGroup.check(R.id.chip_ac);
        if (Constants.ELECTRICAL.equals(t.category)) categoryGroup.check(R.id.chip_electrical);
        rateTypeGroup.check("per hour".equals(t.rateType) ? R.id.chip_per_hour : R.id.chip_per_visit);
        rateInput.setText(String.valueOf(t.rate));
        experienceInput.setText(String.valueOf(t.experienceYears));
        areaInput.setText(t.area);
        aboutInput.setText(t.about);
    }

    private void save() {
        String rateText = rateInput.getText().toString().trim();
        String experienceText = experienceInput.getText().toString().trim();
        String area = areaInput.getText().toString().trim();
        String about = aboutInput.getText().toString().trim();

        // Check the form
        int categoryId = categoryGroup.getCheckedChipId();
        boolean noCategory = categoryId == View.NO_ID; // no service chip chosen
        if (noCategory) {
            serviceLabel.setTextColor(getColor(R.color.danger));
            serviceLabel.setText(R.string.error_choose_category);
        }
        rateLayout.setError(rateText.isEmpty() || Integer.parseInt(rateText) == 0 ? getString(R.string.error_rate) : null);
        experienceLayout.setError(experienceText.isEmpty() ? getString(R.string.error_required) : null);
        areaLayout.setError(area.isEmpty() ? getString(R.string.error_required) : null);
        if (noCategory || rateLayout.getError() != null
                || experienceLayout.getError() != null || areaLayout.getError() != null) {
            return;
        }

        User user = Session.user;

        Technician t = new Technician();
        t.id = user.id;
        t.name = user.name;
        t.phone = user.phone;
        if (categoryId == R.id.chip_plumbing) {
            t.category = Constants.PLUMBING;
        } else if (categoryId == R.id.chip_ac) {
            t.category = Constants.AC_REPAIR;
        } else {
            t.category = Constants.ELECTRICAL;
        }
        t.rate = Integer.parseInt(rateText);
        t.rateType = rateTypeGroup.getCheckedChipId() == R.id.chip_per_hour ? "per hour" : "per visit";
        t.experienceYears = Integer.parseInt(experienceText);
        t.area = area;
        t.about = about;
        // Keep the ratings the technician already has
        if (old != null) {
            t.ratingTotal = old.ratingTotal;
            t.reviewCount = old.reviewCount;
        }

        // Save as technicians/{my id}
        Helper.setLoading(saveButton, true, R.string.save_profile);
        FirebaseFirestore.getInstance().collection(Constants.TECHNICIANS).document(t.id).set(t)
                .addOnSuccessListener(done -> {
                    Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show();
                    if (firstTime) {
                        Session.startFresh(this, new Intent(this, TechnicianHomeActivity.class));
                    } else {
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Helper.setLoading(saveButton, false, R.string.save_profile);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                });
    }
}
