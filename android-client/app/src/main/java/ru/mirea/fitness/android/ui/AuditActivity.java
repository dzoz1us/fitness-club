package ru.mirea.fitness.android.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuditActivity extends AppCompatActivity {

    private LinearLayout container;
    private EditText usernameInput;
    private EditText actionInput;
    private EditText entityInput;
    private TextView pageInfo;

    private int page = 0;
    private final int pageSize = 20;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        createInterface();
        loadLogs();
    }

    private void createInterface() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(ClientUi.BACKGROUND);

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(
                ClientUi.dp(this, 18),
                ClientUi.dp(this, 20),
                ClientUi.dp(this, 18),
                ClientUi.dp(this, 24)
        );

        container.addView(ClientUi.heading(this, "Журнал аудита"));
        container.addView(ClientUi.text(
                this, "История действий пользователей", 13, ClientUi.MUTED
        ));
        ClientUi.space(container, this, 16);

        LinearLayout filters = ClientUi.card(this);

        usernameInput = ClientUi.edit(this, "Имя пользователя");
        actionInput = ClientUi.edit(this, "Действие");
        entityInput = ClientUi.edit(this, "Тип сущности");

        Button search = ClientUi.button(this, "Применить фильтры", ClientUi.PRIMARY);
        search.setOnClickListener(v -> {
            page = 0;
            loadLogs();
        });

        filters.addView(usernameInput);
        ClientUi.space(filters, this, 8);
        filters.addView(actionInput);
        ClientUi.space(filters, this, 8);
        filters.addView(entityInput);
        ClientUi.space(filters, this, 10);
        filters.addView(search);

        ClientUi.addCard(container, filters, this);

        pageInfo = ClientUi.text(this, "", 12, ClientUi.MUTED);
        container.addView(pageInfo);
        ClientUi.space(container, this, 10);

        LinearLayout pagination = new LinearLayout(this);

        Button previous = ClientUi.button(this, "Назад", ClientUi.SURFACE);
        previous.setOnClickListener(v -> {
            if (page > 0) {
                page--;
                loadLogs();
            }
        });

        Button next = ClientUi.button(this, "Далее", ClientUi.SURFACE);
        next.setOnClickListener(v -> {
            page++;
            loadLogs();
        });

        pagination.addView(previous, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
        ));
        pagination.addView(next, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
        ));

        container.addView(pagination);

        scroll.addView(container);
        setContentView(scroll);
    }

    private void loadLogs() {
        container.removeViews(
                6, Math.max(0, container.getChildCount() - 6)
        );

        Map<String, String> params = new HashMap<>();

        String username = usernameInput.getText().toString().trim();
        String action = actionInput.getText().toString().trim();
        String entity = entityInput.getText().toString().trim();

        if (!username.isEmpty()) params.put("username", username);
        if (!action.isEmpty()) params.put("action", action);
        if (!entity.isEmpty()) params.put("entityType", entity);

        params.put("page", String.valueOf(page));
        params.put("size", String.valueOf(pageSize));

        ApiClient.getApi(getApplicationContext())
                .getAuditLogs(params)
                .enqueue(new Callback<ApiModels.Page<ApiModels.AuditLog>>() {
                    @Override
                    public void onResponse(
                            Call<ApiModels.Page<ApiModels.AuditLog>> call,
                            Response<ApiModels.Page<ApiModels.AuditLog>> response
                    ) {
                        if (!response.isSuccessful() || response.body() == null) {
                            showMessage("Доступ запрещён или ошибка загрузки");
                            return;
                        }

                        ApiModels.Page<ApiModels.AuditLog> result = response.body();

                        pageInfo.setText(
                                "Страница " + (result.number + 1)
                                        + " из " + result.totalPages
                                        + "  •  Всего событий: " + result.totalElements
                        );

                        for (ApiModels.AuditLog log : result.content) addLog(log);
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.Page<ApiModels.AuditLog>> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка соединения");
                    }
                });
    }

    private void addLog(ApiModels.AuditLog log) {
        LinearLayout card = ClientUi.card(this);

        TextView title = ClientUi.text(
                this, "Событие №" + log.id, 16, ClientUi.TEXT
        );
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView details = ClientUi.text(
                this,
                "Пользователь: " + log.username
                        + "\nДействие: " + log.action
                        + "\nТип сущности: " + log.entityType
                        + "\nID сущности: " + log.entityId
                        + "\nМетод: " + log.requestMethod
                        + "\nПуть: " + log.requestPath
                        + "\nУспешно: " + (log.success ? "Да" : "Нет")
                        + "\nДата: " + log.createdAt
                        + "\nCorrelation ID: " + log.correlationId,
                13,
                ClientUi.MUTED
        );

        card.addView(title);
        ClientUi.space(card, this, 8);
        card.addView(details);

        ClientUi.addCard(container, card, this);
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}