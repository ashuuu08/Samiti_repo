package com.samiti.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.samiti.app.R;
import com.samiti.app.adapters.CommitteeAdapter;
import com.samiti.app.models.CommitteeMember;
import com.samiti.app.repositories.ContentRepository;
import com.samiti.app.repositories.MemberRepository;
import com.samiti.app.utils.BottomNavHelper;
import com.samiti.app.utils.SessionManager;
import java.util.List;

public class CommitteeActivity extends BaseActivity {

    private CommitteeAdapter adapter;
    private ContentRepository contentRepository;
    private SessionManager session;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_committee);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        session = new SessionManager(this);
        contentRepository = new ContentRepository(this);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        boolean isAdmin = session.isAdmin() || getIntent().getBooleanExtra("isAdmin", false);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        BottomNavHelper.setup(this, bottomNav, R.id.nav_committee, isAdmin);

        RecyclerView rv = findViewById(R.id.recyclerCommittee);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CommitteeAdapter(item -> {
            if (isAdmin) showAdminOptions(item);
        });
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        if (isAdmin) {
            fab.setVisibility(View.VISIBLE);
            fab.setOnClickListener(v -> showAddOrEditDialog(null));
        }

        loadCommittee();
    }

    private void loadCommittee() {
        progressBar.setVisibility(View.VISIBLE);
        contentRepository.getCommitteeMembers(new MemberRepository.DataCallback<List<CommitteeMember>>() {
            @Override
            public void onSuccess(List<CommitteeMember> data) {
                progressBar.setVisibility(View.GONE);
                adapter.setItems(data);
                tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(CommitteeActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAdminOptions(CommitteeMember item) {
        new AlertDialog.Builder(this)
                .setTitle(item.fullName)
                .setItems(new String[]{"Edit Member & Pad", "Delete Member"}, (d, which) -> {
                    if (which == 0) showAddOrEditDialog(item);
                    else confirmDelete(item);
                })
                .show();
    }

    private void confirmDelete(CommitteeMember item) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Committee Member?")
                .setMessage(item.fullName + " (" + item.designation + ")")
                .setPositiveButton("Delete", (d, w) -> contentRepository.deleteCommitteeMember(item.id,
                        new MemberRepository.DataCallback<Boolean>() {
                            @Override public void onSuccess(Boolean ok) { loadCommittee(); }
                            @Override public void onError(String msg) {
                                Toast.makeText(CommitteeActivity.this, msg, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddOrEditDialog(CommitteeMember existing) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText etName = new EditText(this);
        etName.setHint("Member Name");
        if (existing != null) etName.setText(existing.fullName);
        layout.addView(etName);

        EditText etPad = new EditText(this);
        etPad.setHint("Pad / Designation (e.g., अध्यक्ष, कोषाध्यक्ष)");
        if (existing != null) etPad.setText(existing.designation);
        layout.addView(etPad);

        EditText etVillage = new EditText(this);
        etVillage.setText(existing != null && existing.village != null ? existing.village : "Pasla");
        etVillage.setHint("Village");
        layout.addView(etVillage);

        EditText etMobile = new EditText(this);
        etMobile.setHint("Mobile Number");
        if (existing != null && existing.mobileNumber != null) etMobile.setText(existing.mobileNumber);
        layout.addView(etMobile);

        EditText etOrder = new EditText(this);
        etOrder.setText(existing != null ? String.valueOf(existing.displayOrder) : "1");
        etOrder.setHint("Display Order (1 = top)");
        etOrder.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etOrder);

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? getString(R.string.btn_add_committee) : "Edit Member & Pad")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    String pad = etPad.getText().toString().trim();
                    String village = etVillage.getText().toString().trim();
                    String mobile = etMobile.getText().toString().trim();
                    String orderStr = etOrder.getText().toString().trim();
                    if (name.isEmpty() || pad.isEmpty()) return;
                    int order = orderStr.isEmpty() ? 10 : Integer.parseInt(orderStr);
                    if (existing == null) {
                        contentRepository.createCommitteeMember(name, pad, mobile, village, "", order, session.getUserId(),
                                new MemberRepository.DataCallback<CommitteeMember>() {
                                    @Override public void onSuccess(CommitteeMember data) { loadCommittee(); }
                                    @Override public void onError(String message) {
                                        Toast.makeText(CommitteeActivity.this, message, Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        contentRepository.updateCommitteeMember(existing.id, name, pad, mobile, village, order,
                                new MemberRepository.DataCallback<Boolean>() {
                                    @Override public void onSuccess(Boolean ok) { loadCommittee(); }
                                    @Override public void onError(String message) {
                                        Toast.makeText(CommitteeActivity.this, message, Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
