package com.samiti.app.network;

import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface SupabaseStorageService {
    @POST("storage/v1/object/member-photos/{fileName}")
    Call<ResponseBody> uploadPhoto(
            @Path("fileName") String fileName,
            @Header("Content-Type") String contentType,
            @Header("x-upsert") String upsert,
            @Body RequestBody fileBody
    );

    @POST("storage/v1/object/gallery-photos/{fileName}")
    Call<ResponseBody> uploadGalleryPhoto(
            @Path("fileName") String fileName,
            @Header("Content-Type") String contentType,
            @Header("x-upsert") String upsert,
            @Body RequestBody fileBody
    );
}
