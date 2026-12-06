package ru.mirea.fitness.android.net;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.model.PageResponse;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;

import retrofit2.Call;
import retrofit2.http.*;

public interface FitnessClubApi {

    // ================= AUTH =================

    @POST("auth/login")
    Call<AuthResponse> login(
            @Body LoginRequest request
    );

    @POST("auth/refresh")
    Call<AuthResponse> refresh(
            @Body Map<String, String> request
    );

    @POST("auth/logout")
    Call<Map<String, String>> logout(
            @Body Map<String, String> request
    );

    @GET("auth/me")
    Call<User> getCurrentUser();


    // ================= CLIENTS =================

    @GET("clients")
    Call<PageResponse<Client>> getClients(
            @QueryMap Map<String, String> params
    );

    @GET("clients/archived")
    Call<List<Client>> getArchivedClients();

    @GET("clients/{id}")
    Call<Client> getClient(
            @Path("id") long id
    );

    @POST("clients")
    Call<Client> createClient(
            @Body ClientRequest request
    );

    @PUT("clients/{id}")
    Call<Client> updateClient(
            @Path("id") long id,
            @Body ClientRequest request
    );

    @DELETE("clients/{id}")
    Call<Void> archiveClient(
            @Path("id") long id
    );

    @PATCH("clients/{id}/restore")
    Call<Client> restoreClient(
            @Path("id") long id
    );

    @DELETE("clients/{id}/permanent")
    Call<Void> deleteClientPermanently(
            @Path("id") long id
    );


    // ================= CLIENT NOTES =================

    @GET("clients/{id}/notes")
    Call<List<ClientNote>> getNotes(
            @Path("id") long clientId
    );

    @POST("clients/{id}/notes")
    Call<ClientNote> createNote(
            @Path("id") long clientId,
            @Body ClientNoteRequest request
    );

    @PUT("clients/{id}/notes/{noteId}")
    Call<ClientNote> updateNote(
            @Path("id") long clientId,
            @Path("noteId") long noteId,
            @Body ClientNoteRequest request
    );

    @DELETE("clients/{id}/notes/{noteId}")
    Call<Void> deleteNote(
            @Path("id") long clientId,
            @Path("noteId") long noteId
    );


    // ================= CLIENT TAGS =================

    @GET("clients/{id}/tags")
    Call<List<ClientTag>> getTags(
            @Path("id") long clientId
    );

    @POST("clients/{id}/tags")
    Call<ClientTag> addTag(
            @Path("id") long clientId,
            @Body ApiModels.ClientNoteRequest request
    );

    @DELETE("clients/{id}/tags/{tagId}")
    Call<Void> deleteTag(
            @Path("id") long clientId,
            @Path("tagId") long tagId
    );


    // ================= BULK =================

    @POST("clients/bulk/archive")
    Call<Map<String, Object>> bulkArchive(
            @Body ApiModels.ClientNoteRequest request
    );

    @POST("clients/bulk/restore")
    Call<Map<String, Object>> bulkRestore(
            @Body ApiModels.ClientNoteRequest request
    );


    // ================= CSV =================

    @Multipart
    @POST("clients/csv/import")
    Call<CsvImportResponse> importClients(
            @Part MultipartBody.Part file
    );

    @GET("clients/csv/export")
    Call<ResponseBody> exportClients();


    // ================= APPLICATIONS =================

    @GET("membership-applications")
    Call<PageResponse<MembershipApplication>> getApplications(
            @QueryMap Map<String, String> params
    );

    @GET("membership-applications/archived")
    Call<List<MembershipApplication>> getArchivedApplications();

    @GET("membership-applications/{id}")
    Call<MembershipApplication> getApplication(
            @Path("id") long id
    );

    @POST("membership-applications")
    Call<MembershipApplication> createApplication(
            @Body MembershipApplicationRequest request
    );

    @PUT("membership-applications/{id}")
    Call<MembershipApplication> updateApplication(
            @Path("id") long id,
            @Body MembershipApplicationRequest request
    );

    @DELETE("membership-applications/{id}")
    Call<Void> archiveApplication(
            @Path("id") long id
    );

    @PATCH("membership-applications/{id}/restore")
    Call<Void> restoreApplication(
            @Path("id") long id
    );

    @DELETE("membership-applications/{id}/permanent")
    Call<Void> permanentlyDeleteClient(
            @Path("id") long id
    );


    // ================= MEMBERSHIP TYPES =================

    @GET("membership-types")
    Call<List<MembershipType>> getMembershipTypes();


    // ================= ANALYTICS =================

    @GET("analytics/clients")
    Call<ClientAnalytics> getClientAnalytics();

    @GET("analytics/applications")
    Call<ApplicationAnalytics> getApplicationAnalytics();


    // ================= USERS =================

    @GET("users")
    Call<List<User>> getUsers();

    @GET("users/{id}")
    Call<User> getUser(
            @Path("id") long id
    );

    @POST("users")
    Call<User> createUser(
            @Body UserCreateRequest request
    );

    @PUT("users/{id}")
    Call<User> updateUser(
            @Path("id") long id,
            @Body UserUpdateRequest request
    );

    @PATCH("users/{id}/enabled")
    Call<ApiModels.User> setUserEnabled(
            @Path("id") Long id,
            @Body ApiModels.UserEnabledRequest request
    );


    // ================= AUDIT =================

    @GET("audit-logs")
    Call<PageResponse<AuditLog>> getAuditLogs(
            @QueryMap Map<String, String> params
    );
}
