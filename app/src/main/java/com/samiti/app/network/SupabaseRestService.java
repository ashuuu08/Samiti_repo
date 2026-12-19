package com.samiti.app.network;

import com.samiti.app.models.AdminRole;
import com.samiti.app.models.Announcement;
import com.samiti.app.models.CommitteeMember;
import com.samiti.app.models.CorrectionRequest;
import com.samiti.app.models.FinanceRecord;
import com.samiti.app.models.GalleryItem;
import com.samiti.app.models.Meeting;
import com.samiti.app.models.Member;
import com.samiti.app.models.VerificationResult;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SupabaseRestService {

    @GET("rest/v1/admin_roles")
    Call<List<AdminRole>> getAdminRole(@Query("user_id") String eqUserId, @Query("select") String select);

    @GET("rest/v1/members")
    Call<List<Member>> getMemberByUserId(@Query("user_id") String eqUserId, @Query("select") String select);

    @GET("rest/v1/members")
    Call<List<Member>> getAllMembers(@Query("select") String select, @Query("order") String order);

    @Headers("Prefer: return=representation")
    @POST("rest/v1/members")
    Call<List<Member>> createMember(@Body Map<String, Object> memberPayload);

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/members")
    Call<List<Member>> updateMember(@Query("id") String eqId, @Body Map<String, Object> updates);

    @POST("rest/v1/rpc/approve_member")
    Call<Member> approveMember(@Body Map<String, String> params);

    @POST("rest/v1/rpc/verify_member_by_token")
    Call<List<VerificationResult>> verifyMemberByToken(@Body Map<String, String> params);

    @GET("rest/v1/announcements")
    Call<List<Announcement>> getAnnouncements(@Query("select") String select, @Query("order") String order);

    @Headers("Prefer: return=representation")
    @POST("rest/v1/announcements")
    Call<List<Announcement>> createAnnouncement(@Body Map<String, Object> payload);

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/announcements")
    Call<List<Announcement>> updateAnnouncement(@Query("id") String eqId, @Body Map<String, Object> payload);

    @DELETE("rest/v1/announcements")
    Call<Void> deleteAnnouncement(@Query("id") String eqId);

    @GET("rest/v1/meetings")
    Call<List<Meeting>> getMeetings(@Query("select") String select, @Query("order") String order);

    @Headers("Prefer: return=representation")
    @POST("rest/v1/meetings")
    Call<List<Meeting>> createMeeting(@Body Map<String, Object> payload);

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/meetings")
    Call<List<Meeting>> updateMeeting(@Query("id") String eqId, @Body Map<String, Object> payload);

    @DELETE("rest/v1/meetings")
    Call<Void> deleteMeeting(@Query("id") String eqId);

    @Headers("Prefer: return=representation")
    @POST("rest/v1/profile_correction_requests")
    Call<List<CorrectionRequest>> createCorrectionRequest(@Body Map<String, Object> payload);

    @GET("rest/v1/gallery")
    Call<List<GalleryItem>> getGallery(@Query("select") String select, @Query("order") String order);

    @Headers("Prefer: return=representation")
    @POST("rest/v1/gallery")
    Call<List<GalleryItem>> createGalleryItem(@Body Map<String, Object> payload);

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/gallery")
    Call<List<GalleryItem>> updateGalleryItem(@Query("id") String eqId, @Body Map<String, Object> payload);

    @DELETE("rest/v1/gallery")
    Call<Void> deleteGalleryItem(@Query("id") String eqId);

    @GET("rest/v1/finance_records")
    Call<List<FinanceRecord>> getFinanceRecords(@Query("select") String select, @Query("order") String order);

    @Headers("Prefer: return=representation")
    @POST("rest/v1/finance_records")
    Call<List<FinanceRecord>> createFinanceRecord(@Body Map<String, Object> payload);

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/finance_records")
    Call<List<FinanceRecord>> updateFinanceRecord(@Query("id") String eqId, @Body Map<String, Object> payload);

    @DELETE("rest/v1/finance_records")
    Call<Void> deleteFinanceRecord(@Query("id") String eqId);

    @GET("rest/v1/committee_members")
    Call<List<CommitteeMember>> getCommitteeMembers(@Query("select") String select, @Query("order") String order);

    @Headers("Prefer: return=representation")
    @POST("rest/v1/committee_members")
    Call<List<CommitteeMember>> createCommitteeMember(@Body Map<String, Object> payload);

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/committee_members")
    Call<List<CommitteeMember>> updateCommitteeMember(@Query("id") String eqId, @Body Map<String, Object> payload);

    @DELETE("rest/v1/committee_members")
    Call<Void> deleteCommitteeMember(@Query("id") String eqId);
}
