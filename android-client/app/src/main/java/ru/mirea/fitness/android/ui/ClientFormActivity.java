package ru.mirea.fitness.android.ui;

import android.os.Bundle;
import android.view.View;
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

public class ClientFormActivity extends AppCompatActivity {

    private long clientId = -1;

    private EditText nameInput;
    private EditText emailInput;
    private EditText phoneInput;
    private EditText birthDateInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        clientId = getIntent().getLongExtra("client_id", -1);

        createInterface();

        if (clientId > 0) {
            loadClient();
        }
    }

    private void createInterface() {

        ScrollView scroll = new ScrollView(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(30, 30, 30, 30);

        TextView title = new TextView(this);

        title.setText(
                clientId > 0
                        ? "Редактирование клиента"
                        : "Новый клиент"
        );

        title.setTextSize(24);

        nameInput = createField("ФИО");

        emailInput = createField("Email");

        phoneInput = createField("Телефон");

        birthDateInput = createField(
                "Дата рождения (ГГГГ-ММ-ДД)"
        );

        Button saveButton = new Button(this);
        saveButton.setText("Сохранить");

        saveButton.setOnClickListener(v -> saveClient());

        root.addView(title);
        root.addView(nameInput);
        root.addView(emailInput);
        root.addView(phoneInput);
        root.addView(birthDateInput);
        root.addView(saveButton);

        scroll.addView(root);

        setContentView(scroll);
    }

    private EditText createField(String hint) {

        EditText input = new EditText(this);

        input.setHint(hint);

        input.setSingleLine(true);

        input.setPadding(10, 15, 10, 15);

        return input;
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

                        if (!response.isSuccessful()
                                || response.body() == null) {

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
                    public void onFailure(
                            Call<ApiModels.Client> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка загрузки клиента");
                    }
                });
    }

    private void saveClient() {

        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String birthDate = birthDateInput.getText().toString().trim();

        if (name.isEmpty()
                || email.isEmpty()
                || phone.isEmpty()
                || birthDate.isEmpty()) {

            showMessage("Заполните все обязательные поля");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showMessage("Некорректный email");
            return;
        }

        if (!birthDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            showMessage("Дата должна иметь формат ГГГГ-ММ-ДД");
            return;
        }

        try {
            java.time.LocalDate date =
                    java.time.LocalDate.parse(birthDate);

            if (!date.isBefore(java.time.LocalDate.now())) {
                showMessage("Дата рождения должна быть в прошлом");
                return;
            }

        } catch (Exception e) {
            showMessage("Некорректная дата рождения");
            return;
        }

        ApiModels.ClientRequest request =
                new ApiModels.ClientRequest(
                        name,
                        email,
                        phone,
                        birthDate
                );

        Call<ApiModels.Client> call;

        if (clientId > 0) {

            call = ApiClient.getApi(getApplicationContext())
                    .updateClient(clientId, request);

        } else {

            call = ApiClient.getApi(getApplicationContext())
                    .createClient(request);
        }

        call.enqueue(new Callback<ApiModels.Client>() {

            @Override
            public void onResponse(
                    Call<ApiModels.Client> call,
                    Response<ApiModels.Client> response
            ) {

                if (response.isSuccessful()) {

                    showMessage(
                            clientId > 0
                                    ? "Клиент обновлён"
                                    : "Клиент создан"
                    );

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
            public void onFailure(
                    Call<ApiModels.Client> call,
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
}
