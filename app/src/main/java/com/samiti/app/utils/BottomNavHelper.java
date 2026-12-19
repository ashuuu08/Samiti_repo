package com.samiti.app.utils;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.samiti.app.R;
import com.samiti.app.activities.CommitteeActivity;
import com.samiti.app.activities.FinanceActivity;
import com.samiti.app.activities.GalleryActivity;
import com.samiti.app.activities.MemberDashboardActivity;
import com.samiti.app.activities.VerifyMemberActivity;

public class BottomNavHelper {
    public static void setup(Activity activity, BottomNavigationView bottomNav, int selectedItemId, boolean isAdmin) {
        View fabQr = activity.findViewById(R.id.fabCenterQr);
        if (fabQr != null) {
            fabQr.setOnClickListener(v ->
                    activity.startActivity(new Intent(activity, VerifyMemberActivity.class)));
        }

        if (bottomNav == null) return;
        bottomNav.setSelectedItemId(selectedItemId);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedItemId) return true;

            if (id == R.id.nav_qr) {
                activity.startActivity(new Intent(activity, VerifyMemberActivity.class));
                return false;
            }

            Intent intent = null;
            if (id == R.id.nav_home) {
                intent = new Intent(activity, MemberDashboardActivity.class);
            } else if (id == R.id.nav_committee) {
                intent = new Intent(activity, CommitteeActivity.class);
            } else if (id == R.id.nav_finance) {
                intent = new Intent(activity, FinanceActivity.class);
            } else if (id == R.id.nav_gallery) {
                intent = new Intent(activity, GalleryActivity.class);
            }

            if (intent != null) {
                intent.putExtra("isAdmin", isAdmin);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
            }
            return true;
        });
    }
}
