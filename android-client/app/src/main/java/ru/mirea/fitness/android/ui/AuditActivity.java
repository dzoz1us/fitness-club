package ru.mirea.fitness.android.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.HashMap;
import java.util.Map;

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

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(25, 25, 25, 25);

        TextView title = new TextView(this);
        title.setText("Журнал аудита");
        title.setTextSize(24);

        usernameInput = createInput("Имя пользователя");
        actionInput = createInput("Действие");
        entityInput = createInput("Тип сущности");

        Button searchButton = new Button(this);
        searchButton.setText("Поиск");

        searchButton.setOnClickListener(v -> {
            page = 0;
            loadLogs();
        });

        Button previous = new Button(this);
        previous.setText("Назад");

        previous.setOnClickListener(v -> {
            if (page > 0) {
                page--;
                loadLogs();
            }
        });

        Button next = new Button(this);
        next.setText("Далее");

        next.setOnClickListener(v -> {
            page++;
            loadLogs();
        });

        pageInfo = new TextView(this);

        container.addView(title);
        container.addView(usernameInput);
        container.addView(actionInput);
        container.addView(entityInput);
        container.addView(searchButton);
        container.addView(pageInfo);
        container.addView(previous);
        container.addView(next);

        scroll.addView(container);

        setContentView(scroll);
    }

    private EditText createInput(String hint) {

        EditText input = new EditText(this);
        input.setHint(hint);

        return input;
    }

    private void loadLogs() {

        container.removeViews(
                8,
                Math.max(0, container.getChildCount() - 8)
        );

        String username = usernameInput.getText()
                .toString()
                .trim();

        String action = actionInput.getText()
                .toString()
                .trim();

        String entity = entityInput.getText()
                .toString()
                .trim();

        Map<String, String> params = new HashMap<>();

        if (!username.isEmpty()) {
            params.put("username", username);
        }

        if (!action.isEmpty()) {
            params.put("action", action);
        }

        if (!entity.isEmpty()) {
            params.put("entityType", entity);
        }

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

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            showMessage("Доступ запрещён или ошибка загрузки");
                            return;
                        }

                        ApiModels.Page<ApiModels.AuditLog> result =
                                response.body();

                        pageInfo.setText(
                                "Страница: " + (result.number + 1)
                                        + " из " + result.totalPages
                                        + "\nВсего событий: "
                                        + result.totalElements
                        );

                        for (ApiModels.AuditLog log : result.content) {
                            addLog(log);
                        }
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

        TextView item = new TextView(this);

        item.setPadding(10, 18, 10, 18);
        item.setTextSize(14);

        item.setText(
                "Событие №" + log.id
                        + "\nПользователь: " + log.username
                        + "\nДействие: " + log.action
                        + "\nТип сущности: " + log.entityType
                        + "\nID сущности: " + log.entityId
                        + "\nHTTP: " + log.requestMethod
                        + "\nПуть: " + log.requestPath
                        + "\nУспешно: " + log.success
                        + "\nCorrelation ID: " + log.correlationId
                        + "\nДата: " + log.createdAt
        );

        container.addView(item);

        container.addView(new ViewDivider(this));
    }

    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}
