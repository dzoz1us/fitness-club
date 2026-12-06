package ru.mirea.fitness.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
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

    private LinearLayout root;
    private TextView userInfo;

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

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);
        root.setBackgroundColor(0xFFF5F6FA);

        TextView title = new TextView(this);
        title.setText("FITNESS CLUB");
        title.setTextSize(28);
        title.setTextColor(0xFF172554);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 20, 0, 20);

        userInfo = new TextView(this);
        userInfo.setText("Загрузка пользователя...");
        userInfo.setTextSize(16);
        userInfo.setTextColor(0xFF334155);
        userInfo.setPadding(0, 15, 0, 20);

        root.addView(title);
        root.addView(userInfo);

        // Кнопка выхода всегда доступна на главном экране.
        Button logoutButton = new Button(this);
        logoutButton.setText("Выйти из аккаунта");
        logoutButton.setTextColor(0xFFFFFFFF);
        logoutButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFFDC2626)
        );

        root.addView(logoutButton);

        logoutButton.setOnClickListener(v -> confirmLogout());

        addMenuButton("Аналитика", AnalyticsActivity.class);
        addMenuButton("Клиенты", ClientsActivity.class);

        addMenuButton(
                "Заявки на абонементы",
                ApplicationsActivity.class
        );

        addMenuButton(
                "Виды абонементов",
                MembershipTypesActivity.class
        );

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(root);

        setContentView(scrollView);
    }

    private void addMenuButton(String title, Class<?> activity) {

        Button button = new Button(this);
        button.setText(title);

        root.addView(button);

        button.setOnClickListener(v -> {
            startActivity(new Intent(this, activity));
        });
    }

    private void addAdminButtons() {

        if (!"ADMIN".equals(currentRole)) {
            return;
        }

        addMenuButton("Пользователи", UsersActivity.class);
        addMenuButton("Журнал аудита", AuditActivity.class);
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
                        "Пользователь: " + user.username
                                + "\nEmail: " + user.email
                                + "\nРоль: " + currentRole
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
                .setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Выйти", (dialog, which) -> logout())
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
                // Даже если сервер недоступен, локально завершаем сессию.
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
}
