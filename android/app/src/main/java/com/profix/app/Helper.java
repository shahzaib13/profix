package com.profix.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputLayout;
import com.profix.app.model.Technician;

import java.util.Locale;

/**
 * Small functions that more than one screen needs, so they are written only once.
 */
public class Helper {

    // While saving: the button is greyed out and says "Please wait…", so it cannot be pressed twice.
    public static void setLoading(Button button, boolean loading, int normalText) {
        button.setEnabled(!loading);
        if (loading) {
            button.setText(R.string.please_wait);
        } else {
            button.setText(normalText);
        }
    }

    // Removes the red error under a field as soon as the user types in it again.
    // You can pass one field or many: clearErrorWhenTyping(nameLayout, phoneLayout)
    public static void clearErrorWhenTyping(TextInputLayout... fields) {
        for (TextInputLayout field : fields) {
            field.getEditText().addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    field.setError(null);
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }
    }

    // Shows a booking status as a coloured pill, e.g. a green "Completed".
    public static void showStatus(TextView pill, String status) {
        int text;
        int textColor;
        int background;

        if (Constants.PENDING.equals(status)) {
            text = R.string.status_pending;
            textColor = R.color.status_pending;
            background = R.color.status_pending_bg;
        } else if (Constants.ACCEPTED.equals(status)) {
            text = R.string.status_accepted;
            textColor = R.color.status_accepted;
            background = R.color.status_accepted_bg;
        } else if (Constants.IN_PROGRESS.equals(status)) {
            text = R.string.status_in_progress;
            textColor = R.color.status_in_progress;
            background = R.color.status_in_progress_bg;
        } else if (Constants.COMPLETED.equals(status)) {
            text = R.string.status_completed;
            textColor = R.color.status_completed;
            background = R.color.status_completed_bg;
        } else {
            text = R.string.status_rejected;
            textColor = R.color.status_rejected;
            background = R.color.status_rejected_bg;
        }

        Context context = pill.getContext();
        pill.setText(text);
        pill.setTextColor(context.getColor(textColor));
        pill.setBackgroundTintList(ColorStateList.valueOf(context.getColor(background)));
    }

    // The icon of a service, e.g. a pipe for Plumbing.
    public static int categoryIcon(String category) {
        if (Constants.PLUMBING.equals(category)) {
            return R.drawable.ic_plumbing_filled;
        }
        if (Constants.AC_REPAIR.equals(category)) {
            return R.drawable.ic_ac_unit_filled;
        }
        return R.drawable.ic_electrical_services_filled;
    }

    // A technician's rating as text: "4.5", or "New" when nobody has rated them yet.
    public static String ratingText(Context context, Technician t) {
        if (t.reviewCount == 0) {
            return context.getString(R.string.new_technician);
        }
        return String.format(Locale.US, "%.1f", t.averageRating());
    }

    // Fills one small stat box (layout/item_stat.xml): a big value and a label under it.
    public static void setStat(View stat, String value, String label) {
        TextView valueText = stat.findViewById(R.id.text_value);
        TextView labelText = stat.findViewById(R.id.text_label);
        valueText.setText(value);
        labelText.setText(label);
    }
}
