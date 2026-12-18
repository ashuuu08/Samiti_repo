package com.samiti.app.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.samiti.app.R;
import com.samiti.app.utils.LocaleHelper;
import com.samiti.app.utils.SessionManager;

public class SettingsActivity extends BaseActivity {

    private static final String SUPPORT_NUMBER = "9691207533";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        SessionManager session = new SessionManager(this);

        TextView tvProfileEmail = findViewById(R.id.tvProfileEmail);
        TextView tvProfileRole = findViewById(R.id.tvProfileRole);
        MaterialButton btnAuthAction = findViewById(R.id.btnAuthAction);

        if (session.isLoggedIn()) {
            tvProfileEmail.setText(session.getEmail());
            tvProfileRole.setText(session.isAdmin() ? "Admin (प्रशासक)" : "Samiti Member (सदस्य)");
            btnAuthAction.setText(R.string.logout);
        } else {
            tvProfileEmail.setText("Guest");
            tvProfileRole.setText("Not logged in");
            btnAuthAction.setText(R.string.btn_login);
        }

        findViewById(R.id.btnChangeLanguage).setOnClickListener(v -> {
            LocaleHelper.toggleLanguage(this);
            recreate();
        });

        SwitchMaterial switchDarkMode = findViewById(R.id.switchDarkMode);
        switchDarkMode.setChecked(session.isDarkMode());
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            session.setDarkMode(isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
            recreate();
        });

        findViewById(R.id.btnCallSupport).setOnClickListener(v -> {
            Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + SUPPORT_NUMBER));
            startActivity(dial);
        });

        findViewById(R.id.btnWhatsappSupport).setOnClickListener(v -> {
            Intent wa = new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91" + SUPPORT_NUMBER));
            startActivity(wa);
        });

        btnAuthAction.setOnClickListener(v -> {
            if (session.isLoggedIn()) {
                session.clearSession();
            }
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
