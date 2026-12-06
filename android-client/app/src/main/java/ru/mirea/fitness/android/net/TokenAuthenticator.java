package ru.mirea.fitness.android.net;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Authenticator;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.Route;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.security.SessionManager;

public class TokenAuthenticator implements Authenticator {

    private static final MediaType JSON =
            MediaType.parse("application/json; charset=utf-8");

    private final SessionManager sessionManager;
    private final OkHttpClient refreshClient;
    private final Gson gson = new Gson();

    public TokenAuthenticator(
            SessionManager sessionManager,
            OkHttpClient refreshClient
    ) {
        this.sessionManager = sessionManager;
        this.refreshClient = refreshClient;
    }

    @Override
    public synchronized Request authenticate(
            Route route,
            Response response
    ) throws IOException {

        if (responseCount(response) >= 2) {
            sessionManager.clearSession();
            return null;
        }

        String currentToken = sessionManager.getAccessToken();

        String requestToken = response.request()
                .header("Authorization");

        if (currentToken != null
                && requestToken != null
                && requestToken.equals("Bearer " + currentToken)) {

            String refreshToken = sessionManager.getRefreshToken();

            if (refreshToken == null) {
                sessionManager.clearSession();
                return null;
            }

            Map<String, String> data = new HashMap<>();
            data.put("refreshToken", refreshToken);

            String json = gson.toJson(data);

            RequestBody body = RequestBody.create(json, JSON);

            Request refreshRequest = new Request.Builder()
                    .url(
                            response.request().url()
                                    .newBuilder()
                                    .encodedPath("/api/auth/refresh")
                                    .query(null)
                                    .build()
                    )
                    .post(body)
                    .build();

            try (Response refreshResponse =
                         refreshClient.newCall(refreshRequest).execute()) {

                if (!refreshResponse.isSuccessful()
                        || refreshResponse.body() == null) {
                    sessionManager.clearSession();
                    return null;
                }

                ApiModels.AuthResponse authResponse = gson.fromJson(
                        refreshResponse.body().string(),
                        ApiModels.AuthResponse.class
                );

                if (authResponse == null
                        || authResponse.accessToken == null
                        || authResponse.refreshToken == null) {
                    sessionManager.clearSession();
                    return null;
                }

                sessionManager.saveSession(authResponse);

                return response.request()
                        .newBuilder()
                        .header(
                                "Authorization",
                                "Bearer " + authResponse.accessToken
                        )
                        .build();
            }
        }

        if (currentToken == null) {
            sessionManager.clearSession();
            return null;
        }

        return response.request()
                .newBuilder()
                .header("Authorization", "Bearer " + currentToken)
                .build();
    }

    private int responseCount(Response response) {
        int count = 1;

        while ((response = response.priorResponse()) != null) {
            count++;
        }

        return count;
    }
}
