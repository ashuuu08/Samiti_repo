package com.samiti.app.utils;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.samiti.app.models.Meeting;
import com.samiti.app.network.SupabaseClient;
import com.samiti.app.network.SupabaseRestService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import retrofit2.Response;

public class MeetingNotificationWorker extends Worker {

    private static final String PREF_SEEN = "samiti_seen_meetings";
    private static final String KEY_IDS = "seen_ids";

    public MeetingNotificationWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context ctx = getApplicationContext();

        try {
            SupabaseRestService rest = SupabaseClient.getClient(ctx).create(SupabaseRestService.class);
            Response<List<Meeting>> res = rest.getMeetings("*", "meeting_date.asc").execute();
            if (!res.isSuccessful() || res.body() == null) return Result.retry();

            SharedPreferences prefs = ctx.getSharedPreferences(PREF_SEEN, Context.MODE_PRIVATE);
            Set<String> seen = new HashSet<>(prefs.getStringSet(KEY_IDS, new HashSet<>()));
            boolean firstRun = seen.isEmpty();

            for (Meeting m : res.body()) {
                if (m.id != null && !seen.contains(m.id)) {
                    seen.add(m.id);
                    if (!firstRun && "SCHEDULED".equals(m.status)) {
                        String details = m.meetingDate + " • " + m.meetingTime + " • " + m.venue;
                        NotificationHelper.showMeetingNotification(
                                ctx,
                                "बैठक सूचना: " + m.title,
                                details,
                                m.id.hashCode()
                        );
                    }
                }
            }
            prefs.edit().putStringSet(KEY_IDS, seen).apply();
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }
}
