package com.profix.app.booking;

import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.profix.app.Constants;
import com.profix.app.R;

/**
 * Shows a booking status as a coloured pill, e.g. a green "Completed".
 * Used on the home screen, the booking lists and the booking screen.
 */
public class StatusChip {

    public static void show(TextView chip, String status) {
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

        chip.setText(text);
        chip.setTextColor(ContextCompat.getColor(chip.getContext(), textColor));
        chip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(chip.getContext(), background)));
    }
}
