package ru.mirea.fitness.android.net;

import java.io.IOException;
import java.util.UUID;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

import ru.mirea.fitness.android.security.SessionManager;

public class AuthInterceptor implements Interceptor {

    private final SessionManager sessionManager;

    public AuthInterceptor(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {

        Request original = chain.request();

        Request.Builder builder = original.newBuilder()
                .header(
                        "X-Correlation-ID",
                        UUID.randomUUID().toString()
                );

        String token = sessionManager.getAccessToken();

        if (token != null && !token.isEmpty()) {

            builder.header(
                    "Authorization",
                    "Bearer " + token
            );
        }

        return chain.proceed(builder.build());
    }
}
