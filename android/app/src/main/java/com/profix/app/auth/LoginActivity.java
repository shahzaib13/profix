package com.profix.app.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.profix.app.FormHelper;
import com.profix.app.R;
import com.profix.app.SplashActivity;
import com.profix.app.TempDatabase;
import com.profix.app.model.User;

/**
 * Login with email and password. Opens the customer or technician home screen.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout emailLayout, passwordLayout;
    private TextInputEditText emailInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailLayout = findViewById(R.id.layout_email);
        passwordLayout = findViewById(R.id.layout_password);
        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        FormHelper.clearErrorWhenTyping(emailLayout, passwordLayout);

        Button loginButton = findViewById(R.id.button_login);
        loginButton.setOnClickListener(v -> login());

        Button registerButton = findViewById(R.id.button_go_register);
        registerButton.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void login() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        // Check the form first, and show the problem under the field
        emailLayout.setError(null);
        passwordLayout.setError(null);
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_email));
            return;
        }
        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.error_required));
            return;
        }

        // TODO Firebase: FirebaseAuth.signInWithEmailAndPassword(email, password)
        User user = TempDatabase.login(email, password);
        if (user == null) {
            passwordLayout.setError(getString(R.string.error_login));
            return;
        }
        SplashActivity.openHome(this, user);
    }
}
