package com.profix.app.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.profix.app.Constants;
import com.profix.app.R;
import com.profix.app.customer.TechnicianProfileActivity;
import com.profix.app.model.Technician;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Shows technicians in a RecyclerView. Each row uses layout/item_technician.xml.
 */
public class TechnicianAdapter extends RecyclerView.Adapter<TechnicianAdapter.ViewHolder> {

    private List<Technician> technicians = new ArrayList<>();

    // Replaces the list on screen, e.g. after sorting.
    public void setTechnicians(List<Technician> newList) {
        technicians = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_technician, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Technician t = technicians.get(position);

        holder.avatar.setText(t.name.substring(0, 1));
        holder.name.setText(t.name);
        holder.price.setText(holder.itemView.getContext().getString(R.string.price, t.rate));
        holder.rateType.setText(t.rateType);
        holder.about.setText(t.about);
        holder.experience.setText(holder.itemView.getResources().getQuantityString(R.plurals.years_experience, t.experienceYears, t.experienceYears));
        holder.area.setText(t.area);

        if (t.reviewCount == 0) {
            holder.rating.setText(R.string.new_technician);
            holder.reviewCount.setText("");
        } else {
            holder.rating.setText(String.format(Locale.US, "%.1f", t.averageRating()));
            holder.reviewCount.setText(holder.itemView.getResources()
                    .getQuantityString(R.plurals.review_count, t.reviewCount, t.reviewCount));
        }

        // Tapping a row opens the technician's profile
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), TechnicianProfileActivity.class);
            intent.putExtra(Constants.EXTRA_TECHNICIAN_ID, t.id);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return technicians.size();
    }

    // Holds the views of one row, so findViewById runs only once per row.
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView avatar, name, rating, reviewCount, price, rateType, about, experience, area;

        ViewHolder(View view) {
            super(view);
            avatar = view.findViewById(R.id.text_avatar);
            name = view.findViewById(R.id.text_name);
            rating = view.findViewById(R.id.text_rating);
            reviewCount = view.findViewById(R.id.text_review_count);
            price = view.findViewById(R.id.text_price);
            rateType = view.findViewById(R.id.text_rate_type);
            about = view.findViewById(R.id.text_about);
            experience = view.findViewById(R.id.text_experience);
            area = view.findViewById(R.id.text_area);
        }
    }
}
