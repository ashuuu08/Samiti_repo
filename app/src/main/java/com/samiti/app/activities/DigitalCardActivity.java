package com.samiti.app.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.samiti.app.R;
import com.samiti.app.models.Member;
import com.samiti.app.utils.CardExporter;
import com.samiti.app.utils.QrCodeGenerator;
import java.io.File;

public class DigitalCardActivity extends BaseActivity {

    private View cardView;
    private Member member;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_digital_card);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        member = (Member) getIntent().getSerializableExtra("member");
        if (member == null) {
            finish();
            return;
        }

        cardView = findViewById(R.id.membershipCardView);
        ImageView ivCardPhoto = findViewById(R.id.ivCardPhoto);
        ImageView ivQrCode = findViewById(R.id.ivQrCode);
        TextView tvCardName = findViewById(R.id.tvCardName);
        TextView tvCardNumber = findViewById(R.id.tvCardNumber);
        TextView tvCardVillage = findViewById(R.id.tvCardVillage);
        TextView tvCardJoining = findViewById(R.id.tvCardJoining);
        TextView tvCardStatus = findViewById(R.id.tvCardStatus);

        tvCardName.setText(member.fullName);
        tvCardNumber.setText(member.membershipNumber);
        tvCardVillage.setText("Village: " + member.village);
        tvCardJoining.setText("Joined: " + member.joiningDate);
        tvCardStatus.setText(member.status);

        int colorRes = "APPROVED".equals(member.status) ? R.color.status_approved : R.color.status_suspended;
        tvCardStatus.getBackground().setTint(ContextCompat.getColor(this, colorRes));

        Glide.with(this).load(member.photoUrl).placeholder(R.drawable.ic_person_placeholder).into(ivCardPhoto);

        // Privacy-safe QR payload: contains only verification_token UUID
        String qrPayload = "SAMITI_VERIFY:" + member.verificationToken;
        Bitmap qrBitmap = QrCodeGenerator.generateQrBitmap(qrPayload, 400);
        if (qrBitmap != null) {
            ivQrCode.setImageBitmap(qrBitmap);
        }

        String fileName = "SamitiCard_" + (member.membershipNumber != null ? member.membershipNumber : "member");

        findViewById(R.id.btnSaveImage).setOnClickListener(v -> {
            try {
                File f = CardExporter.saveAsPng(this, cardView, fileName);
                Toast.makeText(this, "Saved: " + f.getAbsolutePath(), Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnSavePdf).setOnClickListener(v -> {
            try {
                File f = CardExporter.saveAsPdf(this, cardView, fileName);
                Toast.makeText(this, "PDF Saved: " + f.getAbsolutePath(), Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "PDF failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnShareCard).setOnClickListener(v -> {
            try {
                File f = CardExporter.saveAsPng(this, cardView, fileName);
                CardExporter.shareFile(this, f, "image/png");
            } catch (Exception e) {
                Toast.makeText(this, "Share failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
