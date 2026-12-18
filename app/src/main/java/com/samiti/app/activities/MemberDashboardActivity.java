package com.samiti.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.samiti.app.R;
import com.samiti.app.models.Member;
import com.samiti.app.repositories.MemberRepository;
import com.samiti.app.utils.SessionManager;

public class MemberDashboardActivity extends BaseActivity {

    private SwipeRefreshLayout swipeRefresh;
    private ImageView ivMemberPhoto;
    private TextView tvMemberName, tvMembershipNumber, tvStatusBadge, tvMemberDetails;
    private MaterialButton btnCompleteRegistration, btnViewCard, btnRequestCorrection;

    private SessionManager session;
    private MemberRepository memberRepository;
    private Member currentMember;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_dashboard);

        session = new SessionManager(this);
        memberRepository = new MemberRepository(this);

        swipeRefresh = findViewById(R.id.swipeRefresh);
        ivMemberPhoto = findViewById(R.id.ivMemberPhoto);
        tvMemberName = findViewById(R.id.tvMemberName);
        tvMembershipNumber = findViewById(R.id.tvMembershipNumber);
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        tvMemberDetails = findViewById(R.id.tvMemberDetails);
        btnCompleteRegistration = findViewById(R.id.btnCompleteRegistration);
        btnViewCard = findViewById(R.id.btnViewCard);
        btnRequestCorrection = findViewById(R.id.btnRequestCorrection);

        swipeRefresh.setOnRefreshListener(this::loadProfile);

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

        findViewById(R.id.btnAnnouncements).setOnClickListener(v ->
                startActivity(new Intent(this, AnnouncementsActivity.class)));

        findViewById(R.id.btnMeetings).setOnClickListener(v ->
                startActivity(new Intent(this, MeetingsActivity.class)));

        btnRequestCorrection.setOnClickListener(v -> showCorrectionDialog());

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.clearSession();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        loadProfile();
    }

    private void loadProfile() {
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
                        + "\nVillage: " + member.village + ", " + member.district
                        + "\nJoining Date: " + member.joiningDate;
                tvMemberDetails.setText(details);

                Glide.with(MemberDashboardActivity.this)
                        .load(member.photoUrl)
                        .placeholder(R.drawable.ic_person_placeholder)
                        .into(ivMemberPhoto);
            }

            @Override
            public void onError(String message) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(MemberDashboardActivity.this, message, Toast.LENGTH_SHORT).show();
            }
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
