package com.samiti.app.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.samiti.app.R;
import com.samiti.app.adapters.CommitteeAdapter;
import com.samiti.app.models.Announcement;
import com.samiti.app.models.CommitteeMember;
import com.samiti.app.models.FinanceRecord;
import com.samiti.app.models.Meeting;
import com.samiti.app.models.Member;
import com.samiti.app.repositories.ContentRepository;
import com.samiti.app.repositories.MemberRepository;
import com.samiti.app.utils.BottomNavHelper;
import com.samiti.app.utils.NotificationHelper;
import com.samiti.app.utils.SessionManager;
import java.util.List;
import java.util.Locale;

public class MemberDashboardActivity extends BaseActivity {

    private SwipeRefreshLayout swipeRefresh;
    private ImageView ivMemberPhoto;
    private TextView tvMemberName, tvMembershipNumber, tvStatusBadge, tvMemberDetails;
    private TextView tvNoticeTitle, tvNoticeBody, tvMeetingTitle, tvMeetingDetails, tvChandaTile;
    private View cardLatestNotice, cardNextMeeting;
    private MaterialButton btnCompleteRegistration, btnViewCard, btnRequestCorrection, btnGoToLogin, btnLogout;

    private SessionManager session;
    private MemberRepository memberRepository;
    private ContentRepository contentRepository;
    private CommitteeAdapter committeeAdapter;
    private Member currentMember;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_dashboard);

        session = new SessionManager(this);
        memberRepository = new MemberRepository(this);
        contentRepository = new ContentRepository(this);

        swipeRefresh = findViewById(R.id.swipeRefresh);
        ivMemberPhoto = findViewById(R.id.ivMemberPhoto);
        tvMemberName = findViewById(R.id.tvMemberName);
        tvMembershipNumber = findViewById(R.id.tvMembershipNumber);
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        tvMemberDetails = findViewById(R.id.tvMemberDetails);

        cardLatestNotice = findViewById(R.id.cardLatestNotice);
        tvNoticeTitle = findViewById(R.id.tvNoticeTitle);
        tvNoticeBody = findViewById(R.id.tvNoticeBody);
        cardNextMeeting = findViewById(R.id.cardNextMeeting);
        tvMeetingTitle = findViewById(R.id.tvMeetingTitle);
        tvMeetingDetails = findViewById(R.id.tvMeetingDetails);
        tvChandaTile = findViewById(R.id.tvChandaTile);

        btnCompleteRegistration = findViewById(R.id.btnCompleteRegistration);
        btnViewCard = findViewById(R.id.btnViewCard);
        btnRequestCorrection = findViewById(R.id.btnRequestCorrection);
        btnGoToLogin = findViewById(R.id.btnGoToLogin);
        btnLogout = findViewById(R.id.btnLogout);

        RecyclerView rvCommittee = findViewById(R.id.recyclerHomeCommittee);
        rvCommittee.setLayoutManager(new LinearLayoutManager(this));
        committeeAdapter = new CommitteeAdapter();
        rvCommittee.setAdapter(committeeAdapter);

        swipeRefresh.setOnRefreshListener(this::loadAllHomeData);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        BottomNavHelper.setup(this, bottomNav, R.id.nav_home, session.isAdmin());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
        }
        NotificationHelper.scheduleMeetingSync(this);

        findViewById(R.id.btnHeaderSettings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
        btnGoToLogin.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
        btnCompleteRegistration.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterMemberActivity.class)));

        btnViewCard.setOnClickListener(v -> {
            if (currentMember == null || !"APPROVED".equals(currentMember.status)) {
                Toast.makeText(this, "Digital card is available after admin approval.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, DigitalCardActivity.class);
            intent.putExtra("member", currentMember);
            startActivity(intent);
        });

        findViewById(R.id.tileNotices).setOnClickListener(v ->
                startActivity(new Intent(this, AnnouncementsActivity.class)));
        findViewById(R.id.tileMeetings).setOnClickListener(v ->
                startActivity(new Intent(this, MeetingsActivity.class)));
        findViewById(R.id.tileFinance).setOnClickListener(v ->
                startActivity(new Intent(this, FinanceActivity.class)));
        findViewById(R.id.tileGallery).setOnClickListener(v ->
                startActivity(new Intent(this, GalleryActivity.class)));
        findViewById(R.id.tileVerifyQr).setOnClickListener(v ->
                startActivity(new Intent(this, VerifyMemberActivity.class)));
        findViewById(R.id.tileSupport).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.tvViewAllCommittee).setOnClickListener(v ->
                startActivity(new Intent(this, CommitteeActivity.class)));

        btnRequestCorrection.setOnClickListener(v -> showCorrectionDialog());

        btnLogout.setOnClickListener(v -> {
            session.clearSession();
            loadAllHomeData();
        });

        loadAllHomeData();
    }

    private void loadAllHomeData() {
        loadProfile();
        loadPublicSections();
    }

    private void loadProfile() {
        if (!session.isLoggedIn()) {
            swipeRefresh.setRefreshing(false);
            tvMemberName.setText(getString(R.string.samiti_hindi_name));
            tvMembershipNumber.setText(getString(R.string.samiti_full_name));
            tvStatusBadge.setText("OFFICIAL PORTAL");
            tvMemberDetails.setText("Browse Samiti Members, Chanda/Kharch, Gallery & Meetings below. Login or Register to get your Digital Membership Card.");
            ivMemberPhoto.setImageResource(R.drawable.samiti_logo);
            btnGoToLogin.setVisibility(View.VISIBLE);
            btnCompleteRegistration.setVisibility(View.GONE);
            btnViewCard.setVisibility(View.GONE);
            btnRequestCorrection.setVisibility(View.GONE);
            btnLogout.setVisibility(View.GONE);
            return;
        }

        btnGoToLogin.setVisibility(View.GONE);
        btnLogout.setVisibility(View.VISIBLE);
        swipeRefresh.setRefreshing(true);
        memberRepository.getOwnMember(session.getUserId(), new MemberRepository.DataCallback<Member>() {
            @Override
            public void onSuccess(Member member) {
                swipeRefresh.setRefreshing(false);
                currentMember = member;
                if (member == null) {
                    tvMemberName.setText(session.getEmail());
                    tvMembershipNumber.setText("Not Registered Yet");
                    tvStatusBadge.setText("UNREGISTERED");
                    tvMemberDetails.setText("Please complete your Samiti membership registration.");
                    btnCompleteRegistration.setVisibility(View.VISIBLE);
                    btnViewCard.setVisibility(View.GONE);
                    btnRequestCorrection.setVisibility(View.GONE);
                    return;
                }

                btnCompleteRegistration.setVisibility(View.GONE);
                btnViewCard.setVisibility(View.VISIBLE);
                btnRequestCorrection.setVisibility(View.VISIBLE);

                tvMemberName.setText(member.fullName);
                tvMembershipNumber.setText(member.membershipNumber != null ? member.membershipNumber : "Awaiting Approval");
                tvStatusBadge.setText(member.status);

                int colorRes = R.color.status_pending;
                if ("APPROVED".equals(member.status)) colorRes = R.color.status_approved;
                else if ("REJECTED".equals(member.status)) colorRes = R.color.status_rejected;
                else if ("SUSPENDED".equals(member.status)) colorRes = R.color.status_suspended;
                tvStatusBadge.getBackground().setTint(ContextCompat.getColor(MemberDashboardActivity.this, colorRes));

                String details = "Guardian: " + member.guardianName
                        + "\nMobile: " + member.mobileNumber
                        + "\nVillage: " + member.village + ", " + member.district;
                tvMemberDetails.setText(details);

                Glide.with(MemberDashboardActivity.this)
                        .load(member.photoUrl)
                        .placeholder(R.drawable.samiti_logo)
                        .into(ivMemberPhoto);
            }

            @Override
            public void onError(String message) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(MemberDashboardActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadPublicSections() {
        contentRepository.getCommitteeMembers(new MemberRepository.DataCallback<List<CommitteeMember>>() {
            @Override
            public void onSuccess(List<CommitteeMember> data) {
                committeeAdapter.setItems(data);
            }

            @Override
            public void onError(String message) {}
        });

        contentRepository.getAnnouncements(new MemberRepository.DataCallback<List<Announcement>>() {
            @Override
            public void onSuccess(List<Announcement> data) {
                if (data != null && !data.isEmpty()) {
                    Announcement latest = data.get(0);
                    cardLatestNotice.setVisibility(View.VISIBLE);
                    tvNoticeTitle.setText("📢 " + latest.title);
                    tvNoticeBody.setText(latest.body);
                }
            }

            @Override
            public void onError(String message) {}
        });

        contentRepository.getMeetings(new MemberRepository.DataCallback<List<Meeting>>() {
            @Override
            public void onSuccess(List<Meeting> data) {
                if (data != null && !data.isEmpty()) {
                    Meeting next = data.get(0);
                    cardNextMeeting.setVisibility(View.VISIBLE);
                    tvMeetingTitle.setText("📅 " + next.title);
                    tvMeetingDetails.setText(next.meetingDate + " • " + next.meetingTime + " • " + next.venue);
                }
            }

            @Override
            public void onError(String message) {}
        });

        contentRepository.getFinanceRecords(new MemberRepository.DataCallback<List<FinanceRecord>>() {
            @Override
            public void onSuccess(List<FinanceRecord> data) {
                double chanda = 0, kharch = 0;
                for (FinanceRecord r : data) {
                    if ("CHANDA".equals(r.recordType)) chanda += r.amount;
                    else kharch += r.amount;
                }
                tvChandaTile.setText(String.format(Locale.US, "Balance: ₹%.0f", chanda - kharch));
            }

            @Override
            public void onError(String message) {}
        });
    }

    private void showCorrectionDialog() {
        if (currentMember == null) return;
        EditText input = new EditText(this);
        input.setHint("Describe requested correction (e.g., Village, Mobile)");
        new AlertDialog.Builder(this)
                .setTitle(R.string.btn_request_correction)
                .setView(input)
                .setPositiveButton("Submit", (d, w) -> {
                    String text = input.getText().toString().trim();
                    if (text.isEmpty()) return;
                    memberRepository.submitCorrectionRequest(currentMember.id, session.getUserId(), text,
                            new MemberRepository.DataCallback<Boolean>() {
                                @Override
                                public void onSuccess(Boolean data) {
                                    Toast.makeText(MemberDashboardActivity.this,
                                            "Correction request submitted.", Toast.LENGTH_SHORT).show();
                                }

                                @Override
                                public void onError(String message) {
                                    Toast.makeText(MemberDashboardActivity.this, message, Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
