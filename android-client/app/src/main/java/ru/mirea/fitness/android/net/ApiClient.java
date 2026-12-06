package ru.mirea.fitness.android.net;

import android.content.Context;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import ru.mirea.fitness.android.BuildConfig;
import ru.mirea.fitness.android.security.SessionManager;

public class ApiClient {

    private static Retrofit retrofit;
    private static FitnessClubApi api;

    public static synchronized FitnessClubApi getApi(Context context) {

        if (api == null) {

            SessionManager sessionManager =
                    SessionManager.getInstance(context);

            OkHttpClient refreshClient = new OkHttpClient.Builder()
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .addInterceptor(
                            new AuthInterceptor(sessionManager)
                    )
                    .authenticator(
                            new TokenAuthenticator(
                                    sessionManager,
                                    refreshClient
                            )
                    )
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BuildConfig.API_BASE_URL)
                    .client(client)
                    .addConverterFactory(
                            GsonConverterFactory.create()
                    )
                    .build();

            api = retrofit.create(FitnessClubApi.class);
        }

        return api;
    }
}
