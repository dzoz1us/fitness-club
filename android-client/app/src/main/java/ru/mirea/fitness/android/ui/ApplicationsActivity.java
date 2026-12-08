package ru.mirea.fitness.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;

public class ApplicationsActivity extends AppCompatActivity {

    private LinearLayout listContainer;
    private EditText searchInput;
    private TextView pageInfo;
    private Button previousButton;
    private Button nextButton;
    private Button archiveModeButton;

    private int page = 0;
    private final int pageSize = 15;

    private boolean archivedMode = false;
    private boolean loading = false;
    private int loadGeneration = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        createInterface();
    }

    private void createInterface() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(ClientUi.BACKGROUND);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(
                ClientUi.dp(this, 18),
                ClientUi.dp(this, 18),
                ClientUi.dp(this, 18),
                ClientUi.dp(this, 24)
        );

        root.addView(ClientUi.heading(this, "Заявки на абонементы"));
        root.addView(ClientUi.text(
                this, "Управление заявками клиентов", 13, ClientUi.MUTED
        ));
        ClientUi.space(root, this, 16);

        LinearLayout searchCard = ClientUi.card(this);

        searchInput = ClientUi.edit(this, "Поиск по клиенту, типу или статусу");

        Button searchButton = ClientUi.button(
                this, "Найти", ClientUi.PRIMARY
        );
        searchButton.setOnClickListener(v -> {
            page = 0;
            loadApplications();
        });

        searchCard.addView(searchInput);
        ClientUi.space(searchCard, this, 8);
        searchCard.addView(searchButton);
        ClientUi.addCard(root, searchCard, this);

        LinearLayout actions = ClientUi.card(this);

        Button addButton = ClientUi.button(
                this, "+ Создать заявку", ClientUi.PRIMARY
        );
        addButton.setOnClickListener(v -> openApplicationForm(-1));

        archiveModeButton = ClientUi.button(
                this, "Показать архив", ClientUi.SURFACE
        );
        archiveModeButton.setOnClickListener(v -> {
            archivedMode = !archivedMode;
            page = 0;
            archiveModeButton.setText(
                    archivedMode ? "Показать активные" : "Показать архив"
            );
            loadApplications();
        });

        Button refreshButton = ClientUi.button(
                this, "Обновить список", ClientUi.SURFACE
        );
        refreshButton.setOnClickListener(v -> loadApplications());

        actions.addView(addButton);
        ClientUi.space(actions, this, 8);
        actions.addView(archiveModeButton);
        ClientUi.space(actions, this, 8);
        actions.addView(refreshButton);

        ClientUi.addCard(root, actions, this);

        pageInfo = ClientUi.text(
                this, "Загрузка заявок...", 12, ClientUi.MUTED
        );
        root.addView(pageInfo);
        ClientUi.space(root, this, 8);

        LinearLayout pagination = new LinearLayout(this);
        pagination.setOrientation(LinearLayout.HORIZONTAL);

        previousButton = ClientUi.button(
                this, "Назад", ClientUi.SURFACE
        );
        previousButton.setOnClickListener(v -> {
            if (page > 0 && !loading) {
                page--;
                loadApplications();
            }
        });

        nextButton = ClientUi.button(
                this, "Далее", ClientUi.SURFACE
        );
        nextButton.setOnClickListener(v -> {
            if (!loading) {
                page++;
                loadApplications();
            }
        });

        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
        );
        half.setMargins(0, 0, ClientUi.dp(this, 5), 0);
        pagination.addView(previousButton, half);

        LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
        );
        second.setMargins(ClientUi.dp(this, 5), 0, 0, 0);
        pagination.addView(nextButton, second);

        root.addView(pagination);
        ClientUi.space(root, this, 12);

        listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(listContainer);

        scroll.addView(
                root,
                new ScrollView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );

        setContentView(scroll);
    }

    private void openApplicationForm(long id) {
        Intent intent = new Intent(
                this,
                MembershipApplicationFormActivity.class
        );

        if (id > 0) {
            intent.putExtra("application_id", id);
        }

        startActivity(intent);
    }

    private void loadApplications() {
        final int generation = ++loadGeneration;

        loading = true;
        listContainer.removeAllViews();
        pageInfo.setText("Загрузка заявок...");
        previousButton.setEnabled(false);
        nextButton.setEnabled(false);

        if (archivedMode) {
            ApiClient.getApi(getApplicationContext())
                    .getArchivedApplications()
                    .enqueue(new Callback<List<ApiModels.MembershipApplication>>() {
                        @Override
                        public void onResponse(
                                Call<List<ApiModels.MembershipApplication>> call,
                                Response<List<ApiModels.MembershipApplication>> response
                        ) {
                            if (generation != loadGeneration) return;

                            loading = false;

                            if (!response.isSuccessful() || response.body() == null) {
                                pageInfo.setText("Ошибка загрузки архива");
                                return;
                            }

                            List<ApiModels.MembershipApplication> items =
                                    response.body();

                            pageInfo.setText("Архивных заявок: " + items.size());

                            for (ApiModels.MembershipApplication item : items) {
                                addApplicationItem(item, true);
                            }
                        }

                        @Override
                        public void onFailure(
                                Call<List<ApiModels.MembershipApplication>> call,
                                Throwable t
                        ) {
                            if (generation != loadGeneration) return;

                            loading = false;
                            pageInfo.setText("Ошибка соединения");
                        }
                    });
            return;
        }

        Map<String, String> params = new HashMap<>();

        String search = searchInput.getText().toString().trim();
        if (!search.isEmpty()) {
            params.put("search", search);
        }

        params.put("page", String.valueOf(page));
        params.put("size", String.valueOf(pageSize));
        params.put("sortBy", "createdAt");
        params.put("direction", "DESC");

        ApiClient.getApi(getApplicationContext())
                .getApplications(params)
                .enqueue(new Callback<ApiModels.Page<ApiModels.MembershipApplication>>() {
                    @Override
                    public void onResponse(
                            Call<ApiModels.Page<ApiModels.MembershipApplication>> call,
                            Response<ApiModels.Page<ApiModels.MembershipApplication>> response
                    ) {
                        if (generation != loadGeneration) return;

                        loading = false;

                        if (!response.isSuccessful() || response.body() == null) {
                            pageInfo.setText(
                                    "Ошибка загрузки заявок: HTTP " + response.code()
                            );
                            return;
                        }

                        ApiModels.Page<ApiModels.MembershipApplication> result =
                                response.body();

                        pageInfo.setText(
                                "Страница: " + (result.number + 1)
                                        + " из " + result.totalPages
                                        + "\nВсего заявок: " + result.totalElements
                        );

                        previousButton.setEnabled(!result.first);
                        nextButton.setEnabled(!result.last);

                        if (result.content != null) {
                            for (ApiModels.MembershipApplication item : result.content) {
                                addApplicationItem(item, false);
                            }
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.Page<ApiModels.MembershipApplication>> call,
                            Throwable t
                    ) {
                        if (generation != loadGeneration) return;

                        loading = false;
                        pageInfo.setText("Ошибка соединения");
                    }
                });
    }

    private void addApplicationItem(
            ApiModels.MembershipApplication item,
            boolean archived
    ) {
        LinearLayout card = ClientUi.card(this);

        String typeName = item.membershipTypeName == null
                ? item.membershipType
                : item.membershipTypeName;

        String comment = item.comment == null || item.comment.trim().isEmpty()
                ? "—"
                : item.comment;

        TextView info = ClientUi.text(
                this,
                "Заявка №" + item.id
                        + "\nКлиент: " + safe(item.clientFullName)
                        + "\nАбонемент: " + safe(typeName)
                        + "\nСтоимость: " + safe(item.price)
                        + "\nДата начала: " + safe(item.startDate)
                        + "\nСтатус: " + formatStatus(item.status)
                        + "\nКомментарий: " + comment,
                14,
                ClientUi.TEXT
        );

        card.addView(info);
        ClientUi.space(card, this, 10);

        Button editButton = ClientUi.button(
                this,
                archived ? "Восстановить" : "Редактировать",
                archived ? ClientUi.SUCCESS : ClientUi.PRIMARY
        );

        editButton.setOnClickListener(v -> {
            if (archived) {
                restoreApplication(item.id);
            } else {
                openApplicationForm(item.id);
            }
        });

        card.addView(editButton);

        if (!archived) {
            ClientUi.space(card, this, 7);

            Button archiveButton = ClientUi.button(
                    this, "Архивировать", ClientUi.DANGER
            );
            archiveButton.setOnClickListener(v -> confirmArchive(item.id));
            card.addView(archiveButton);
        }

        ClientUi.addCard(listContainer, card, this);
    }

    private void confirmArchive(long id) {
        new AlertDialog.Builder(this)
                .setTitle("Архивирование заявки")
                .setMessage("Переместить заявку в архив?")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Архивировать", (dialog, which) ->
                        archiveApplication(id)
                )
                .show();
    }

    private void archiveApplication(long id) {
        ApiClient.getApi(getApplicationContext())
                .archiveApplication(id)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(
                            Call<Void> call,
                            Response<Void> response
                    ) {
                        if (response.isSuccessful()) {
                            showMessage("Заявка архивирована");
                            loadApplications();
                        } else {
                            showMessage("Не удалось архивировать заявку");
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        showMessage("Ошибка соединения");
                    }
                });
    }

    private void restoreApplication(long id) {
        ApiClient.getApi(getApplicationContext())
                .restoreApplication(id)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(
                            Call<Void> call,
                            Response<Void> response
                    ) {
                        if (response.isSuccessful()) {
                            showMessage("Заявка восстановлена");
                            loadApplications();
                        } else {
                            showMessage("Ошибка восстановления");
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        showMessage("Ошибка соединения");
                    }
                });
    }

    private String formatStatus(String status) {
        if (status == null) return "—";

        switch (status.toUpperCase(Locale.ROOT)) {
            case "NEW":
                return "Новая";
            case "APPROVED":
                return "Одобрена";
            case "REJECTED":
                return "Отклонена";
            case "CANCELLED":
                return "Отменена";
            case "COMPLETED":
                return "Завершена";
            default:
                return status;
        }
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (listContainer != null) {
            loadApplications();
        }
    }
}
