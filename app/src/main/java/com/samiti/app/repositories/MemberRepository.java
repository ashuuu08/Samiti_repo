package com.samiti.app.repositories;

import android.content.Context;
import com.samiti.app.BuildConfig;
import com.samiti.app.models.CorrectionRequest;
import com.samiti.app.models.Member;
import com.samiti.app.models.VerificationResult;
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

public class MemberRepository {
    private final SupabaseRestService restService;
    private final SupabaseStorageService storageService;

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String message);
    }

    public MemberRepository(Context context) {
        this.restService = SupabaseClient.getClient(context).create(SupabaseRestService.class);
        this.storageService = SupabaseClient.getClient(context).create(SupabaseStorageService.class);
    }

    public void uploadPhoto(String fileName, byte[] imageBytes, DataCallback<String> callback) {
        RequestBody body = RequestBody.create(MediaType.parse("image/jpeg"), imageBytes);
        storageService.uploadPhoto(fileName, "image/jpeg", "true", body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    String baseUrl = BuildConfig.SUPABASE_URL;
                    if (baseUrl.endsWith("/")) baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
                    String publicUrl = baseUrl + "/storage/v1/object/public/member-photos/" + fileName;
                    callback.onSuccess(publicUrl);
                } else {
                    callback.onError("Photo upload failed (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void registerMember(Map<String, Object> payload, DataCallback<Member> callback) {
        restService.createMember(payload).enqueue(new Callback<List<Member>>() {
            @Override
            public void onResponse(Call<List<Member>> call, Response<List<Member>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    callback.onSuccess(response.body().get(0));
                } else if (response.code() == 409) {
                    callback.onError("Duplicate registration: Mobile number or account already registered.");
                } else {
                    callback.onError("Registration failed (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<Member>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getOwnMember(String userId, DataCallback<Member> callback) {
        restService.getMemberByUserId("eq." + userId, "*").enqueue(new Callback<List<Member>>() {
            @Override
            public void onResponse(Call<List<Member>> call, Response<List<Member>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body().isEmpty() ? null : response.body().get(0));
                } else {
                    callback.onError("Failed to load profile (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<Member>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getAllMembers(DataCallback<List<Member>> callback) {
        restService.getAllMembers("*", "created_at.desc").enqueue(new Callback<List<Member>>() {
            @Override
            public void onResponse(Call<List<Member>> call, Response<List<Member>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to load members (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<Member>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void approveMember(String memberId, DataCallback<Member> callback) {
        Map<String, String> params = new HashMap<>();
        params.put("p_member_id", memberId);
        restService.approveMember(params).enqueue(new Callback<Member>() {
            @Override
            public void onResponse(Call<Member> call, Response<Member> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Approval failed (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<Member> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void updateMember(String memberId, Map<String, Object> updates, DataCallback<Member> callback) {
        restService.updateMember("eq." + memberId, updates).enqueue(new Callback<List<Member>>() {
            @Override
            public void onResponse(Call<List<Member>> call, Response<List<Member>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    callback.onSuccess(response.body().get(0));
                } else {
                    callback.onError("Update failed (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<Member>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void verifyByToken(String token, DataCallback<VerificationResult> callback) {
        Map<String, String> params = new HashMap<>();
        params.put("p_token", token);
        restService.verifyMemberByToken(params).enqueue(new Callback<List<VerificationResult>>() {
            @Override
            public void onResponse(Call<List<VerificationResult>> call, Response<List<VerificationResult>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    callback.onSuccess(response.body().get(0));
                } else {
                    callback.onError("Invalid or unapproved membership QR code.");
                }
            }

            @Override
            public void onFailure(Call<List<VerificationResult>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void submitCorrectionRequest(String memberId, String userId, String changes, DataCallback<Boolean> callback) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("member_id", memberId);
        payload.put("user_id", userId);
        payload.put("requested_changes", changes);
        payload.put("status", "PENDING");
        restService.createCorrectionRequest(payload).enqueue(new Callback<List<CorrectionRequest>>() {
            @Override
            public void onResponse(Call<List<CorrectionRequest>> call, Response<List<CorrectionRequest>> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(true);
                } else {
                    callback.onError("Request failed (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<CorrectionRequest>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }
}
