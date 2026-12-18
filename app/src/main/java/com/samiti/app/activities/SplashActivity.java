package com.samiti.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import com.samiti.app.R;
import com.samiti.app.utils.SessionManager;

public class SplashActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager session = new SessionManager(this);
            Intent intent = new Intent(this,
                    (session.isLoggedIn() && session.isAdmin())
                            ? AdminDashboardActivity.class
                            : MemberDashboardActivity.class);
            startActivity(intent);
            finish();
        }, 1200);
    }
}
