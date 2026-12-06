package ru.mirea.fitness.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;
import ru.mirea.fitness.android.net.FitnessClubApi;
import ru.mirea.fitness.android.security.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameInput;
    private EditText passwordInput;

    private Button loginButton;
    private ProgressBar progressBar;
    private TextView errorText;

    private FitnessClubApi api;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        api = ApiClient.getApi(this);

        sessionManager = SessionManager.getInstance(this);

        createInterface();

        restoreSession();
    }

    private void createInterface() {

        LinearLayout root = new LinearLayout(this);

        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(48, 48, 48, 48);

        root.setBackgroundColor(0xFFF5F6FA);

        TextView title = new TextView(this);

        title.setText("FITNESS CLUB");
        title.setTextSize(30);
        title.setTextColor(0xFF172554);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 20);

        TextView subtitle = new TextView(this);

        subtitle.setText("Вход в систему управления фитнес-клубом");
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextColor(0xFF64748B);

        usernameInput = new EditText(this);
        usernameInput.setSingleLine(true);
        usernameInput.setHint("Логин");

        passwordInput = new EditText(this);
        passwordInput.setSingleLine(true);
        passwordInput.setHint("Пароль");
        passwordInput.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        loginButton = new Button(this);
        loginButton.setText("Войти");

        progressBar = new ProgressBar(this);
        progressBar.setVisibility(View.GONE);

        errorText = new TextView(this);
        errorText.setTextColor(0xFFDC2626);
        errorText.setTextSize(14);
        errorText.setGravity(Gravity.CENTER);

        root.addView(title);
        root.addView(subtitle);

        root.addView(usernameInput);
        root.addView(passwordInput);

        root.addView(loginButton);
        root.addView(progressBar);
        root.addView(errorText);

        setContentView(root);

        loginButton.setOnClickListener(v -> login());
    }

    private void restoreSession() {

        if (!sessionManager.hasRefreshToken()) {
            return;
        }

        setLoading(true);

        api.refresh(
                java.util.Collections.singletonMap(
                        "refreshToken",
                        sessionManager.getRefreshToken()
                )
        ).enqueue(new Callback<ApiModels.AuthResponse>() {

            @Override
            public void onResponse(
                    Call<ApiModels.AuthResponse> call,
                    Response<ApiModels.AuthResponse> response
            ) {

                if (response.isSuccessful()
                        && response.body() != null) {

                    sessionManager.saveSession(response.body());

                    openMainScreen();

                } else {

                    sessionManager.clearSession();

                    setLoading(false);
                }
            }

            @Override
            public void onFailure(
                    Call<ApiModels.AuthResponse> call,
                    Throwable throwable
            ) {

                setLoading(false);

                errorText.setText(
                        "Не удалось восстановить сессию. "
                                + "Проверьте подключение к серверу."
                );
            }
        });
    }

    private void login() {

        String username = usernameInput.getText()
                .toString()
                .trim();

        String password = passwordInput.getText()
                .toString();

        if (TextUtils.isEmpty(username)) {

            usernameInput.setError("Введите логин");
            return;
        }

        if (TextUtils.isEmpty(password)) {

            passwordInput.setError("Введите пароль");
            return;
        }

        errorText.setText("");

        setLoading(true);

        LoginRequest request = new LoginRequest(
                username,
                password
        );

        api.login(request).enqueue(new Callback<ApiModels.AuthResponse>() {

            @Override
            public void onResponse(
                    Call<ApiModels.AuthResponse> call,
                    Response<ApiModels.AuthResponse> response
            ) {

                setLoading(false);

                if (response.isSuccessful()
                        && response.body() != null) {

                    sessionManager.saveSession(response.body());

                    openMainScreen();

                } else {

                    errorText.setText(
                            "Неверный логин или пароль. "
                                    + "Проверьте данные и повторите попытку."
                    );
                }
            }

            @Override
            public void onFailure(
                    Call<ApiModels.AuthResponse> call,
                    Throwable throwable
            ) {

                setLoading(false);

                errorText.setText(
                        "Ошибка подключения к серверу: "
                                + "проверьте, запущен ли backend."
                );
            }
        });
    }

    private void setLoading(boolean loading) {

        loginButton.setEnabled(!loading);

        progressBar.setVisibility(
                loading ? View.VISIBLE : View.GONE
        );
    }

    private void openMainScreen() {

        Intent intent = new Intent(
                LoginActivity.this,
                MainActivity.class
        );

        startActivity(intent);

        finish();
    }
}
