package ru.mirea.fitness.android.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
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

    private static final int BACKGROUND = Color.rgb(11, 18, 32);
    private static final int SURFACE = Color.rgb(21, 31, 50);
    private static final int SURFACE_LIGHT = Color.rgb(28, 41, 64);
    private static final int BLUE = Color.rgb(59, 130, 246);
    private static final int TEAL = Color.rgb(45, 212, 191);
    private static final int WHITE = Color.rgb(241, 245, 249);
    private static final int MUTED = Color.rgb(167, 180, 200);
    private static final int RED = Color.rgb(251, 113, 133);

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
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BACKGROUND);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(28), dp(32), dp(28), dp(32));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(24), dp(30), dp(24), dp(26));
        content.setBackground(rounded(SURFACE, 24));

        TextView logo = new TextView(this);
        logo.setText("FC");
        logo.setTextSize(25);
        logo.setTypeface(Typeface.DEFAULT_BOLD);
        logo.setTextColor(WHITE);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(rounded(BLUE, 20));

        LinearLayout.LayoutParams logoParams =
                new LinearLayout.LayoutParams(dp(76), dp(76));
        logoParams.gravity = Gravity.CENTER;
        logoParams.bottomMargin = dp(22);
        content.addView(logo, logoParams);

        TextView title = new TextView(this);
        title.setText("FITNESS CLUB");
        title.setTextSize(27);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(WHITE);
        title.setGravity(Gravity.CENTER);

        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("СИСТЕМА УПРАВЛЕНИЯ ФИТНЕС-КЛУБОМ");
        subtitle.setTextSize(11);
        subtitle.setLetterSpacing(0.08f);
        subtitle.setTextColor(MUTED);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(9), 0, dp(30));

        content.addView(subtitle);

        TextView loginLabel = createLabel("Логин");
        content.addView(loginLabel);

        usernameInput = createInput("Введите логин");
        usernameInput.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_NORMAL
        );
        content.addView(usernameInput);

        TextView passwordLabel = createLabel("Пароль");
        LinearLayout.LayoutParams passwordLabelParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        passwordLabelParams.topMargin = dp(18);
        content.addView(passwordLabel, passwordLabelParams);

        passwordInput = createInput("Введите пароль");
        passwordInput.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
        passwordInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        content.addView(passwordInput);

        loginButton = new Button(this);
        loginButton.setText("Войти в систему");
        loginButton.setTextSize(15);
        loginButton.setTypeface(Typeface.DEFAULT_BOLD);
        loginButton.setTextColor(Color.WHITE);
        loginButton.setAllCaps(false);
        loginButton.setBackground(rounded(BLUE, 14));

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(54)
                );
        buttonParams.topMargin = dp(26);
        content.addView(loginButton, buttonParams);

        progressBar = new ProgressBar(this);
        progressBar.setIndeterminateTintList(
                ColorStateList.valueOf(TEAL)
        );
        progressBar.setVisibility(View.GONE);

        LinearLayout.LayoutParams progressParams =
                new LinearLayout.LayoutParams(
                        dp(36),
                        dp(36)
                );
        progressParams.gravity = Gravity.CENTER;
        progressParams.topMargin = dp(18);
        content.addView(progressBar, progressParams);

        errorText = new TextView(this);
        errorText.setTextColor(RED);
        errorText.setTextSize(13);
        errorText.setGravity(Gravity.CENTER);
        errorText.setPadding(0, dp(12), 0, 0);
        content.addView(errorText);

        root.addView(
                content,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );

        TextView footer = new TextView(this);
        footer.setText("FITNESS CLUB  •  MANAGEMENT");
        footer.setTextSize(10);
        footer.setLetterSpacing(0.12f);
        footer.setTextColor(MUTED);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(24), 0, 0);

        root.addView(footer);

        scroll.addView(root);
        setContentView(scroll);

        loginButton.setOnClickListener(v -> login());

        passwordInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                login();
                return true;
            }
            return false;
        });
    }

    private TextView createLabel(String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(13);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setTextColor(WHITE);
        label.setPadding(0, 0, 0, dp(8));
        return label;
    }

    private EditText createInput(String hint) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(15);
        input.setTextColor(WHITE);
        input.setHintTextColor(MUTED);
        input.setHint(hint);
        input.setPadding(dp(16), 0, dp(16), 0);
        input.setBackground(rounded(SURFACE_LIGHT, 12));
        input.setSelectAllOnFocus(false);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(54)
                );

        input.setLayoutParams(params);
        return input;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private int dp(int value) {
        return Math.round(
                value * getResources().getDisplayMetrics().density
        );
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

        ApiModels.LoginRequest request =
                new ApiModels.LoginRequest(username, password);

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
        loginButton.setAlpha(loading ? 0.6f : 1f);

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