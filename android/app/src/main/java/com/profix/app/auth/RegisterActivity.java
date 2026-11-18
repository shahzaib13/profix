package com.profix.app.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.profix.app.Constants;
import com.profix.app.FormHelper;
import com.profix.app.R;
import com.profix.app.SplashActivity;
import com.profix.app.TempDatabase;
import com.profix.app.model.User;

/**
 * Create an account as a customer or a technician.
 */
public class RegisterActivity extends AppCompatActivity {

    private String role = Constants.ROLE_CUSTOMER;
    private MaterialCardView customerCard, technicianCard;
    private TextInputLayout nameLayout, phoneLayout, emailLayout, passwordLayout;
    private TextInputEditText nameInput, phoneInput, emailInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        customerCard = findViewById(R.id.card_role_customer);
        technicianCard = findViewById(R.id.card_role_technician);
        customerCard.setOnClickListener(v -> chooseRole(Constants.ROLE_CUSTOMER));
        technicianCard.setOnClickListener(v -> chooseRole(Constants.ROLE_TECHNICIAN));
        chooseRole(Constants.ROLE_CUSTOMER);

        nameLayout = findViewById(R.id.layout_name);
        phoneLayout = findViewById(R.id.layout_phone);
        emailLayout = findViewById(R.id.layout_email);
        passwordLayout = findViewById(R.id.layout_password);
        nameInput = findViewById(R.id.input_name);
        phoneInput = findViewById(R.id.input_phone);
        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        FormHelper.clearErrorWhenTyping(nameLayout, phoneLayout, emailLayout, passwordLayout);

        Button registerButton = findViewById(R.id.button_register);
        registerButton.setOnClickListener(v -> register());

        Button loginButton = findViewById(R.id.button_go_login);
        loginButton.setOnClickListener(v -> finish());
    }

    private void chooseRole(String newRole) {
        role = newRole;
        customerCard.setChecked(Constants.ROLE_CUSTOMER.equals(role));
        technicianCard.setChecked(Constants.ROLE_TECHNICIAN.equals(role));
    }

    private void register() {
        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        // Check every field and show the problem under it
        nameLayout.setError(name.isEmpty() ? getString(R.string.error_required) : null);
        phoneLayout.setError(phone.matches("03\\d{9}") ? null : getString(R.string.error_phone));
        emailLayout.setError(Patterns.EMAIL_ADDRESS.matcher(email).matches() ? null : getString(R.string.error_email));
        passwordLayout.setError(password.length() >= 6 ? null : getString(R.string.error_password_short));
        if (nameLayout.getError() != null || phoneLayout.getError() != null
                || emailLayout.getError() != null || passwordLayout.getError() != null) {
            return;
        }

        // TODO Firebase: FirebaseAuth.createUserWithEmailAndPassword, then save users/{uid}
        if (TempDatabase.emailTaken(email)) {
            emailLayout.setError(getString(R.string.error_email_taken));
            return;
        }
        User user = TempDatabase.register(name, phone, email, password, role);
        SplashActivity.openHome(this, user);
    }
}
