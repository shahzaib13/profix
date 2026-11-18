package com.profix.app;

import android.text.Editable;
import android.text.TextWatcher;

import com.google.android.material.textfield.TextInputLayout;

/**
 * Small helper for forms.
 */
public class FormHelper {

    // Removes the red error under a field as soon as the user types in it again.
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
}
