package com.samiti.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.samiti.app.R;
import com.samiti.app.models.VerificationResult;
import com.samiti.app.repositories.MemberRepository;

public class VerifyMemberActivity extends BaseActivity {

    private View cardResult;
    private TextView tvError, tvVerifyName, tvVerifyNumber, tvVerifyVillage, tvVerifyStatus;
    private ImageView ivVerifyPhoto;
    private ProgressBar progressBar;
    private MemberRepository memberRepository;

    private final ActivityResultLauncher<ScanOptions> barcodeLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() == null) {
                    finish();
                    return;
                }
                handleScannedPayload(result.getContents());
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_member);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        memberRepository = new MemberRepository(this);
        cardResult = findViewById(R.id.cardResult);
        tvError = findViewById(R.id.tvError);
        tvVerifyName = findViewById(R.id.tvVerifyName);
        tvVerifyNumber = findViewById(R.id.tvVerifyNumber);
        tvVerifyVillage = findViewById(R.id.tvVerifyVillage);
        tvVerifyStatus = findViewById(R.id.tvVerifyStatus);
        ivVerifyPhoto = findViewById(R.id.ivVerifyPhoto);
        progressBar = findViewById(R.id.progressBar);

        ScanOptions options = new ScanOptions();
        options.setPrompt("Scan Samiti Membership QR Code");
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        barcodeLauncher.launch(options);
    }

    private void handleScannedPayload(String raw) {
        String token = raw.startsWith("SAMITI_VERIFY:") ? raw.substring("SAMITI_VERIFY:".length()) : raw;
        progressBar.setVisibility(View.VISIBLE);
        memberRepository.verifyByToken(token.trim(), new MemberRepository.DataCallback<VerificationResult>() {
            @Override
            public void onSuccess(VerificationResult res) {
                progressBar.setVisibility(View.GONE);
                cardResult.setVisibility(View.VISIBLE);
                tvVerifyName.setText(res.fullName);
                tvVerifyNumber.setText(res.membershipNumber);
                tvVerifyVillage.setText("Village: " + res.village);
                tvVerifyStatus.setText("Status: " + res.status);
                Glide.with(VerifyMemberActivity.this)
                        .load(res.photoUrl)
                        .placeholder(R.drawable.ic_person_placeholder)
                        .into(ivVerifyPhoto);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                tvError.setVisibility(View.VISIBLE);
                tvError.setText(message);
            }
        });
    }
}
