package com.samiti.app.repositories;

import android.content.Context;
import com.samiti.app.models.AdminRole;
import com.samiti.app.models.AuthRequest;
import com.samiti.app.models.AuthResponse;
import com.samiti.app.network.SupabaseAuthService;
import com.samiti.app.network.SupabaseClient;
import com.samiti.app.network.SupabaseRestService;
import com.samiti.app.utils.SessionManager;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {
    private final SupabaseAuthService authService;
    private final SupabaseRestService restService;
    private final SessionManager session;

    public interface AuthCallback {
        void onSuccess(AuthResponse response, boolean isAdmin);
        void onError(String message);
    }

    public AuthRepository(Context context) {
        this.authService = SupabaseClient.getClient(context).create(SupabaseAuthService.class);
        this.restService = SupabaseClient.getClient(context).create(SupabaseRestService.class);
        this.session = new SessionManager(context);
    }

    public void signIn(String email, String password, boolean requireAdmin, AuthCallback callback) {
        authService.signIn("password", new AuthRequest(email, password)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (!response.isSuccessful() || response.body() == null || response.body().user == null) {
                    callback.onError("Invalid credentials (" + response.code() + ")");
                    return;
                }
                AuthResponse auth = response.body();
                session.saveSession(auth.accessToken, auth.user.id, auth.user.email, false);
                checkAdminRole(auth, requireAdmin, callback);
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void signUp(String email, String password, AuthCallback callback) {
        authService.signUp(new AuthRequest(email, password)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (!response.isSuccessful() || response.body() == null || response.body().user == null) {
                    callback.onError("Sign up failed (" + response.code() + ")");
                    return;
                }
                AuthResponse auth = response.body();
                if (auth.accessToken != null) {
                    session.saveSession(auth.accessToken, auth.user.id, auth.user.email, false);
                }
                callback.onSuccess(auth, false);
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    private void checkAdminRole(AuthResponse auth, boolean requireAdmin, AuthCallback callback) {
        restService.getAdminRole("eq." + auth.user.id, "*").enqueue(new Callback<List<AdminRole>>() {
            @Override
            public void onResponse(Call<List<AdminRole>> call, Response<List<AdminRole>> response) {
                boolean isAdmin = response.isSuccessful() && response.body() != null && !response.body().isEmpty();
                if (requireAdmin && !isAdmin) {
                    session.clearSession();
                    callback.onError("Access denied: Not an authorized Samiti admin.");
                    return;
                }
                session.saveSession(auth.accessToken, auth.user.id, auth.user.email, isAdmin);
                callback.onSuccess(auth, isAdmin);
            }

            @Override
            public void onFailure(Call<List<AdminRole>> call, Throwable t) {
                if (requireAdmin) {
                    session.clearSession();
                    callback.onError(t.getMessage());
                } else {
                    callback.onSuccess(auth, false);
                }
            }
        });
    }
}
