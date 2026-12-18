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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.samiti.app.R;
import com.samiti.app.adapters.FinanceAdapter;
import com.samiti.app.models.FinanceRecord;
import com.samiti.app.repositories.ContentRepository;
import com.samiti.app.repositories.MemberRepository;
import com.samiti.app.utils.BottomNavHelper;
import com.samiti.app.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FinanceActivity extends BaseActivity {

    private FinanceAdapter adapter;
    private ContentRepository contentRepository;
    private SessionManager session;
    private ProgressBar progressBar;
    private TextView tvEmpty, tvTotalChanda, tvTotalKharch, tvBalance;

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
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTotalChanda = findViewById(R.id.tvTotalChanda);
        tvTotalKharch = findViewById(R.id.tvTotalKharch);
        tvBalance = findViewById(R.id.tvBalance);

        boolean isAdmin = session.isAdmin() || getIntent().getBooleanExtra("isAdmin", false);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        BottomNavHelper.setup(this, bottomNav, R.id.nav_finance, isAdmin);

        RecyclerView rv = findViewById(R.id.recyclerFinance);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FinanceAdapter();
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        if (isAdmin) {
            fab.setVisibility(View.VISIBLE);
            fab.setOnClickListener(v -> showAddDialog());
        }

        loadFinance();
    }

    private void loadFinance() {
        progressBar.setVisibility(View.VISIBLE);
        contentRepository.getFinanceRecords(new MemberRepository.DataCallback<List<FinanceRecord>>() {
            @Override
            public void onSuccess(List<FinanceRecord> data) {
                progressBar.setVisibility(View.GONE);
                adapter.setItems(data);
                tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);

                double chanda = 0, kharch = 0;
                for (FinanceRecord r : data) {
                    if ("CHANDA".equals(r.recordType)) chanda += r.amount;
                    else kharch += r.amount;
                }
                tvTotalChanda.setText(String.format(Locale.US, "₹%.0f", chanda));
                tvTotalKharch.setText(String.format(Locale.US, "₹%.0f", kharch));
                tvBalance.setText(String.format(Locale.US, "₹%.0f", chanda - kharch));
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(FinanceActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        RadioGroup rg = new RadioGroup(this);
        rg.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton rbChanda = new RadioButton(this);
        rbChanda.setText("चंदा (Chanda)");
        rbChanda.setChecked(true);
        RadioButton rbKharch = new RadioButton(this);
        rbKharch.setText("खर्च (Kharch)");
        rg.addView(rbChanda);
        rg.addView(rbKharch);
        layout.addView(rg);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Title / Description");
        layout.addView(etTitle);

        EditText etPerson = new EditText(this);
        etPerson.setHint("Donor / Payee Name");
        layout.addView(etPerson);

        EditText etAmount = new EditText(this);
        etAmount.setHint("Amount (₹)");
        etAmount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etAmount);

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        EditText etDate = new EditText(this);
        etDate.setText(today);
        etDate.setHint("Date (YYYY-MM-DD)");
        layout.addView(etDate);

        new AlertDialog.Builder(this)
                .setTitle(R.string.btn_add_finance)
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String type = rbChanda.isChecked() ? "CHANDA" : "KHARCH";
                    String title = etTitle.getText().toString().trim();
                    String person = etPerson.getText().toString().trim();
                    String amtStr = etAmount.getText().toString().trim();
                    String date = etDate.getText().toString().trim();
                    if (title.isEmpty() || amtStr.isEmpty()) return;
                    double amount = Double.parseDouble(amtStr);
                    contentRepository.createFinanceRecord(type, title, person, amount, date, "", session.getUserId(),
                            new MemberRepository.DataCallback<FinanceRecord>() {
                                @Override
                                public void onSuccess(FinanceRecord data) {
                                    loadFinance();
                                }

                                @Override
                                public void onError(String message) {
                                    Toast.makeText(FinanceActivity.this, message, Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
