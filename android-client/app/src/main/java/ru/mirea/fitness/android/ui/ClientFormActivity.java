package ru.mirea.fitness.android.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClientFormActivity extends AppCompatActivity {

    private long clientId = -1;

    private EditText nameInput;
    private EditText emailInput;
    private EditText phoneInput;
    private EditText birthDateInput;
    private Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        clientId = getIntent().getLongExtra("client_id", -1);

        createInterface();

        if (clientId > 0) loadClient();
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

        root.addView(ClientUi.heading(
                this,
                clientId > 0 ? "Редактирование клиента" : "Новый клиент"
        ));

        root.addView(ClientUi.text(
                this, "Заполните данные клиента", 13, ClientUi.MUTED
        ));
        ClientUi.space(root, this, 20);

        LinearLayout form = ClientUi.card(this);

        nameInput = ClientUi.edit(this, "ФИО");
        emailInput = ClientUi.edit(this, "Email");
        emailInput.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        phoneInput = ClientUi.edit(this, "Телефон");
        phoneInput.setInputType(android.text.InputType.TYPE_CLASS_PHONE);

        birthDateInput = ClientUi.edit(this, "Дата рождения (ГГГГ-ММ-ДД)");

        form.addView(nameInput);
        ClientUi.space(form, this, 14);
        form.addView(emailInput);
        ClientUi.space(form, this, 14);
        form.addView(phoneInput);
        ClientUi.space(form, this, 14);
        form.addView(birthDateInput);

        ClientUi.addCard(root, form, this);

        saveButton = ClientUi.button(
                this,
                clientId > 0 ? "Сохранить изменения" : "Создать клиента",
                ClientUi.PRIMARY
        );
        saveButton.setOnClickListener(v -> saveClient());
        root.addView(saveButton);

        ClientUi.space(root, this, 8);

        Button cancelButton = ClientUi.button(this, "Отмена", ClientUi.SURFACE);
        cancelButton.setOnClickListener(v -> finish());
        root.addView(cancelButton);

        scroll.addView(root);
        setContentView(scroll);
    }

    private void loadClient() {
        ApiClient.getApi(getApplicationContext())
                .getClient(clientId)
                .enqueue(new Callback<ApiModels.Client>() {
                    @Override
                    public void onResponse(
                            Call<ApiModels.Client> call,
                            Response<ApiModels.Client> response
                    ) {
                        if (!response.isSuccessful() || response.body() == null) {
                            showMessage("Клиент не найден");
                            finish();
                            return;
                        }

                        ApiModels.Client client = response.body();
                        nameInput.setText(client.fullName);
                        emailInput.setText(client.email);
                        phoneInput.setText(client.phone);
                        birthDateInput.setText(client.birthDate);
                    }

                    @Override
                    public void onFailure(Call<ApiModels.Client> call, Throwable t) {
                        showMessage("Ошибка загрузки клиента");
                    }
                });
    }

    private void saveClient() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String birthDate = birthDateInput.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty()
                || phone.isEmpty() || birthDate.isEmpty()) {
            showMessage("Заполните все поля");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showMessage("Некорректный email");
            return;
        }

        try {
            java.time.LocalDate date = java.time.LocalDate.parse(birthDate);

            if (!date.isBefore(java.time.LocalDate.now())) {
                showMessage("Дата рождения должна быть в прошлом");
                return;
            }
        } catch (Exception e) {
            showMessage("Дата должна быть в формате ГГГГ-ММ-ДД");
            return;
        }

        ApiModels.ClientRequest request = new ApiModels.ClientRequest(
                name, email, phone, birthDate
        );

        saveButton.setEnabled(false);
        saveButton.setText("Сохранение...");

        Call<ApiModels.Client> call = clientId > 0
                ? ApiClient.getApi(getApplicationContext()).updateClient(clientId, request)
                : ApiClient.getApi(getApplicationContext()).createClient(request);

        call.enqueue(new Callback<ApiModels.Client>() {
            @Override
            public void onResponse(
                    Call<ApiModels.Client> call,
                    Response<ApiModels.Client> response
            ) {
                saveButton.setEnabled(true);
                saveButton.setText(
                        clientId > 0 ? "Сохранить изменения" : "Создать клиента"
                );

                if (response.isSuccessful()) {
                    showMessage(clientId > 0 ? "Клиент обновлён" : "Клиент создан");
                    finish();
                } else {
                    showMessage(
                            response.code() == 409
                                    ? "Клиент с таким email уже существует"
                                    : "Ошибка сохранения клиента"
                    );
                }
            }

            @Override
            public void onFailure(Call<ApiModels.Client> call, Throwable t) {
                saveButton.setEnabled(true);
                saveButton.setText(
                        clientId > 0 ? "Сохранить изменения" : "Создать клиента"
                );
                showMessage("Ошибка соединения");
            }
        });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}