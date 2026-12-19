package com.samiti.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.samiti.app.R;
import com.samiti.app.adapters.FinanceAdapter;
import com.samiti.app.models.FinanceRecord;
import com.samiti.app.repositories.ContentRepository;
import com.samiti.app.repositories.MemberRepository;
import com.samiti.app.utils.BottomNavHelper;
import com.samiti.app.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FinanceActivity extends BaseActivity {

    private FinanceAdapter adapter;
    private ContentRepository contentRepository;
    private SessionManager session;
    private ProgressBar progressBar, progressFinanceRatio;
    private TextView tvEmpty, tvTotalChanda, tvTotalKharch, tvBalance;
    private List<FinanceRecord> allRecords = new ArrayList<>();
    private String selectedFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finance);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        session = new SessionManager(this);
        contentRepository = new ContentRepository(this);
        progressBar = findViewById(R.id.progressBar);
        progressFinanceRatio = findViewById(R.id.progressFinanceRatio);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTotalChanda = findViewById(R.id.tvTotalChanda);
        tvTotalKharch = findViewById(R.id.tvTotalKharch);
        tvBalance = findViewById(R.id.tvBalance);

        ChipGroup chipGroup = findViewById(R.id.chipGroupFinance);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipChanda) selectedFilter = "CHANDA";
            else if (id == R.id.chipKharch) selectedFilter = "KHARCH";
            else selectedFilter = "ALL";
            applyFilter();
        });

        boolean isAdmin = session.isAdmin() || getIntent().getBooleanExtra("isAdmin", false);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        BottomNavHelper.setup(this, bottomNav, R.id.nav_finance, isAdmin);

        RecyclerView rv = findViewById(R.id.recyclerFinance);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FinanceAdapter(item -> {
            if (isAdmin) showAdminOptions(item);
        });
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        if (isAdmin) {
            fab.setVisibility(View.VISIBLE);
            fab.setOnClickListener(v -> showAddOrEditDialog(null));
        }

        loadFinance();
    }

    private void loadFinance() {
        progressBar.setVisibility(View.VISIBLE);
        contentRepository.getFinanceRecords(new MemberRepository.DataCallback<List<FinanceRecord>>() {
            @Override
            public void onSuccess(List<FinanceRecord> data) {
                progressBar.setVisibility(View.GONE);
                allRecords = data;
                applyFilter();

                double chanda = 0, kharch = 0;
                for (FinanceRecord r : data) {
                    if ("CHANDA".equals(r.recordType)) chanda += r.amount;
                    else kharch += r.amount;
                }
                tvTotalChanda.setText(String.format(Locale.US, "₹%.0f", chanda));
                tvTotalKharch.setText(String.format(Locale.US, "₹%.0f", kharch));
                tvBalance.setText(String.format(Locale.US, "₹%.0f", chanda - kharch));

                double total = chanda + kharch;
                int pct = total > 0 ? (int) ((chanda / total) * 100) : 100;
                progressFinanceRatio.setProgress(pct);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(FinanceActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilter() {
        List<FinanceRecord> filtered = new ArrayList<>();
        for (FinanceRecord r : allRecords) {
            if ("ALL".equals(selectedFilter) || selectedFilter.equals(r.recordType)) {
                filtered.add(r);
            }
        }
        adapter.setItems(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showAdminOptions(FinanceRecord item) {
        new AlertDialog.Builder(this)
                .setTitle(item.title)
                .setItems(new String[]{"Edit Entry", "Delete Entry"}, (d, which) -> {
                    if (which == 0) showAddOrEditDialog(item);
                    else confirmDelete(item);
                })
                .show();
    }

    private void confirmDelete(FinanceRecord item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Entry?")
                .setMessage(item.title + " (₹" + item.amount + ")")
                .setPositiveButton("Delete", (d, w) -> contentRepository.deleteFinanceRecord(item.id,
                        new MemberRepository.DataCallback<Boolean>() {
                            @Override public void onSuccess(Boolean ok) { loadFinance(); }
                            @Override public void onError(String msg) {
                                Toast.makeText(FinanceActivity.this, msg, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddOrEditDialog(FinanceRecord existing) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        RadioGroup rg = new RadioGroup(this);
        rg.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton rbChanda = new RadioButton(this);
        rbChanda.setText("चंदा (Chanda)");
        RadioButton rbKharch = new RadioButton(this);
        rbKharch.setText("खर्च (Kharch)");
        if (existing != null && "KHARCH".equals(existing.recordType)) rbKharch.setChecked(true);
        else rbChanda.setChecked(true);
        rg.addView(rbChanda);
        rg.addView(rbKharch);
        layout.addView(rg);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Title / Description");
        if (existing != null) etTitle.setText(existing.title);
        layout.addView(etTitle);

        EditText etPerson = new EditText(this);
        etPerson.setHint("Donor / Payee Name");
        if (existing != null) etPerson.setText(existing.personName);
        layout.addView(etPerson);

        EditText etAmount = new EditText(this);
        etAmount.setHint("Amount (₹)");
        etAmount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        if (existing != null) etAmount.setText(String.valueOf((int) existing.amount));
        layout.addView(etAmount);

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        EditText etDate = new EditText(this);
        etDate.setText(existing != null ? existing.recordDate : today);
        etDate.setHint("Date (YYYY-MM-DD)");
        layout.addView(etDate);

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? getString(R.string.btn_add_finance) : "Edit Entry")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String type = rbChanda.isChecked() ? "CHANDA" : "KHARCH";
                    String title = etTitle.getText().toString().trim();
                    String person = etPerson.getText().toString().trim();
                    String amtStr = etAmount.getText().toString().trim();
                    String date = etDate.getText().toString().trim();
                    if (title.isEmpty() || amtStr.isEmpty()) return;
                    double amount = Double.parseDouble(amtStr);
                    if (existing == null) {
                        contentRepository.createFinanceRecord(type, title, person, amount, date, "", session.getUserId(),
                                new MemberRepository.DataCallback<FinanceRecord>() {
                                    @Override public void onSuccess(FinanceRecord data) { loadFinance(); }
                                    @Override public void onError(String message) {
                                        Toast.makeText(FinanceActivity.this, message, Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        contentRepository.updateFinanceRecord(existing.id, type, title, person, amount, date,
                                new MemberRepository.DataCallback<Boolean>() {
                                    @Override public void onSuccess(Boolean ok) { loadFinance(); }
                                    @Override public void onError(String message) {
                                        Toast.makeText(FinanceActivity.this, message, Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
