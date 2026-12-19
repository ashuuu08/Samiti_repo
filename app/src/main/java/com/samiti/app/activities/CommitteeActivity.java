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
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.samiti.app.R;
import com.samiti.app.adapters.CommitteeAdapter;
import com.samiti.app.models.CommitteeMember;
import com.samiti.app.repositories.ContentRepository;
import com.samiti.app.repositories.MemberRepository;
import com.samiti.app.utils.BottomNavHelper;
import com.samiti.app.utils.SessionManager;
import com.samiti.app.utils.UiHelper;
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

        TextInputEditText etName = UiHelper.addField(this, layout, "Member Name", existing != null ? existing.fullName : "", 0);
        TextInputEditText etPad = UiHelper.addField(this, layout, "Pad / Designation (e.g., अध्यक्ष)", existing != null ? existing.designation : "", 0);
        TextInputEditText etVillage = UiHelper.addField(this, layout, "Village", existing != null && existing.village != null ? existing.village : "Pasla", 0);
        TextInputEditText etMobile = UiHelper.addField(this, layout, "Mobile Number", existing != null && existing.mobileNumber != null ? existing.mobileNumber : "", android.text.InputType.TYPE_CLASS_PHONE);
        TextInputEditText etOrder = UiHelper.addField(this, layout, "Display Order (1 = top)", existing != null ? String.valueOf(existing.displayOrder) : "1", android.text.InputType.TYPE_CLASS_NUMBER);

        final BottomSheetDialog[] holder = new BottomSheetDialog[1];
        holder[0] = UiHelper.createSheet(this,
                existing == null ? getString(R.string.btn_add_committee) : "Edit Member & Pad",
                layout, "Save", v -> {
                    String name = etName.getText() != null ? etName.getText().toString().trim() : "";
                    String pad = etPad.getText() != null ? etPad.getText().toString().trim() : "";
                    String village = etVillage.getText() != null ? etVillage.getText().toString().trim() : "";
                    String mobile = etMobile.getText() != null ? etMobile.getText().toString().trim() : "";
                    String orderStr = etOrder.getText() != null ? etOrder.getText().toString().trim() : "10";
                    if (name.isEmpty() || pad.isEmpty()) return;
                    holder[0].dismiss();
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
                });
        holder[0].show();
    }
}
