package com.samiti.app.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.samiti.app.R;
import com.samiti.app.models.Member;
import com.samiti.app.repositories.MemberRepository;
import com.samiti.app.utils.SessionManager;
import com.samiti.app.utils.ValidationUtils;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class RegisterMemberActivity extends BaseActivity {

    private TextInputLayout tilFullName, tilGuardianName, tilMobile, tilDob, tilVillage, tilDistrict, tilState, tilAddress, tilJoiningDate;
    private TextInputEditText etFullName, etGuardianName, etMobile, etDob, etVillage, etDistrict, etState, etAddress, etJoiningDate;
    private RadioGroup rgGender;
    private ImageView ivProfilePhoto;
    private ProgressBar progressBar;

    private byte[] selectedImageBytes;
    private MemberRepository memberRepository;
    private SessionManager session;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::handleImageUri);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_member);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        memberRepository = new MemberRepository(this);
        session = new SessionManager(this);

        tilFullName = findViewById(R.id.tilFullName);
        tilGuardianName = findViewById(R.id.tilGuardianName);
        tilMobile = findViewById(R.id.tilMobile);
        tilDob = findViewById(R.id.tilDob);
        tilVillage = findViewById(R.id.tilVillage);
        tilDistrict = findViewById(R.id.tilDistrict);
        tilState = findViewById(R.id.tilState);
        tilAddress = findViewById(R.id.tilAddress);
        tilJoiningDate = findViewById(R.id.tilJoiningDate);

        etFullName = findViewById(R.id.etFullName);
        etGuardianName = findViewById(R.id.etGuardianName);
        etMobile = findViewById(R.id.etMobile);
        etDob = findViewById(R.id.etDob);
        etVillage = findViewById(R.id.etVillage);
        etDistrict = findViewById(R.id.etDistrict);
        etState = findViewById(R.id.etState);
        etAddress = findViewById(R.id.etAddress);
        etJoiningDate = findViewById(R.id.etJoiningDate);

        rgGender = findViewById(R.id.rgGender);
        ivProfilePhoto = findViewById(R.id.ivProfilePhoto);
        progressBar = findViewById(R.id.progressBar);

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().getTime());
        etJoiningDate.setText(today);

        etDob.setOnClickListener(v -> showDatePicker(etDob));
        etJoiningDate.setOnClickListener(v -> showDatePicker(etJoiningDate));
        findViewById(R.id.btnSelectPhoto).setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        findViewById(R.id.btnSubmitRegistration).setOnClickListener(v -> submitRegistration());
    }

    private void showDatePicker(TextInputEditText target) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            target.setText(formatted);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void handleImageUri(Uri uri) {
        if (uri == null) return;
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            Bitmap original = BitmapFactory.decodeStream(is);
            Bitmap scaled = Bitmap.createScaledBitmap(original, 480, 480, true);
            ivProfilePhoto.setImageBitmap(scaled);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, 80, baos);
            selectedImageBytes = baos.toByteArray();
        } catch (Exception e) {
            Toast.makeText(this, "Unable to read selected image", Toast.LENGTH_SHORT).show();
        }
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void submitRegistration() {
        String fullName = textOf(etFullName);
        String guardian = textOf(etGuardianName);
        String mobile = textOf(etMobile);
        String dob = textOf(etDob);
        String village = textOf(etVillage);
        String district = textOf(etDistrict);
        String state = textOf(etState);
        String address = textOf(etAddress);
        String joining = textOf(etJoiningDate);

        if (!ValidationUtils.isNotEmpty(fullName)) { tilFullName.setError("Required"); return; }
        tilFullName.setError(null);
        if (!ValidationUtils.isNotEmpty(guardian)) { tilGuardianName.setError("Required"); return; }
        tilGuardianName.setError(null);
        if (!ValidationUtils.isValidMobile(mobile)) { tilMobile.setError("Valid 10-digit mobile required"); return; }
        tilMobile.setError(null);
        if (!ValidationUtils.isNotEmpty(dob)) { tilDob.setError("Required"); return; }
        tilDob.setError(null);
        if (!ValidationUtils.isNotEmpty(village)) { tilVillage.setError("Required"); return; }
        tilVillage.setError(null);
        if (!ValidationUtils.isNotEmpty(district)) { tilDistrict.setError("Required"); return; }
        tilDistrict.setError(null);
        if (!ValidationUtils.isNotEmpty(state)) { tilState.setError("Required"); return; }
        tilState.setError(null);
        if (!ValidationUtils.isNotEmpty(address)) { tilAddress.setError("Required"); return; }
        tilAddress.setError(null);
        if (!ValidationUtils.isNotEmpty(joining)) { tilJoiningDate.setError("Required"); return; }
        tilJoiningDate.setError(null);

        if (selectedImageBytes == null) {
            Toast.makeText(this, "Please select a profile photograph", Toast.LENGTH_SHORT).show();
            return;
        }

        int checkedId = rgGender.getCheckedRadioButtonId();
        String gender = checkedId == R.id.rbFemale ? "FEMALE" : (checkedId == R.id.rbOther ? "OTHER" : "MALE");

        progressBar.setVisibility(View.VISIBLE);
        String fileName = session.getUserId() + "_" + System.currentTimeMillis() + ".jpg";

        memberRepository.uploadPhoto(fileName, selectedImageBytes, new MemberRepository.DataCallback<String>() {
            @Override
            public void onSuccess(String photoUrl) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("user_id", session.getUserId());
                payload.put("full_name", fullName);
                payload.put("guardian_name", guardian);
                payload.put("mobile_number", mobile);
                payload.put("date_of_birth", dob);
                payload.put("gender", gender);
                payload.put("village", village);
                payload.put("district", district);
                payload.put("state", state);
                payload.put("full_address", address);
                payload.put("photo_url", photoUrl);
                payload.put("joining_date", joining);
                payload.put("status", "PENDING");

                memberRepository.registerMember(payload, new MemberRepository.DataCallback<Member>() {
                    @Override
                    public void onSuccess(Member member) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(RegisterMemberActivity.this,
                                "Application submitted! Status: PENDING", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(RegisterMemberActivity.this, MemberDashboardActivity.class));
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(RegisterMemberActivity.this, message, Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(RegisterMemberActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
