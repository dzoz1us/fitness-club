package ru.mirea.fitness.android.security;

import android.content.Context;

import ru.mirea.fitness.android.model.ApiModels;

public class SessionManager {

    private static volatile SessionManager instance;

    private final TokenStore tokenStore;
    private volatile String accessToken;

    private SessionManager(Context context) {
        tokenStore = new TokenStore(
                context.getApplicationContext()
        );
    }

    public static SessionManager getInstance(Context context) {
        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager(context);
                }
            }
        }

        return instance;
    }

    public synchronized void saveSession(ApiModels.AuthResponse response) {
        if (response == null
                || response.accessToken == null
                || response.refreshToken == null) {
            throw new IllegalArgumentException(
                    "Некорректный ответ авторизации"
            );
        }

        accessToken = response.accessToken;
        tokenStore.saveRefreshToken(response.refreshToken);
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return tokenStore.getRefreshToken();
    }

    public synchronized void updateAccessToken(String token) {
        accessToken = token;
    }

    public synchronized void clearSession() {
        accessToken = null;
        tokenStore.clear();
    }

    public boolean hasRefreshToken() {
        return tokenStore.getRefreshToken() != null;
    }
}
