package com.profix.app.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.profix.app.Constants;
import com.profix.app.Helper;
import com.profix.app.R;
import com.profix.app.booking.BookingDetailActivity;
import com.profix.app.model.Booking;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows bookings in a RecyclerView. Each row uses layout/item_booking.xml.
 * Customers see the technician's name on each row, technicians see the customer's name.
 */
public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {

    private final boolean forTechnician;
    private List<Booking> bookings = new ArrayList<>();

    public BookingAdapter(boolean forTechnician) {
        this.forTechnician = forTechnician;
    }

    // Replaces the list on screen.
    public void setBookings(List<Booking> newList) {
        bookings = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking b = bookings.get(position);
        Context context = holder.itemView.getContext();

        String otherPerson;
        if (forTechnician) {
            otherPerson = b.customerName;
        } else {
            otherPerson = b.technicianName;
        }

        holder.icon.setImageResource(Helper.categoryIcon(b.category));
        holder.title.setText(context.getString(R.string.booking_row_title, b.category, otherPerson));
        holder.when.setText(context.getString(R.string.date_time_value, b.date, b.time));
        holder.problem.setText(b.problem);
        Helper.showStatus(holder.status, b.status);

        // Tapping a row opens the booking
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, BookingDetailActivity.class);
            intent.putExtra(Constants.EXTRA_BOOKING_ID, b.id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    // Holds the views of one row, so findViewById runs only once per row.
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView title, when, problem, status;

        ViewHolder(View view) {
            super(view);
            icon = view.findViewById(R.id.image_icon);
            title = view.findViewById(R.id.text_title);
            when = view.findViewById(R.id.text_when);
            problem = view.findViewById(R.id.text_problem);
            status = view.findViewById(R.id.text_status);
        }
    }
}
