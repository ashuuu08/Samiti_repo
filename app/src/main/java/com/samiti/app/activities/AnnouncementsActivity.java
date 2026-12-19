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
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.samiti.app.R;
import com.samiti.app.adapters.AnnouncementAdapter;
import com.samiti.app.models.Announcement;
import com.samiti.app.repositories.ContentRepository;
import com.samiti.app.repositories.MemberRepository;
import com.samiti.app.utils.SessionManager;
import com.samiti.app.utils.UiHelper;
import java.util.List;

public class AnnouncementsActivity extends BaseActivity {

    private AnnouncementAdapter adapter;
    private ContentRepository contentRepository;
    private SessionManager session;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_announcements);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        contentRepository = new ContentRepository(this);
        session = new SessionManager(this);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        boolean isAdmin = session.isAdmin() || getIntent().getBooleanExtra("isAdmin", false);

        RecyclerView rv = findViewById(R.id.recyclerAnnouncements);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AnnouncementAdapter(item -> {
            if (isAdmin) showAdminOptions(item);
        });
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        if (isAdmin) {
            fab.setVisibility(View.VISIBLE);
            fab.setOnClickListener(v -> showAddOrEditDialog(null));
        }

        loadAnnouncements();
    }

    private void loadAnnouncements() {
        progressBar.setVisibility(View.VISIBLE);
        contentRepository.getAnnouncements(new MemberRepository.DataCallback<List<Announcement>>() {
            @Override
            public void onSuccess(List<Announcement> data) {
                progressBar.setVisibility(View.GONE);
                adapter.setItems(data);
                tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AnnouncementsActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAdminOptions(Announcement item) {
        new AlertDialog.Builder(this)
                .setTitle(item.title)
                .setItems(new String[]{"Edit", "Delete"}, (d, which) -> {
                    if (which == 0) showAddOrEditDialog(item);
                    else confirmDelete(item);
                })
                .show();
    }

    private void confirmDelete(Announcement item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Announcement?")
                .setMessage(item.title)
                .setPositiveButton("Delete", (d, w) -> contentRepository.deleteAnnouncement(item.id,
                        new MemberRepository.DataCallback<Boolean>() {
                            @Override public void onSuccess(Boolean ok) { loadAnnouncements(); }
                            @Override public void onError(String msg) {
                                Toast.makeText(AnnouncementsActivity.this, msg, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddOrEditDialog(Announcement existing) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        TextInputEditText etTitle = UiHelper.addField(this, layout, "Title", existing != null ? existing.title : "", 0);
        TextInputEditText etBody = UiHelper.addField(this, layout, "Announcement Details", existing != null ? existing.body : "", 0);

        final BottomSheetDialog[] holder = new BottomSheetDialog[1];
        holder[0] = UiHelper.createSheet(this,
                existing == null ? "New Announcement" : "Edit Announcement",
                layout, "Save", v -> {
                    String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
                    String body = etBody.getText() != null ? etBody.getText().toString().trim() : "";
                    if (title.isEmpty() || body.isEmpty()) return;
                    holder[0].dismiss();
                    if (existing == null) {
                        contentRepository.createAnnouncement(title, body, session.getUserId(),
                                new MemberRepository.DataCallback<Announcement>() {
                                    @Override public void onSuccess(Announcement data) { loadAnnouncements(); }
                                    @Override public void onError(String message) {
                                        Toast.makeText(AnnouncementsActivity.this, message, Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        contentRepository.updateAnnouncement(existing.id, title, body,
                                new MemberRepository.DataCallback<Boolean>() {
                                    @Override public void onSuccess(Boolean ok) { loadAnnouncements(); }
                                    @Override public void onError(String message) {
                                        Toast.makeText(AnnouncementsActivity.this, message, Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                });
        holder[0].show();
    }
}
