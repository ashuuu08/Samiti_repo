package com.samiti.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.samiti.app.R;
import com.samiti.app.models.Member;
import com.samiti.app.repositories.MemberRepository;
import java.util.HashMap;
import java.util.Map;

public class MemberDetailActivity extends BaseActivity {

    private Member member;
    private MemberRepository memberRepository;
    private ProgressBar progressBar;
    private TextView tvName, tvMembershipNo, tvFullInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        member = (Member) getIntent().getSerializableExtra("member");
        if (member == null) {
            finish();
            return;
        }

        memberRepository = new MemberRepository(this);
        progressBar = findViewById(R.id.progressBar);
        tvName = findViewById(R.id.tvName);
        tvMembershipNo = findViewById(R.id.tvMembershipNo);
        tvFullInfo = findViewById(R.id.tvFullInfo);

        ImageView ivPhoto = findViewById(R.id.ivPhoto);
        Glide.with(this).load(member.photoUrl).placeholder(R.drawable.ic_person_placeholder).into(ivPhoto);

        renderMember();

        findViewById(R.id.btnApprove).setOnClickListener(v -> approveMember());
        findViewById(R.id.btnReject).setOnClickListener(v -> updateStatus("REJECTED"));
        findViewById(R.id.btnSuspend).setOnClickListener(v -> updateStatus("SUSPENDED"));
        findViewById(R.id.btnEdit).setOnClickListener(v -> showEditDialog());
    }

    private void renderMember() {
        tvName.setText(member.fullName);
        tvMembershipNo.setText(member.membershipNumber != null ? member.membershipNumber : "Not Assigned");
        String info = "Status: " + member.status
                + "\nGuardian: " + member.guardianName
                + "\nMobile: " + member.mobileNumber
                + "\nDOB: " + member.dateOfBirth
                + "\nGender: " + member.gender
                + "\nVillage: " + member.village
                + "\nDistrict: " + member.district
                + "\nState: " + member.state
                + "\nAddress: " + member.fullAddress
                + "\nJoining Date: " + member.joiningDate;
        tvFullInfo.setText(info);
    }

    private void approveMember() {
        progressBar.setVisibility(View.VISIBLE);
        memberRepository.approveMember(member.id, new MemberRepository.DataCallback<Member>() {
            @Override
            public void onSuccess(Member updated) {
                progressBar.setVisibility(View.GONE);
                member = updated;
                renderMember();
                Toast.makeText(MemberDetailActivity.this,
                        "Approved! Membership No: " + updated.membershipNumber, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MemberDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateStatus(String status) {
        progressBar.setVisibility(View.VISIBLE);
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);
        memberRepository.updateMember(member.id, updates, new MemberRepository.DataCallback<Member>() {
            @Override
            public void onSuccess(Member updated) {
                progressBar.setVisibility(View.GONE);
                member = updated;
                renderMember();
                Toast.makeText(MemberDetailActivity.this, "Status updated to " + status, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MemberDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showEditDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText etName = new EditText(this);
        etName.setText(member.fullName);
        etName.setHint("Full Name");
        layout.addView(etName);

        EditText etVillage = new EditText(this);
        etVillage.setText(member.village);
        etVillage.setHint("Village");
        layout.addView(etVillage);

        EditText etAddress = new EditText(this);
        etAddress.setText(member.fullAddress);
        etAddress.setHint("Full Address");
        layout.addView(etAddress);

        new AlertDialog.Builder(this)
                .setTitle(R.string.btn_edit_member)
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("full_name", etName.getText().toString().trim());
                    updates.put("village", etVillage.getText().toString().trim());
                    updates.put("full_address", etAddress.getText().toString().trim());
                    progressBar.setVisibility(View.VISIBLE);
                    memberRepository.updateMember(member.id, updates, new MemberRepository.DataCallback<Member>() {
                        @Override
                        public void onSuccess(Member updated) {
                            progressBar.setVisibility(View.GONE);
                            member = updated;
                            renderMember();
                            Toast.makeText(MemberDetailActivity.this, "Member updated", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String message) {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(MemberDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
