package ru.mirea.fitness.android.ui;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Collections;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;
import ru.mirea.fitness.android.net.FitnessClubApi;
import ru.mirea.fitness.android.security.SessionManager;

public class MainActivity extends AppCompatActivity {

    private static final int BACKGROUND = Color.rgb(11, 18, 32);
    private static final int SURFACE = Color.rgb(21, 31, 50);
    private static final int SURFACE_LIGHT = Color.rgb(28, 41, 64);
    private static final int BLUE = Color.rgb(59, 130, 246);
    private static final int TEAL = Color.rgb(45, 212, 191);
    private static final int WHITE = Color.rgb(241, 245, 249);
    private static final int MUTED = Color.rgb(167, 180, 200);
    private static final int RED = Color.rgb(251, 113, 133);

    private LinearLayout menuContainer;
    private TextView userInfo;
    private TextView roleInfo;

    private FitnessClubApi api;
    private SessionManager sessionManager;

    private String currentRole = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        api = ApiClient.getApi(this);
        sessionManager = SessionManager.getInstance(this);

        createInterface();
        loadCurrentUser();
    }

    private void createInterface() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(BACKGROUND);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(24), dp(22), dp(28));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout brandBlock = new LinearLayout(this);
        brandBlock.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText("FITNESS CLUB");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(WHITE);
        title.setLetterSpacing(0.04f);

        TextView subtitle = new TextView(this);
        subtitle.setText("ПАНЕЛЬ УПРАВЛЕНИЯ");
        subtitle.setTextSize(10);
        subtitle.setLetterSpacing(0.12f);
        subtitle.setTextColor(MUTED);
        subtitle.setPadding(0, dp(5), 0, 0);

        brandBlock.addView(title);
        brandBlock.addView(subtitle);

        TextView logo = new TextView(this);
        logo.setText("FC");
        logo.setTextSize(17);
        logo.setTypeface(Typeface.DEFAULT_BOLD);
        logo.setTextColor(WHITE);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(rounded(BLUE, 14));

        LinearLayout.LayoutParams logoParams =
                new LinearLayout.LayoutParams(dp(48), dp(48));
        logoParams.gravity = Gravity.CENTER_VERTICAL;

        header.addView(
                brandBlock,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );
        header.addView(logo, logoParams);

        root.addView(header);

        TextView welcome = new TextView(this);
        welcome.setText("Добро пожаловать");
        welcome.setTextSize(22);
        welcome.setTypeface(Typeface.DEFAULT_BOLD);
        welcome.setTextColor(WHITE);
        welcome.setPadding(0, dp(30), 0, dp(15));

        root.addView(welcome);

        LinearLayout profileCard = new LinearLayout(this);
        profileCard.setOrientation(LinearLayout.VERTICAL);
        profileCard.setPadding(dp(18), dp(18), dp(18), dp(18));
        profileCard.setBackground(rounded(SURFACE, 18));

        TextView profileCaption = new TextView(this);
        profileCaption.setText("ВАШ АККАУНТ");
        profileCaption.setTextSize(10);
        profileCaption.setTypeface(Typeface.DEFAULT_BOLD);
        profileCaption.setLetterSpacing(0.12f);
        profileCaption.setTextColor(TEAL);

        userInfo = new TextView(this);
        userInfo.setText("Загрузка пользователя...");
        userInfo.setTextSize(15);
        userInfo.setTextColor(WHITE);
        userInfo.setPadding(0, dp(12), 0, dp(10));

        roleInfo = new TextView(this);
        roleInfo.setText(" ");
        roleInfo.setTextSize(11);
        roleInfo.setTypeface(Typeface.DEFAULT_BOLD);
        roleInfo.setTextColor(TEAL);
        roleInfo.setPadding(dp(10), dp(6), dp(10), dp(6));
        roleInfo.setBackground(rounded(SURFACE_LIGHT, 8));

        profileCard.addView(profileCaption);
        profileCard.addView(userInfo);
        profileCard.addView(
                roleInfo,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );

        LinearLayout.LayoutParams profileParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        profileParams.bottomMargin = dp(28);

        root.addView(profileCard, profileParams);

        TextView sectionTitle = new TextView(this);
        sectionTitle.setText("РАЗДЕЛЫ");
        sectionTitle.setTextSize(11);
        sectionTitle.setTypeface(Typeface.DEFAULT_BOLD);
        sectionTitle.setLetterSpacing(0.14f);
        sectionTitle.setTextColor(MUTED);
        sectionTitle.setPadding(0, 0, 0, dp(14));

        root.addView(sectionTitle);

        menuContainer = new LinearLayout(this);
        menuContainer.setOrientation(LinearLayout.VERTICAL);

        root.addView(menuContainer);

        View spacer = new View(this);
        root.addView(
                spacer,
                new LinearLayout.LayoutParams(
                        1,
                        dp(18)
                )
        );

        TextView logoutButton = new TextView(this);
        logoutButton.setText("Выйти из аккаунта");
        logoutButton.setTextSize(14);
        logoutButton.setTypeface(Typeface.DEFAULT_BOLD);
        logoutButton.setTextColor(RED);
        logoutButton.setGravity(Gravity.CENTER);
        logoutButton.setPadding(dp(16), dp(15), dp(16), dp(15));
        logoutButton.setBackground(
                bordered(RED, 0x00151F32, 14)
        );
        logoutButton.setClickable(true);
        logoutButton.setFocusable(true);

        root.addView(
                logoutButton,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(52)
                )
        );

        logoutButton.setOnClickListener(v -> confirmLogout());

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private void addMenuCard(
            String symbol,
            String title,
            String description,
            Class<?> activity,
            int accentColor
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(15), dp(15), dp(15), dp(15));
        card.setBackground(rounded(SURFACE, 16));
        card.setClickable(true);
        card.setFocusable(true);

        TextView icon = new TextView(this);
        icon.setText(symbol);
        icon.setTextSize(19);
        icon.setTypeface(Typeface.DEFAULT_BOLD);
        icon.setTextColor(accentColor);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(rounded(SURFACE_LIGHT, 12));

        card.addView(
                icon,
                new LinearLayout.LayoutParams(dp(48), dp(48))
        );

        LinearLayout textBlock = new LinearLayout(this);
        textBlock.setOrientation(LinearLayout.VERTICAL);
        textBlock.setPadding(dp(14), 0, dp(8), 0);

        TextView name = new TextView(this);
        name.setText(title);
        name.setTextSize(15);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setTextColor(WHITE);

        TextView detail = new TextView(this);
        detail.setText(description);
        detail.setTextSize(11);
        detail.setTextColor(MUTED);
        detail.setPadding(0, dp(5), 0, 0);

        textBlock.addView(name);
        textBlock.addView(detail);

        card.addView(
                textBlock,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextSize(28);
        arrow.setTextColor(MUTED);
        arrow.setGravity(Gravity.CENTER);

        card.addView(
                arrow,
                new LinearLayout.LayoutParams(dp(25), dp(40))
        );

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        cardParams.bottomMargin = dp(10);

        menuContainer.addView(card, cardParams);

        card.setOnClickListener(v ->
                startActivity(new Intent(this, activity))
        );
    }

    private void addAdminButtons() {
        if (!"ADMIN".equals(currentRole)) {
            return;
        }

        addMenuCard(
                "U",
                "Пользователи",
                "Управление аккаунтами и ролями",
                UsersActivity.class,
                TEAL
        );

        addMenuCard(
                "≡",
                "Журнал аудита",
                "История действий в системе",
                AuditActivity.class,
                BLUE
        );
    }

    private void loadCurrentUser() {
        api.getCurrentUser().enqueue(new Callback<ApiModels.User>() {

            @Override
            public void onResponse(
                    Call<ApiModels.User> call,
                    Response<ApiModels.User> response
            ) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(
                            MainActivity.this,
                            "Не удалось загрузить данные пользователя",
                            Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                ApiModels.User user = response.body();

                currentRole = user.role;

                userInfo.setText(
                        user.username
                                + "\n"
                                + user.email
                );

                roleInfo.setText(
                        "РОЛЬ: " + currentRole
                );

                addMenuCard(
                        "A",
                        "Аналитика",
                        "Показатели и статистика клуба",
                        AnalyticsActivity.class,
                        TEAL
                );

                addMenuCard(
                        "C",
                        "Клиенты",
                        "Клиентская база и карточки клиентов",
                        ClientsActivity.class,
                        BLUE
                );

                addMenuCard(
                        "З",
                        "Заявки на абонементы",
                        "Создание и обработка заявок",
                        ApplicationsActivity.class,
                        TEAL
                );

                addMenuCard(
                        "А",
                        "Виды абонементов",
                        "Справочник тарифов и услуг",
                        MembershipTypesActivity.class,
                        BLUE
                );

                addAdminButtons();
            }

            @Override
            public void onFailure(
                    Call<ApiModels.User> call,
                    Throwable throwable
            ) {
                Toast.makeText(
                        MainActivity.this,
                        "Не удалось загрузить пользователя",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Выход из аккаунта")
                .setMessage(
                        "Вы действительно хотите выйти и перейти "
                                + "к экрану авторизации?"
                )
                .setNegativeButton(
                        "Отмена",
                        (dialog, which) -> dialog.dismiss()
                )
                .setPositiveButton(
                        "Выйти",
                        (dialog, which) -> logout()
                )
                .show();
    }

    private void logout() {
        String refreshToken = sessionManager.getRefreshToken();

        if (refreshToken == null || refreshToken.isEmpty()) {
            finishLogout();
            return;
        }

        api.logout(
                Collections.singletonMap("refreshToken", refreshToken)
        ).enqueue(new Callback<Map<String, String>>() {

            @Override
            public void onResponse(
                    Call<Map<String, String>> call,
                    Response<Map<String, String>> response
            ) {
                finishLogout();
            }

            @Override
            public void onFailure(
                    Call<Map<String, String>> call,
                    Throwable throwable
            ) {
                finishLogout();
            }
        });
    }

    private void finishLogout() {
        sessionManager.clearSession();

        Intent intent = new Intent(
                MainActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private GradientDrawable bordered(
            int strokeColor,
            int fillColor,
            int radius
    ) {
        GradientDrawable drawable = rounded(fillColor, radius);
        drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private int dp(int value) {
        return Math.round(
                value * getResources().getDisplayMetrics().density
        );
    }
}