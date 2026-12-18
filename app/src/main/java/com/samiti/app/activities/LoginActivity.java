package com.samiti.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.samiti.app.R;
import com.samiti.app.models.AuthResponse;
import com.samiti.app.repositories.AuthRepository;
import com.samiti.app.utils.LocaleHelper;
import com.samiti.app.utils.ValidationUtils;

public class LoginActivity extends BaseActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private ProgressBar progressBar;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authRepository = new AuthRepository(this);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        progressBar = findViewById(R.id.progressBar);

        findViewById(R.id.btnLogin).setOnClickListener(v -> attemptAuth(false));
        findViewById(R.id.btnSignUp).setOnClickListener(v -> attemptAuth(true));
        findViewById(R.id.btnAdminPortal).setOnClickListener(v ->
                startActivity(new Intent(this, AdminLoginActivity.class)));
        findViewById(R.id.btnScanQr).setOnClickListener(v ->
                startActivity(new Intent(this, VerifyMemberActivity.class)));
        findViewById(R.id.btnToggleLang).setOnClickListener(v -> {
            LocaleHelper.toggleLanguage(this);
            recreate();
        });
    }

    private void attemptAuth(boolean isSignUp) {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        tilEmail.setError(null);
        tilPassword.setError(null);

        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError("Valid email required");
            return;
        }
        if (password.length() < 6) {
            tilPassword.setError("Minimum 6 characters");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        if (isSignUp) {
            authRepository.signUp(email, password, new AuthRepository.AuthCallback() {
                @Override
                public void onSuccess(AuthResponse response, boolean isAdmin) {
                    progressBar.setVisibility(View.GONE);
                    if (response.accessToken == null || response.accessToken.isEmpty()) {
                        Toast.makeText(LoginActivity.this,
                                "Account created. Please verify email if required, then login.",
                                Toast.LENGTH_LONG).show();
                    } else {
                        startActivity(new Intent(LoginActivity.this, RegisterMemberActivity.class));
                        finish();
                    }
                }

                @Override
                public void onError(String message) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        } else {
            authRepository.signIn(email, password, false, new AuthRepository.AuthCallback() {
                @Override
                public void onSuccess(AuthResponse response, boolean isAdmin) {
                    progressBar.setVisibility(View.GONE);
                    startActivity(new Intent(LoginActivity.this,
                            isAdmin ? AdminDashboardActivity.class : MemberDashboardActivity.class));
                    finish();
                }

                @Override
                public void onError(String message) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        }
    }
}
