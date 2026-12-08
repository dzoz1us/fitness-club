package ru.mirea.fitness.android.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;

public class MembershipApplicationFormActivity extends AppCompatActivity {

    private Spinner clientSpinner;
    private Spinner typeSpinner;
    private Spinner statusSpinner;

    private EditText priceInput;
    private EditText startDateInput;
    private EditText commentInput;

    private Button saveButton;

    private final List<ApiModels.Client> clients = new ArrayList<>();
    private final List<ApiModels.MembershipType> membershipTypes =
            new ArrayList<>();

    private ApiModels.MembershipApplication existingApplication;

    private long applicationId = -1;

    private boolean clientsLoaded = false;
    private boolean typesLoaded = false;
    private boolean applicationLoaded = false;
    private boolean saving = false;

    private final String[] statuses = {
            "NEW",
            "APPROVED",
            "REJECTED",
            "CANCELLED",
            "COMPLETED"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        applicationId = getIntent().getLongExtra("application_id", -1);
        applicationLoaded = applicationId <= 0;

        createInterface();

        loadClients();
        loadMembershipTypes();

        if (applicationId > 0) {
            loadApplication();
        }
    }

    private void createInterface() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(ClientUi.BACKGROUND);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(
                ClientUi.dp(this, 20),
                ClientUi.dp(this, 22),
                ClientUi.dp(this, 20),
                ClientUi.dp(this, 24)
        );

        String title = applicationId > 0
                ? "Редактирование заявки"
                : "Новая заявка";

        root.addView(ClientUi.heading(this, title));

        root.addView(ClientUi.text(
                this,
                "Заполните данные заявки на абонемент",
                13,
                ClientUi.MUTED
        ));

        ClientUi.space(root, this, 20);

        LinearLayout form = ClientUi.card(this);

        clientSpinner = new Spinner(this);
        typeSpinner = new Spinner(this);
        statusSpinner = new Spinner(this);

        priceInput = ClientUi.edit(this, "Стоимость абонемента");
        priceInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        startDateInput = ClientUi.edit(this, "Дата начала (ГГГГ-ММ-ДД)");

        commentInput = ClientUi.edit(this, "Комментарий");
        commentInput.setSingleLine(false);
        commentInput.setMinLines(3);
        commentInput.setGravity(android.view.Gravity.TOP);

        addField(form, "Клиент", clientSpinner);
        addField(form, "Тип абонемента", typeSpinner);
        addField(form, "Статус заявки", statusSpinner);

        form.addView(priceInput);
        ClientUi.space(form, this, 14);

        form.addView(startDateInput);
        ClientUi.space(form, this, 14);

        form.addView(commentInput);

        ClientUi.addCard(root, form, this);

        saveButton = ClientUi.button(
                this,
                applicationId > 0 ? "Сохранить изменения" : "Создать заявку",
                ClientUi.PRIMARY
        );
        saveButton.setOnClickListener(v -> saveApplication());
        saveButton.setEnabled(false);

        root.addView(saveButton);
        ClientUi.space(root, this, 8);

        Button cancelButton = ClientUi.button(
                this, "Отмена", ClientUi.SURFACE
        );
        cancelButton.setOnClickListener(v -> finish());

        root.addView(cancelButton);

