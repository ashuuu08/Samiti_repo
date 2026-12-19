package com.samiti.app.repositories;

import android.content.Context;
import com.samiti.app.BuildConfig;
import com.samiti.app.models.Announcement;
import com.samiti.app.models.CommitteeMember;
import com.samiti.app.models.FinanceRecord;
import com.samiti.app.models.GalleryItem;
import com.samiti.app.models.Meeting;
import com.samiti.app.network.SupabaseClient;
import com.samiti.app.network.SupabaseRestService;
import com.samiti.app.network.SupabaseStorageService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ContentRepository {
    private final SupabaseRestService restService;
    private final SupabaseStorageService storageService;

    public ContentRepository(Context context) {
        this.restService = SupabaseClient.getClient(context).create(SupabaseRestService.class);
        this.storageService = SupabaseClient.getClient(context).create(SupabaseStorageService.class);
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

    public void uploadGalleryPhoto(String fileName, byte[] bytes, MemberRepository.DataCallback<String> callback) {
        RequestBody body = RequestBody.create(MediaType.parse("image/jpeg"), bytes);
        storageService.uploadGalleryPhoto(fileName, "image/jpeg", "true", body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    String baseUrl = BuildConfig.SUPABASE_URL;
                    if (baseUrl.endsWith("/")) baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
                    callback.onSuccess(baseUrl + "/storage/v1/object/public/gallery-photos/" + fileName);
                } else {
                    callback.onError("Upload failed (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getGallery(MemberRepository.DataCallback<List<GalleryItem>> callback) {
        restService.getGallery("*", "event_date.desc,created_at.desc").enqueue(new Callback<List<GalleryItem>>() {
            @Override
            public void onResponse(Call<List<GalleryItem>> call, Response<List<GalleryItem>> response) {
                if (response.isSuccessful() && response.body() != null) callback.onSuccess(response.body());
                else callback.onError("Failed to load gallery");
            }

            @Override
            public void onFailure(Call<List<GalleryItem>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void createGalleryItem(String title, String imageUrl, String eventDate, String userId, MemberRepository.DataCallback<GalleryItem> callback) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", title);
        payload.put("image_url", imageUrl);
        payload.put("event_date", eventDate);
        payload.put("created_by", userId);
        restService.createGalleryItem(payload).enqueue(new Callback<List<GalleryItem>>() {
            @Override
            public void onResponse(Call<List<GalleryItem>> call, Response<List<GalleryItem>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty())
                    callback.onSuccess(response.body().get(0));
                else callback.onError("Failed to add photo");
            }

            @Override
            public void onFailure(Call<List<GalleryItem>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getFinanceRecords(MemberRepository.DataCallback<List<FinanceRecord>> callback) {
        restService.getFinanceRecords("*", "record_date.desc,created_at.desc").enqueue(new Callback<List<FinanceRecord>>() {
            @Override
            public void onResponse(Call<List<FinanceRecord>> call, Response<List<FinanceRecord>> response) {
                if (response.isSuccessful() && response.body() != null) callback.onSuccess(response.body());
                else callback.onError("Failed to load finance records");
            }

            @Override
            public void onFailure(Call<List<FinanceRecord>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void createFinanceRecord(String type, String title, String personName, double amount, String date, String notes, String userId, MemberRepository.DataCallback<FinanceRecord> callback) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("record_type", type);
        payload.put("title", title);
        payload.put("person_name", personName);
        payload.put("amount", amount);
        payload.put("record_date", date);
        payload.put("notes", notes);
        payload.put("created_by", userId);
        restService.createFinanceRecord(payload).enqueue(new Callback<List<FinanceRecord>>() {
            @Override
            public void onResponse(Call<List<FinanceRecord>> call, Response<List<FinanceRecord>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty())
                    callback.onSuccess(response.body().get(0));
                else callback.onError("Failed to add record");
            }

            @Override
            public void onFailure(Call<List<FinanceRecord>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getCommitteeMembers(MemberRepository.DataCallback<List<CommitteeMember>> callback) {
        restService.getCommitteeMembers("*", "display_order.asc,created_at.asc").enqueue(new Callback<List<CommitteeMember>>() {
            @Override
            public void onResponse(Call<List<CommitteeMember>> call, Response<List<CommitteeMember>> response) {
                if (response.isSuccessful() && response.body() != null) callback.onSuccess(response.body());
                else callback.onError("Failed to load committee members");
            }

            @Override
            public void onFailure(Call<List<CommitteeMember>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void createCommitteeMember(String name, String designation, String mobile, String village, String photoUrl, int order, String userId, MemberRepository.DataCallback<CommitteeMember> callback) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("full_name", name);
        payload.put("designation", designation);
        payload.put("mobile_number", mobile);
        payload.put("village", village);
        payload.put("photo_url", photoUrl);
        payload.put("display_order", order);
        payload.put("created_by", userId);
        restService.createCommitteeMember(payload).enqueue(new Callback<List<CommitteeMember>>() {
            @Override
            public void onResponse(Call<List<CommitteeMember>> call, Response<List<CommitteeMember>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty())
                    callback.onSuccess(response.body().get(0));
                else callback.onError("Failed to add committee member");
            }

            @Override
            public void onFailure(Call<List<CommitteeMember>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void updateAnnouncement(String id, String title, String body, MemberRepository.DataCallback<Boolean> callback) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", title);
        payload.put("body", body);
        restService.updateAnnouncement("eq." + id, payload).enqueue(listBooleanCallback("Failed to update announcement", callback));
    }

    public void deleteAnnouncement(String id, MemberRepository.DataCallback<Boolean> callback) {
        restService.deleteAnnouncement("eq." + id).enqueue(voidCallback("Failed to delete announcement", callback));
    }

    public void updateMeeting(String id, String title, String agenda, String date, String time, String venue, MemberRepository.DataCallback<Boolean> callback) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", title);
        payload.put("agenda", agenda);
        payload.put("meeting_date", date);
        payload.put("meeting_time", time);
        payload.put("venue", venue);
        restService.updateMeeting("eq." + id, payload).enqueue(listBooleanCallback("Failed to update meeting", callback));
    }

    public void deleteMeeting(String id, MemberRepository.DataCallback<Boolean> callback) {
        restService.deleteMeeting("eq." + id).enqueue(voidCallback("Failed to delete meeting", callback));
    }

    public void updateGalleryItem(String id, String title, String eventDate, MemberRepository.DataCallback<Boolean> callback) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", title);
        payload.put("event_date", eventDate);
        restService.updateGalleryItem("eq." + id, payload).enqueue(listBooleanCallback("Failed to update photo", callback));
    }

    public void deleteGalleryItem(String id, MemberRepository.DataCallback<Boolean> callback) {
        restService.deleteGalleryItem("eq." + id).enqueue(voidCallback("Failed to delete photo", callback));
    }

    public void updateFinanceRecord(String id, String type, String title, String personName, double amount, String date, MemberRepository.DataCallback<Boolean> callback) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("record_type", type);
        payload.put("title", title);
        payload.put("person_name", personName);
        payload.put("amount", amount);
        payload.put("record_date", date);
        restService.updateFinanceRecord("eq." + id, payload).enqueue(listBooleanCallback("Failed to update entry", callback));
    }

    public void deleteFinanceRecord(String id, MemberRepository.DataCallback<Boolean> callback) {
        restService.deleteFinanceRecord("eq." + id).enqueue(voidCallback("Failed to delete entry", callback));
    }

    public void updateCommitteeMember(String id, String name, String designation, String mobile, String village, int order, MemberRepository.DataCallback<Boolean> callback) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("full_name", name);
        payload.put("designation", designation);
        payload.put("mobile_number", mobile);
        payload.put("village", village);
        payload.put("display_order", order);
        restService.updateCommitteeMember("eq." + id, payload).enqueue(listBooleanCallback("Failed to update member", callback));
    }

    public void deleteCommitteeMember(String id, MemberRepository.DataCallback<Boolean> callback) {
        restService.deleteCommitteeMember("eq." + id).enqueue(voidCallback("Failed to delete member", callback));
    }

    private <T> Callback<List<T>> listBooleanCallback(String errorMsg, MemberRepository.DataCallback<Boolean> callback) {
        return new Callback<List<T>>() {
            @Override
            public void onResponse(Call<List<T>> call, Response<List<T>> response) {
                if (response.isSuccessful()) callback.onSuccess(true);
                else callback.onError(errorMsg + " (" + response.code() + ")");
            }

            @Override
            public void onFailure(Call<List<T>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        };
    }

    private Callback<Void> voidCallback(String errorMsg, MemberRepository.DataCallback<Boolean> callback) {
        return new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) callback.onSuccess(true);
                else callback.onError(errorMsg + " (" + response.code() + ")");
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        };
    }
}
