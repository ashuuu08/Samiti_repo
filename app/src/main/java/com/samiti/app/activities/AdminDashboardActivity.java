package com.samiti.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.samiti.app.R;
import com.samiti.app.models.Member;
import com.samiti.app.repositories.MemberRepository;
import com.samiti.app.utils.CsvExporter;
import com.samiti.app.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends BaseActivity {

    private SwipeRefreshLayout swipeRefresh;
    private TextView tvTotalCount, tvApprovedCount, tvPendingCount, tvRejectedCount;
    private MemberRepository memberRepository;
    private SessionManager session;
    private List<Member> cachedMembers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        session = new SessionManager(this);
        memberRepository = new MemberRepository(this);

        swipeRefresh = findViewById(R.id.swipeRefresh);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvApprovedCount = findViewById(R.id.tvApprovedCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvRejectedCount = findViewById(R.id.tvRejectedCount);

        swipeRefresh.setOnRefreshListener(this::loadStats);

        findViewById(R.id.btnManageMembers).setOnClickListener(v ->
                startActivity(new Intent(this, MemberListActivity.class)));

        findViewById(R.id.btnExportCsv).setOnClickListener(v -> {
            if (cachedMembers.isEmpty()) {
                Toast.makeText(this, "No members to export", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                CsvExporter.exportMembersToCsv(this, cachedMembers);
            } catch (Exception e) {
                Toast.makeText(this, "CSV export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnManageAnnouncements).setOnClickListener(v -> {
            Intent intent = new Intent(this, AnnouncementsActivity.class);
            intent.putExtra("isAdmin", true);
            startActivity(intent);
        });

        findViewById(R.id.btnManageMeetings).setOnClickListener(v -> {
            Intent intent = new Intent(this, MeetingsActivity.class);
            intent.putExtra("isAdmin", true);
            startActivity(intent);
        });

        findViewById(R.id.btnManageGallery).setOnClickListener(v -> {
            Intent intent = new Intent(this, GalleryActivity.class);
            intent.putExtra("isAdmin", true);
            startActivity(intent);
        });

        findViewById(R.id.btnManageFinance).setOnClickListener(v -> {
            Intent intent = new Intent(this, FinanceActivity.class);
            intent.putExtra("isAdmin", true);
            startActivity(intent);
        });

        findViewById(R.id.btnManageCommittee).setOnClickListener(v -> {
            Intent intent = new Intent(this, CommitteeActivity.class);
            intent.putExtra("isAdmin", true);
            startActivity(intent);
        });

        findViewById(R.id.btnSettings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.clearSession();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        swipeRefresh.setRefreshing(true);
        memberRepository.getAllMembers(new MemberRepository.DataCallback<List<Member>>() {
            @Override
            public void onSuccess(List<Member> members) {
                swipeRefresh.setRefreshing(false);
                cachedMembers = members;
                int approved = 0, pending = 0, rejected = 0;
                for (Member m : members) {
                    if ("APPROVED".equals(m.status)) approved++;
                    else if ("PENDING".equals(m.status)) pending++;
                    else if ("REJECTED".equals(m.status)) rejected++;
                }
                tvTotalCount.setText(String.valueOf(members.size()));
                tvApprovedCount.setText(String.valueOf(approved));
                tvPendingCount.setText(String.valueOf(pending));
                tvRejectedCount.setText(String.valueOf(rejected));
            }

            @Override
            public void onError(String message) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(AdminDashboardActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
