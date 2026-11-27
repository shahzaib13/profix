package com.profix.app.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.profix.app.FormHelper;
import com.profix.app.R;
import com.profix.app.SplashActivity;

/**
 * Login with email and password (Firebase Authentication). Opens the customer or technician home screen.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout emailLayout, passwordLayout;
    private TextInputEditText emailInput, passwordInput;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailLayout = findViewById(R.id.layout_email);
        passwordLayout = findViewById(R.id.layout_password);
        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        FormHelper.clearErrorWhenTyping(emailLayout, passwordLayout);

        loginButton = findViewById(R.id.button_login);
        loginButton.setOnClickListener(v -> login());

        Button registerButton = findViewById(R.id.button_go_register);
        registerButton.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void login() {
        String email = emailInput.getText().toString().trim().toLowerCase();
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

        FormHelper.setLoading(loginButton, true, R.string.log_in);
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> SplashActivity.loadUserAndOpenHome(this, result.getUser().getUid(),
                        () -> FormHelper.setLoading(loginButton, false, R.string.log_in)))
                .addOnFailureListener(e -> {
                    FormHelper.setLoading(loginButton, false, R.string.log_in);
                    if (e instanceof FirebaseAuthInvalidCredentialsException || e instanceof FirebaseAuthInvalidUserException) {
                        passwordLayout.setError(getString(R.string.error_login));
                    } else {
                        Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
