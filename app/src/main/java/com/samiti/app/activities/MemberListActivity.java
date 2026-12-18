package com.samiti.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.samiti.app.R;
import com.samiti.app.adapters.MemberAdapter;
import com.samiti.app.models.Member;
import com.samiti.app.repositories.MemberRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MemberListActivity extends BaseActivity {

    private MemberAdapter adapter;
    private MemberRepository memberRepository;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private List<Member> allMembers = new ArrayList<>();
    private String selectedStatus = "ALL";
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_list);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        memberRepository = new MemberRepository(this);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView recyclerView = findViewById(R.id.recyclerMembers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MemberAdapter(member -> {
            Intent intent = new Intent(this, MemberDetailActivity.class);
            intent.putExtra("member", member);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        TextInputEditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase(Locale.ROOT);
                applyFilters();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        ChipGroup chipGroup = findViewById(R.id.chipGroupStatus);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipPending) selectedStatus = "PENDING";
            else if (id == R.id.chipApproved) selectedStatus = "APPROVED";
            else if (id == R.id.chipRejected) selectedStatus = "REJECTED";
            else if (id == R.id.chipSuspended) selectedStatus = "SUSPENDED";
            else selectedStatus = "ALL";
            applyFilters();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMembers();
    }

    private void loadMembers() {
        progressBar.setVisibility(View.VISIBLE);
        memberRepository.getAllMembers(new MemberRepository.DataCallback<List<Member>>() {
            @Override
            public void onSuccess(List<Member> members) {
                progressBar.setVisibility(View.GONE);
                allMembers = members;
                applyFilters();
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MemberListActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilters() {
        List<Member> filtered = new ArrayList<>();
        for (Member m : allMembers) {
            boolean statusMatch = "ALL".equals(selectedStatus) || selectedStatus.equals(m.status);
            boolean queryMatch = searchQuery.isEmpty()
                    || (m.fullName != null && m.fullName.toLowerCase(Locale.ROOT).contains(searchQuery))
                    || (m.mobileNumber != null && m.mobileNumber.contains(searchQuery))
                    || (m.village != null && m.village.toLowerCase(Locale.ROOT).contains(searchQuery))
                    || (m.membershipNumber != null && m.membershipNumber.toLowerCase(Locale.ROOT).contains(searchQuery));
            if (statusMatch && queryMatch) filtered.add(m);
        }
        adapter.setItems(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
