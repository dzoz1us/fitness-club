package ru.mirea.fitness.android;

import android.app.Application;

import ru.mirea.fitness.android.security.TokenStore;

public class FitnessClubApplication extends Application {

    private static TokenStore tokenStore;

    @Override
    public void onCreate() {
        super.onCreate();

        tokenStore = new TokenStore(this);
    }

    public static TokenStore getTokenStore() {
        if (tokenStore == null) {
            throw new IllegalStateException(
                    "Application is not initialized"
            );
        }

        return tokenStore;
    }
}
