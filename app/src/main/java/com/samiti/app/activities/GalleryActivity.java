package com.samiti.app.activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.samiti.app.R;
import com.samiti.app.adapters.GalleryAdapter;
import com.samiti.app.models.GalleryItem;
import com.samiti.app.repositories.ContentRepository;
import com.samiti.app.repositories.MemberRepository;
import com.samiti.app.utils.BottomNavHelper;
import com.samiti.app.utils.SessionManager;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GalleryActivity extends BaseActivity {

    private GalleryAdapter adapter;
    private ContentRepository contentRepository;
    private SessionManager session;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private byte[] pendingBytes;

    private final ActivityResultLauncher<String> pickPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onPhotoSelected);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        session = new SessionManager(this);
        contentRepository = new ContentRepository(this);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        boolean isAdmin = session.isAdmin() || getIntent().getBooleanExtra("isAdmin", false);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        BottomNavHelper.setup(this, bottomNav, R.id.nav_gallery, isAdmin);

        RecyclerView rv = findViewById(R.id.recyclerGallery);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new GalleryAdapter(new GalleryAdapter.OnPhotoClickListener() {
            @Override
            public void onPhotoClick(GalleryItem item) {
                showFullScreenPhoto(item);
            }

            @Override
            public void onPhotoLongClick(GalleryItem item) {
                if (isAdmin) showAdminOptions(item);
            }
        });
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        if (isAdmin) {
            fab.setVisibility(View.VISIBLE);
            fab.setOnClickListener(v -> pickPhotoLauncher.launch("image/*"));
        }

        loadGallery();
    }

    private void loadGallery() {
        progressBar.setVisibility(View.VISIBLE);
        contentRepository.getGallery(new MemberRepository.DataCallback<List<GalleryItem>>() {
            @Override
            public void onSuccess(List<GalleryItem> data) {
                progressBar.setVisibility(View.GONE);
                adapter.setItems(data);
                tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(GalleryActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onPhotoSelected(Uri uri) {
        if (uri == null) return;
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            Bitmap original = BitmapFactory.decodeStream(is);
            Bitmap scaled = Bitmap.createScaledBitmap(original, 900, 900, true);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, baos);
            pendingBytes = baos.toByteArray();
            showTitleDialog();
        } catch (Exception e) {
            Toast.makeText(this, "Unable to read image", Toast.LENGTH_SHORT).show();
        }
    }

    private void showTitleDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Event / Photo Title");
        layout.addView(etTitle);

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        EditText etDate = new EditText(this);
        etDate.setText(today);
        etDate.setHint("Date (YYYY-MM-DD)");
        layout.addView(etDate);

        new AlertDialog.Builder(this)
                .setTitle(R.string.btn_add_photo)
                .setView(layout)
                .setPositiveButton("Upload", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String date = etDate.getText().toString().trim();
                    if (title.isEmpty() || pendingBytes == null) return;
                    progressBar.setVisibility(View.VISIBLE);
                    String fileName = "gallery_" + System.currentTimeMillis() + ".jpg";
                    contentRepository.uploadGalleryPhoto(fileName, pendingBytes, new MemberRepository.DataCallback<String>() {
                        @Override
                        public void onSuccess(String url) {
                            contentRepository.createGalleryItem(title, url, date, session.getUserId(),
                                    new MemberRepository.DataCallback<GalleryItem>() {
                                        @Override
                                        public void onSuccess(GalleryItem data) {
                                            progressBar.setVisibility(View.GONE);
                                            loadGallery();
                                        }

                                        @Override
                                        public void onError(String message) {
                                            progressBar.setVisibility(View.GONE);
                                            Toast.makeText(GalleryActivity.this, message, Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        }

                        @Override
                        public void onError(String message) {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(GalleryActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAdminOptions(GalleryItem item) {
        new AlertDialog.Builder(this)
                .setTitle(item.title)
                .setItems(new String[]{"Edit Title/Date", "Delete Photo"}, (d, which) -> {
                    if (which == 0) showEditDialog(item);
                    else confirmDelete(item);
                })
                .show();
    }

    private void showEditDialog(GalleryItem item) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText etTitle = new EditText(this);
        etTitle.setText(item.title);
        etTitle.setHint("Title");
        layout.addView(etTitle);

        EditText etDate = new EditText(this);
        etDate.setText(item.eventDate);
        etDate.setHint("Date (YYYY-MM-DD)");
        layout.addView(etDate);

        new AlertDialog.Builder(this)
                .setTitle("Edit Photo Info")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String t = etTitle.getText().toString().trim();
                    String dt = etDate.getText().toString().trim();
                    if (t.isEmpty()) return;
                    contentRepository.updateGalleryItem(item.id, t, dt, new MemberRepository.DataCallback<Boolean>() {
                        @Override public void onSuccess(Boolean ok) { loadGallery(); }
                        @Override public void onError(String msg) {
                            Toast.makeText(GalleryActivity.this, msg, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete(GalleryItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Photo?")
                .setMessage(item.title)
                .setPositiveButton("Delete", (d, w) -> contentRepository.deleteGalleryItem(item.id,
                        new MemberRepository.DataCallback<Boolean>() {
                            @Override public void onSuccess(Boolean ok) { loadGallery(); }
                            @Override public void onError(String msg) {
                                Toast.makeText(GalleryActivity.this, msg, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showFullScreenPhoto(GalleryItem item) {
        ImageView iv = new ImageView(this);
        iv.setAdjustViewBounds(true);
        Glide.with(this).load(item.imageUrl).into(iv);
        new AlertDialog.Builder(this)
                .setTitle(item.title)
                .setView(iv)
                .setPositiveButton("Close", null)
                .show();
    }
}
