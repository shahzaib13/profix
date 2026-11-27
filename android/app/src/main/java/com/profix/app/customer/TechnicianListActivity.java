package com.profix.app.customer;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.profix.app.Constants;
import com.profix.app.R;
import com.google.firebase.firestore.FirebaseFirestore;
import android.widget.Toast;
import com.profix.app.adapter.TechnicianAdapter;
import com.profix.app.model.Technician;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Technicians of one service. The customer can sort them and show only 4-star ones.
 */
public class TechnicianListActivity extends AppCompatActivity {

    private final TechnicianAdapter adapter = new TechnicianAdapter();
    private List<Technician> allTechnicians = new ArrayList<>();
    private ChipGroup sortGroup;
    private Chip fourStarsChip;
    private View emptyView;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician_list);

        String category = getIntent().getStringExtra(Constants.EXTRA_CATEGORY);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(category);
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView list = findViewById(R.id.list_technicians);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        emptyView = findViewById(R.id.view_empty);
        sortGroup = findViewById(R.id.group_sort);
        fourStarsChip = findViewById(R.id.chip_four_stars);

        // Every change of a pill shows the list again
        sortGroup.setOnCheckedStateChangeListener((group, checkedIds) -> showList());
        fourStarsChip.setOnCheckedChangeListener((chip, isChecked) -> showList());

        // Read all technicians of this service once. Sorting and filtering then happen on the phone.
        View progress = findViewById(R.id.progress);
        FirebaseFirestore.getInstance().collection(Constants.TECHNICIANS)
                .whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(snapshot -> {
                    progress.setVisibility(View.GONE);
                    allTechnicians = snapshot.toObjects(Technician.class);
                    showList();
                })
                .addOnFailureListener(e -> {
                    progress.setVisibility(View.GONE);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                });
    }

    // Filters and sorts allTechnicians, then puts the result on screen.
    private void showList() {
        List<Technician> shown = new ArrayList<>();
        for (Technician t : allTechnicians) {
            if (fourStarsChip.isChecked() && t.averageRating() < 4) {
                continue;
            }
            shown.add(t);
        }

        int sortBy = sortGroup.getCheckedChipId();
        if (sortBy == R.id.chip_lowest_price) {
            Collections.sort(shown, (a, b) -> Integer.compare(a.rate, b.rate));
        } else if (sortBy == R.id.chip_experience) {
            Collections.sort(shown, (a, b) -> Integer.compare(b.experienceYears, a.experienceYears));
        } else {
            Collections.sort(shown, (a, b) -> Double.compare(b.averageRating(), a.averageRating()));
        }

        adapter.setTechnicians(shown);
        toolbar.setSubtitle(getResources().getQuantityString(R.plurals.technician_count, shown.size(), shown.size()));
        emptyView.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
