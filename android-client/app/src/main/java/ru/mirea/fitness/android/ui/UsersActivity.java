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

import java.util.List;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsersActivity extends AppCompatActivity {

    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        createInterface();
        loadUsers();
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

        container.addView(ClientUi.heading(this, "Пользователи"));
        container.addView(ClientUi.text(
                this, "Управление учётными записями и ролями", 13, ClientUi.MUTED
        ));
        ClientUi.space(container, this, 16);

        Button create = ClientUi.button(
                this, "+ Создать пользователя", ClientUi.PRIMARY
        );
        create.setOnClickListener(v -> showCreateDialog());
        container.addView(create);

        ClientUi.space(container, this, 8);

        Button refresh = ClientUi.button(
                this, "Обновить список", ClientUi.SURFACE
        );
        refresh.setOnClickListener(v -> loadUsers());
        container.addView(refresh);

        ClientUi.space(container, this, 18);
        scroll.addView(container);
        setContentView(scroll);
    }

    private void loadUsers() {
        ApiClient.getApi(getApplicationContext())
                .getUsers()
                .enqueue(new Callback<List<ApiModels.User>>() {
                    @Override
                    public void onResponse(
                            Call<List<ApiModels.User>> call,
                            Response<List<ApiModels.User>> response
                    ) {
                        if (!response.isSuccessful() || response.body() == null) {
                            showMessage("Доступ запрещён или ошибка загрузки");
                            return;
                        }

                        container.removeViews(
                                6, Math.max(0, container.getChildCount() - 6)
                        );

                        for (ApiModels.User user : response.body()) addUser(user);
                    }

                    @Override
                    public void onFailure(
                            Call<List<ApiModels.User>> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка соединения");
                    }
                });
    }

    private void addUser(ApiModels.User user) {
        LinearLayout card = ClientUi.card(this);

        TextView name = ClientUi.text(
                this, user.username, 17, ClientUi.TEXT
        );
        name.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView info = ClientUi.text(
                this,
                "ID: " + user.id
                        + "\nEmail: " + user.email
                        + "\nРоль: " + user.role
                        + "\nСтатус: " + (user.enabled ? "Активен" : "Отключён"),
                13,
                ClientUi.MUTED
        );

        Button edit = ClientUi.button(this, "Изменить", ClientUi.PRIMARY);
        edit.setOnClickListener(v -> showEditDialog(user));

        Button enabled = ClientUi.button(
                this,
                user.enabled ? "Отключить" : "Включить",
                ClientUi.SURFACE
        );
        enabled.setOnClickListener(v -> changeEnabled(user));

        card.addView(name);
        ClientUi.space(card, this, 8);
        card.addView(info);
        ClientUi.space(card, this, 10);
        card.addView(edit);
        ClientUi.space(card, this, 6);
        card.addView(enabled);

        ClientUi.addCard(container, card, this);
    }

    private LinearLayout createForm() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(
                ClientUi.dp(this, 8),
                ClientUi.dp(this, 8),
                ClientUi.dp(this, 8),
                ClientUi.dp(this, 8)
        );
        return form;
    }

    private EditText createInput(String hint) {
        return ClientUi.edit(this, hint);
    }

    private void showCreateDialog() {
        LinearLayout form = createForm();

        EditText username = createInput("Логин");
        EditText email = createInput("Email");
        EditText password = createInput("Пароль (не менее 8 символов)");
        EditText role = createInput("Роль: ADMIN / MANAGER / TRAINER");

        password.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        role.setText("MANAGER");

        form.addView(username);
        ClientUi.space(form, this, 8);
        form.addView(email);
        ClientUi.space(form, this, 8);
        form.addView(password);
        ClientUi.space(form, this, 8);
        form.addView(role);

        new AlertDialog.Builder(this)
                .setTitle("Создание пользователя")
                .setView(form)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Создать", (d, w) -> {
                    String login = username.getText().toString().trim();
                    String mail = email.getText().toString().trim();
                    String pass = password.getText().toString();
                    String userRole = role.getText().toString().trim().toUpperCase();

                    if (login.length() < 3 || pass.length() < 8
                            || !android.util.Patterns.EMAIL_ADDRESS.matcher(mail).matches()
                            || !isValidRole(userRole)) {
                        showMessage("Проверьте введённые данные");
                        return;
                    }

                    ApiClient.getApi(getApplicationContext())
                            .createUser(new ApiModels.UserCreateRequest(
                                    login, mail, pass, userRole
                            ))
                            .enqueue(new Callback<ApiModels.User>() {
                                @Override
                                public void onResponse(
                                        Call<ApiModels.User> call,
                                        Response<ApiModels.User> response
                                ) {
                                    if (response.isSuccessful()) {
                                        showMessage("Пользователь создан");
                                        loadUsers();
                                    } else showMessage("Ошибка создания пользователя");
                                }

                                @Override
                                public void onFailure(Call<ApiModels.User> call, Throwable t) {
                                    showMessage("Ошибка соединения");
                                }
                            });
                })
                .show();
    }

    private void showEditDialog(ApiModels.User user) {
        LinearLayout form = createForm();

        EditText username = createInput("Логин");
        EditText email = createInput("Email");
        EditText role = createInput("Роль: ADMIN / MANAGER / TRAINER");

        username.setText(user.username);
        email.setText(user.email);
        role.setText(user.role);

        form.addView(username);
        ClientUi.space(form, this, 8);
        form.addView(email);
        ClientUi.space(form, this, 8);
        form.addView(role);

        new AlertDialog.Builder(this)
                .setTitle("Редактирование пользователя")
                .setView(form)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String login = username.getText().toString().trim();
                    String mail = email.getText().toString().trim();
                    String userRole = role.getText().toString().trim().toUpperCase();

                    if (login.length() < 3
                            || !android.util.Patterns.EMAIL_ADDRESS.matcher(mail).matches()
                            || !isValidRole(userRole)) {
                        showMessage("Проверьте данные");
                        return;
                    }

                    ApiClient.getApi(getApplicationContext())
                            .updateUser(user.id, new ApiModels.UserUpdateRequest(
                                    login, mail, userRole
                            ))
                            .enqueue(new Callback<ApiModels.User>() {
                                @Override
                                public void onResponse(
                                        Call<ApiModels.User> call,
                                        Response<ApiModels.User> response
                                ) {
                                    if (response.isSuccessful()) {
                                        showMessage("Данные обновлены");
                                        loadUsers();
                                    } else showMessage("Ошибка обновления");
                                }

                                @Override
                                public void onFailure(Call<ApiModels.User> call, Throwable t) {
                                    showMessage("Ошибка соединения");
                                }
                            });
                })
                .show();
    }

    private void changeEnabled(ApiModels.User user) {
        ApiClient.getApi(getApplicationContext())
                .setUserEnabled(
                        user.id,
                        new ApiModels.UserEnabledRequest(!user.enabled)
                )
                .enqueue(new Callback<ApiModels.User>() {
                    @Override
                    public void onResponse(
                            Call<ApiModels.User> call,
                            Response<ApiModels.User> response
                    ) {
                        if (response.isSuccessful()) {
                            showMessage("Статус пользователя изменён");
                            loadUsers();
                        } else showMessage("Ошибка изменения статуса");
                    }

                    @Override
                    public void onFailure(Call<ApiModels.User> call, Throwable t) {
                        showMessage("Ошибка соединения");
                    }
                });
    }

    private boolean isValidRole(String role) {
        return "ADMIN".equals(role)
                || "MANAGER".equals(role)
                || "TRAINER".equals(role);
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}