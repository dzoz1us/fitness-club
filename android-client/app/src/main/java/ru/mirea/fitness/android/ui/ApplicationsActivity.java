package ru.mirea.fitness.android.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApplicationsActivity extends AppCompatActivity {

    private LinearLayout container;

    private EditText searchInput;

    private TextView pageInfo;

    private int page = 0;
    private final int pageSize = 15;

    private boolean archivedMode = false;

    private List<ApiModels.MembershipType> membershipTypes =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        createInterface();

        loadMembershipTypes();
        loadApplications();
    }

    private void createInterface() {

        ScrollView scroll = new ScrollView(this);

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(25, 25, 25, 25);

        scroll.addView(container);

        TextView title = new TextView(this);
        title.setText("Заявки на абонементы");
        title.setTextSize(24);

        searchInput = new EditText(this);
        searchInput.setHint("Поиск заявок");

        Button searchButton = new Button(this);
        searchButton.setText("Найти");
        searchButton.setOnClickListener(v -> {
            page = 0;
            loadApplications();
        });

        Button addButton = new Button(this);
        addButton.setText("Создать заявку");
        addButton.setOnClickListener(v -> showApplicationForm(null));

        Button archiveModeButton = new Button(this);
        archiveModeButton.setText("Активные / Архивные");
        archiveModeButton.setOnClickListener(v -> {
            archivedMode = !archivedMode;
            page = 0;
            loadApplications();
        });

        pageInfo = new TextView(this);
        pageInfo.setTextSize(14);

        Button previous = new Button(this);
        previous.setText("Предыдущая");
        previous.setOnClickListener(v -> {
            if (page > 0) {
                page--;
                loadApplications();
            }
        });

        Button next = new Button(this);
        next.setText("Следующая");
        next.setOnClickListener(v -> {
            page++;
            loadApplications();
        });

        container.addView(title);
        container.addView(searchInput);
        container.addView(searchButton);
        container.addView(addButton);
        container.addView(archiveModeButton);
        container.addView(pageInfo);
        container.addView(previous);
        container.addView(next);

        setContentView(scroll);
    }

    private void loadMembershipTypes() {

        ApiClient.getApi(getApplicationContext())
                .getMembershipTypes()
                .enqueue(new Callback<List<ApiModels.MembershipType>>() {

                    @Override
                    public void onResponse(
                            Call<List<ApiModels.MembershipType>> call,
                            Response<List<ApiModels.MembershipType>> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            membershipTypes = response.body();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<ApiModels.MembershipType>> call,
                            Throwable t
                    ) {
                        showMessage("Не удалось загрузить типы абонементов");
                    }
                });
    }

    private void loadApplications() {

        container.removeViews(
                8,
                Math.max(0, container.getChildCount() - 8)
        );

        if (archivedMode) {

            ApiClient.getApi(getApplicationContext())
                    .getArchivedApplications()
                    .enqueue(new Callback<List<ApiModels.MembershipApplication>>() {

                        @Override
                        public void onResponse(
                                Call<List<ApiModels.MembershipApplication>> call,
                                Response<List<ApiModels.MembershipApplication>> response
                        ) {

                            if (!response.isSuccessful()
                                    || response.body() == null) {

                                showMessage("Ошибка загрузки архива");
                                return;
                            }

                            List<ApiModels.MembershipApplication> items =
                                    response.body();

                            pageInfo.setText(
                                    "Архивных заявок: " + items.size()
                            );

                            for (ApiModels.MembershipApplication item : items) {
                                addApplicationItem(item, true);
                            }
                        }

                        @Override
                        public void onFailure(
                                Call<List<ApiModels.MembershipApplication>> call,
                                Throwable t
                        ) {
                            showMessage("Ошибка соединения");
                        }
                    });

            return;
        }

        String search = searchInput.getText()
                .toString()
                .trim();

        Map<String, String> params = new HashMap<>();

        if (!search.isEmpty()) {
            params.put("search", search);
        }

        params.put("page", String.valueOf(page));
        params.put("size", String.valueOf(pageSize));
        params.put("sortBy", "createdAt");
        params.put("sortDirection", "DESC");

        ApiClient.getApi(getApplicationContext())
                .getApplications(params)
                .enqueue(new Callback<ApiModels.Page<ApiModels.MembershipApplication>>() {

                    @Override
                    public void onResponse(
                            Call<ApiModels.Page<ApiModels.MembershipApplication>> call,
                            Response<ApiModels.Page<ApiModels.MembershipApplication>> response
                    ) {

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            showMessage("Ошибка загрузки заявок");
                            return;
                        }

                        ApiModels.Page<ApiModels.MembershipApplication> result =
                                response.body();

                        pageInfo.setText(
                                "Страница: " + (result.number + 1)
                                        + " из " + result.totalPages
                                        + "\nВсего заявок: "
                                        + result.totalElements
                        );

                        for (ApiModels.MembershipApplication item :
                                result.content) {

                            addApplicationItem(item, false);
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.Page<ApiModels.MembershipApplication>> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка соединения");
                    }
                });
    }

    private void addApplicationItem(
            ApiModels.MembershipApplication item,
            boolean archived
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(12, 15, 12, 15);

        TextView info = new TextView(this);

        info.setText(
                "Заявка №" + item.id
                        + "\nКлиент: " + item.clientFullName
                        + "\nТип: " + item.membershipTypeName
                        + "\nСтоимость: " + item.price
                        + "\nДата начала: " + item.startDate
                        + "\nСтатус: " + item.status
                        + "\nКомментарий: " + item.comment
        );

        info.setTextSize(15);

        card.addView(info);

        Button editButton = new Button(this);
        editButton.setText(
                archived ? "Восстановить" : "Редактировать"
        );

        editButton.setOnClickListener(v -> {

            if (archived) {
                restoreApplication(item.id);
            } else {
                showApplicationForm(item);
            }
        });

        card.addView(editButton);

        if (!archived) {

            Button archiveButton = new Button(this);
            archiveButton.setText("Архивировать");

            archiveButton.setOnClickListener(v ->
                    archiveApplication(item.id)
            );

            card.addView(archiveButton);
        }

        container.addView(card);

        ViewDivider divider = new ViewDivider(this);
        container.addView(divider);
    }

    private void showApplicationForm(
            ApiModels.MembershipApplication existing
    ) {

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(15, 5, 15, 5);

        EditText clientId = createInput("ID клиента");
        EditText type = createInput("Код типа абонемента");
        EditText status = createInput("NEW / APPROVED / REJECTED / CANCELLED / COMPLETED");
        EditText price = createInput("Стоимость");
        EditText startDate = createInput("Дата начала ГГГГ-ММ-ДД");
        EditText comment = createInput("Комментарий");

        form.addView(clientId);
        form.addView(type);
        form.addView(status);
        form.addView(price);
        form.addView(startDate);
        form.addView(comment);

        if (existing != null) {

            clientId.setText(String.valueOf(existing.clientId));
            type.setText(existing.membershipType);
            status.setText(existing.status);
            price.setText(existing.price);
            startDate.setText(existing.startDate);
            comment.setText(existing.comment);
        }

        new AlertDialog.Builder(this)
                .setTitle(
                        existing == null
                                ? "Создание заявки"
                                : "Изменение заявки"
                )
                .setView(form)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", (dialog, which) -> {

                    try {

                        long id = Long.parseLong(
                                clientId.getText().toString().trim()
                        );

                        String typeValue = type.getText().toString().trim();

                        String statusValue = status.getText()
                                .toString()
                                .trim()
                                .toUpperCase();

                        String priceValue = price.getText()
                                .toString()
                                .trim();

                        String dateValue = startDate.getText()
                                .toString()
                                .trim();

                        String commentValue = comment.getText()
                                .toString()
                                .trim();

                        if (typeValue.isEmpty()
                                || priceValue.isEmpty()
                                || dateValue.isEmpty()) {

                            showMessage("Заполните обязательные поля");
                            return;
                        }

                        java.time.LocalDate.parse(dateValue);

                        new java.math.BigDecimal(priceValue);

                        ApiModels.MembershipApplicationRequest request =
                                new ApiModels.MembershipApplicationRequest(
                                        id,
                                        typeValue,
                                        statusValue,
                                        priceValue,
                                        dateValue,
                                        commentValue
                                );

                        Call<ApiModels.MembershipApplication> call;

                        if (existing == null) {

                            call = ApiClient.getApi(getApplicationContext())
                                    .createApplication(request);

                        } else {

                            call = ApiClient.getApi(getApplicationContext())
                                    .updateApplication(
                                            existing.id,
                                            request
                                    );
                        }

                        call.enqueue(
                                new Callback<ApiModels.MembershipApplication>() {

                                    @Override
                                    public void onResponse(
                                            Call<ApiModels.MembershipApplication> call,
                                            Response<ApiModels.MembershipApplication> response
                                    ) {

                                        if (response.isSuccessful()) {
                                            showMessage("Заявка сохранена");
                                            loadApplications();
                                        } else {
                                            showMessage(
                                                    "Ошибка сохранения заявки: "
                                                            + response.code()
                                            );
                                        }
                                    }

                                    @Override
                                    public void onFailure(
                                            Call<ApiModels.MembershipApplication> call,
                                            Throwable t
                                    ) {
                                        showMessage("Ошибка соединения");
                                    }
                                }
                        );

                    } catch (Exception e) {
                        showMessage("Проверьте введённые данные");
                    }
                })
                .show();
    }

    private EditText createInput(String hint) {

        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(true);

        return input;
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
                    public void onFailure(
                            Call<Void> call,
                            Throwable t
                    ) {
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
                    public void onFailure(
                            Call<Void> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка соединения");
                    }
                });
    }

    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (container != null) {
            loadApplications();
        }
    }
}