        scroll.addView(root);
        setContentView(scroll);
    }

    private void addField(
            LinearLayout parent,
            String label,
            View field
    ) {
        parent.addView(ClientUi.text(
                this, label, 13, ClientUi.MUTED
        ));
        ClientUi.space(parent, this, 5);
        parent.addView(field);
        ClientUi.space(parent, this, 14);
    }

    private void loadClients() {
        java.util.Map<String, String> params = new java.util.HashMap<>();
        params.put("page", "0");
        params.put("size", "100");
        params.put("sortBy", "id");
        params.put("direction", "desc");

        ApiClient.getApi(getApplicationContext())
                .getClients(params)
                .enqueue(new Callback<ApiModels.Page<ApiModels.Client>>() {
                    @Override
                    public void onResponse(
                            Call<ApiModels.Page<ApiModels.Client>> call,
                            Response<ApiModels.Page<ApiModels.Client>> response
                    ) {
                        if (!response.isSuccessful() || response.body() == null) {
                            showMessage("Не удалось загрузить список клиентов");
                            return;
                        }

                        clients.clear();

                        if (response.body().content != null) {
                            clients.addAll(response.body().content);
                        }

                        clientsLoaded = true;
                        updateFormData();
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.Page<ApiModels.Client>> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка загрузки клиентов");
                    }
                });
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
                        if (!response.isSuccessful() || response.body() == null) {
                            showMessage("Не удалось загрузить типы абонементов");
                            return;
                        }

                        membershipTypes.clear();

                        for (ApiModels.MembershipType type : response.body()) {
                            if (Boolean.TRUE.equals(type.active)) {
                                membershipTypes.add(type);
                            }
                        }

                        typesLoaded = true;
                        updateFormData();
                    }

                    @Override
                    public void onFailure(
                            Call<List<ApiModels.MembershipType>> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка загрузки типов абонементов");
                    }
                });
    }

    private void loadApplication() {
        ApiClient.getApi(getApplicationContext())
                .getApplication(applicationId)
                .enqueue(new Callback<ApiModels.MembershipApplication>() {
                    @Override
                    public void onResponse(
                            Call<ApiModels.MembershipApplication> call,
                            Response<ApiModels.MembershipApplication> response
                    ) {
                        if (!response.isSuccessful() || response.body() == null) {
                            showMessage("Не удалось загрузить заявку");
                            finish();
                            return;
                        }

                        existingApplication = response.body();
                        applicationLoaded = true;
                        updateFormData();
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.MembershipApplication> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка загрузки заявки");
                        finish();
                    }
                });
    }

    private void updateFormData() {
        if (!clientsLoaded || !typesLoaded || !applicationLoaded) {
            return;
        }

        if (clients.isEmpty()) {
            showMessage("Нет доступных клиентов");
            return;
        }

        if (membershipTypes.isEmpty()) {
            showMessage("Нет активных типов абонементов");
            return;
        }

        List<String> clientNames = new ArrayList<>();

        for (ApiModels.Client client : clients) {
            clientNames.add(
                    safe(client.fullName) + " · " + safe(client.email)
            );
        }

        ArrayAdapter<String> clientAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                clientNames
        );
        clientAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        clientSpinner.setAdapter(clientAdapter);

        List<String> typeNames = new ArrayList<>();

        for (ApiModels.MembershipType type : membershipTypes) {
            typeNames.add(
                    safe(type.name) + " · " + type.durationMonths + " мес."
            );
        }

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                typeNames
        );
        typeAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        typeSpinner.setAdapter(typeAdapter);

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses
        );
        statusAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        statusSpinner.setAdapter(statusAdapter);

        if (existingApplication != null) {
            selectClient(existingApplication.clientId);
            selectMembershipType(existingApplication.membershipType);
            selectStatus(existingApplication.status);

            priceInput.setText(existingApplication.price);
            startDateInput.setText(existingApplication.startDate);
            commentInput.setText(existingApplication.comment);
        } else {
            priceInput.setText("0.01");
            startDateInput.setText(LocalDate.now().toString());
            statusSpinner.setSelection(0);
        }

        saveButton.setEnabled(true);
    }

    private void selectClient(Long clientId) {
        if (clientId == null) return;

        for (int i = 0; i < clients.size(); i++) {
            if (clientId.equals(clients.get(i).id)) {
                clientSpinner.setSelection(i);
                return;
            }
        }
    }

    private void selectMembershipType(String code) {
        if (code == null) return;

        for (int i = 0; i < membershipTypes.size(); i++) {
            if (code.equalsIgnoreCase(membershipTypes.get(i).code)) {
                typeSpinner.setSelection(i);
                return;
            }
        }
    }

    private void selectStatus(String status) {
        if (status == null) return;

        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equalsIgnoreCase(status)) {
                statusSpinner.setSelection(i);
                return;
            }
        }
    }

    private void saveApplication() {
        if (saving) return;

        int clientPosition = clientSpinner.getSelectedItemPosition();
        int typePosition = typeSpinner.getSelectedItemPosition();

        if (clientPosition < 0 || clientPosition >= clients.size()
                || typePosition < 0 || typePosition >= membershipTypes.size()) {
            showMessage("Выберите клиента и тип абонемента");
            return;
        }

        String priceValue = priceInput.getText().toString()
                .trim()
                .replace(',', '.');

        String dateValue = startDateInput.getText().toString().trim();
        String commentValue = commentInput.getText().toString().trim();
        String statusValue = String.valueOf(statusSpinner.getSelectedItem());

        if (priceValue.isEmpty() || dateValue.isEmpty()) {
            showMessage("Укажите стоимость и дату начала");
            return;
        }

        BigDecimal price;

        try {
            price = new BigDecimal(priceValue);
        } catch (NumberFormatException e) {
            showMessage("Проверьте стоимость");
            return;
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            showMessage("Стоимость должна быть больше нуля");
            return;
        }

        try {
            LocalDate.parse(dateValue);
        } catch (Exception e) {
            showMessage("Дата должна быть в формате ГГГГ-ММ-ДД");
            return;
        }

        ApiModels.Client selectedClient = clients.get(clientPosition);
        ApiModels.MembershipType selectedType =
                membershipTypes.get(typePosition);

        ApiModels.MembershipApplicationRequest request =
                new ApiModels.MembershipApplicationRequest(
                        selectedClient.id,
                        selectedType.code,
                        statusValue,
                        price.toPlainString(),
                        dateValue,
                        commentValue
                );

        saving = true;
        saveButton.setEnabled(false);
        saveButton.setText("Сохранение...");

        Call<ApiModels.MembershipApplication> call =
                applicationId > 0
                        ? ApiClient.getApi(getApplicationContext())
                                .updateApplication(applicationId, request)
                        : ApiClient.getApi(getApplicationContext())
                                .createApplication(request);

        call.enqueue(new Callback<ApiModels.MembershipApplication>() {
            @Override
            public void onResponse(
                    Call<ApiModels.MembershipApplication> call,
                    Response<ApiModels.MembershipApplication> response
            ) {
                saving = false;
                saveButton.setEnabled(true);
                saveButton.setText(
                        applicationId > 0
                                ? "Сохранить изменения"
                                : "Создать заявку"
                );

                if (response.isSuccessful()) {
                    showMessage(
                            applicationId > 0
                                    ? "Заявка обновлена"
                                    : "Заявка создана"
                    );
                    setResult(RESULT_OK);
                    finish();
                } else {
                    showMessage(
                            "Ошибка сохранения заявки: HTTP " + response.code()
                    );
                }
            }

            @Override
            public void onFailure(
                    Call<ApiModels.MembershipApplication> call,
                    Throwable t
            ) {
                saving = false;
                saveButton.setEnabled(true);
                saveButton.setText(
                        applicationId > 0
                                ? "Сохранить изменения"
                                : "Создать заявку"
                );
                showMessage("Ошибка соединения");
            }
        });
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
