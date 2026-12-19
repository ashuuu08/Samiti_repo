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
import com.samiti.app.adapters.MeetingAdapter;
import com.samiti.app.models.Meeting;
import com.samiti.app.repositories.ContentRepository;
import com.samiti.app.repositories.MemberRepository;
import com.samiti.app.utils.BottomNavHelper;
import com.samiti.app.utils.NotificationHelper;
import com.samiti.app.utils.SessionManager;
import java.util.List;

public class MeetingsActivity extends BaseActivity {

    private MeetingAdapter adapter;
    private ContentRepository contentRepository;
    private SessionManager session;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meetings);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        contentRepository = new ContentRepository(this);
        session = new SessionManager(this);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        boolean isAdmin = session.isAdmin() || getIntent().getBooleanExtra("isAdmin", false);

        RecyclerView rv = findViewById(R.id.recyclerMeetings);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MeetingAdapter(item -> {
            if (isAdmin) showAdminOptions(item);
        });
        rv.setAdapter(adapter);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        BottomNavHelper.setup(this, bottomNav, R.id.nav_home, isAdmin);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        if (isAdmin) {
            fab.setVisibility(View.VISIBLE);
            fab.setOnClickListener(v -> showAddOrEditDialog(null));
        }

        loadMeetings();
    }

    private void loadMeetings() {
        progressBar.setVisibility(View.VISIBLE);
        contentRepository.getMeetings(new MemberRepository.DataCallback<List<Meeting>>() {
            @Override
            public void onSuccess(List<Meeting> data) {
                progressBar.setVisibility(View.GONE);
                adapter.setItems(data);
                tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MeetingsActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAdminOptions(Meeting item) {
        new AlertDialog.Builder(this)
                .setTitle(item.title)
                .setItems(new String[]{"Edit", "Delete"}, (d, which) -> {
                    if (which == 0) showAddOrEditDialog(item);
                    else confirmDelete(item);
                })
                .show();
    }

    private void confirmDelete(Meeting item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Meeting?")
                .setMessage(item.title)
                .setPositiveButton("Delete", (d, w) -> contentRepository.deleteMeeting(item.id,
                        new MemberRepository.DataCallback<Boolean>() {
                            @Override public void onSuccess(Boolean ok) { loadMeetings(); }
                            @Override public void onError(String msg) {
                                Toast.makeText(MeetingsActivity.this, msg, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddOrEditDialog(Meeting existing) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Meeting Title");
        if (existing != null) etTitle.setText(existing.title);
        layout.addView(etTitle);

        EditText etDate = new EditText(this);
        etDate.setHint("Date (YYYY-MM-DD)");
        if (existing != null) etDate.setText(existing.meetingDate);
        layout.addView(etDate);

        EditText etTime = new EditText(this);
        etTime.setHint("Time (e.g., 10:00 AM)");
        if (existing != null) etTime.setText(existing.meetingTime);
        layout.addView(etTime);

        EditText etVenue = new EditText(this);
        etVenue.setHint("Venue (e.g., Pasla Bhavan)");
        if (existing != null) etVenue.setText(existing.venue);
        layout.addView(etVenue);

        EditText etAgenda = new EditText(this);
        etAgenda.setHint("Agenda");
        if (existing != null) etAgenda.setText(existing.agenda);
        layout.addView(etAgenda);

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Schedule Meeting" : "Edit Meeting")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String date = etDate.getText().toString().trim();
                    String time = etTime.getText().toString().trim();
                    String venue = etVenue.getText().toString().trim();
                    String agenda = etAgenda.getText().toString().trim();
                    if (title.isEmpty() || date.isEmpty()) return;
                    if (existing == null) {
                        contentRepository.createMeeting(title, agenda, date, time, venue, session.getUserId(),
                                new MemberRepository.DataCallback<Meeting>() {
                                    @Override
                                    public void onSuccess(Meeting data) {
                                        NotificationHelper.showMeetingNotification(
                                                MeetingsActivity.this,
                                                "बैठक सूचना: " + data.title,
                                                data.meetingDate + " • " + data.meetingTime + " • " + data.venue,
                                                (int) System.currentTimeMillis()
                                        );
                                        loadMeetings();
                                    }

                                    @Override
                                    public void onError(String message) {
                                        Toast.makeText(MeetingsActivity.this, message, Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        contentRepository.updateMeeting(existing.id, title, agenda, date, time, venue,
                                new MemberRepository.DataCallback<Boolean>() {
                                    @Override public void onSuccess(Boolean ok) { loadMeetings(); }
                                    @Override public void onError(String message) {
                                        Toast.makeText(MeetingsActivity.this, message, Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
