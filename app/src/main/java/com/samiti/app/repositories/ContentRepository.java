package com.samiti.app.repositories;

import android.content.Context;
import com.samiti.app.models.Announcement;
import com.samiti.app.models.Meeting;
import com.samiti.app.network.SupabaseClient;
import com.samiti.app.network.SupabaseRestService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ContentRepository {
    private final SupabaseRestService restService;

    public ContentRepository(Context context) {
        this.restService = SupabaseClient.getClient(context).create(SupabaseRestService.class);
    }

    public void getAnnouncements(MemberRepository.DataCallback<List<Announcement>> callback) {
        restService.getAnnouncements("*", "created_at.desc").enqueue(new Callback<List<Announcement>>() {
            @Override
            public void onResponse(Call<List<Announcement>> call, Response<List<Announcement>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to load announcements");
                }
            }

            @Override
            public void onFailure(Call<List<Announcement>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void createAnnouncement(String title, String body, String userId, MemberRepository.DataCallback<Announcement> callback) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", title);
        payload.put("body", body);
        payload.put("is_active", true);
        payload.put("created_by", userId);
        restService.createAnnouncement(payload).enqueue(new Callback<List<Announcement>>() {
            @Override
            public void onResponse(Call<List<Announcement>> call, Response<List<Announcement>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    callback.onSuccess(response.body().get(0));
                } else {
                    callback.onError("Failed to publish announcement");
                }
            }

            @Override
            public void onFailure(Call<List<Announcement>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getMeetings(MemberRepository.DataCallback<List<Meeting>> callback) {
        restService.getMeetings("*", "meeting_date.asc").enqueue(new Callback<List<Meeting>>() {
            @Override
            public void onResponse(Call<List<Meeting>> call, Response<List<Meeting>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to load meetings");
                }
            }

            @Override
            public void onFailure(Call<List<Meeting>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void createMeeting(String title, String agenda, String date, String time, String venue, String userId, MemberRepository.DataCallback<Meeting> callback) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", title);
        payload.put("agenda", agenda);
        payload.put("meeting_date", date);
        payload.put("meeting_time", time);
        payload.put("venue", venue);
        payload.put("status", "SCHEDULED");
        payload.put("created_by", userId);
        restService.createMeeting(payload).enqueue(new Callback<List<Meeting>>() {
            @Override
            public void onResponse(Call<List<Meeting>> call, Response<List<Meeting>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    callback.onSuccess(response.body().get(0));
                } else {
                    callback.onError("Failed to schedule meeting");
                }
            }

            @Override
            public void onFailure(Call<List<Meeting>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }
}
