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

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(25, 25, 25, 25);

        TextView title = new TextView(this);
        title.setText("Управление пользователями");
        title.setTextSize(24);

        Button createButton = new Button(this);
        createButton.setText("Создать пользователя");
        createButton.setOnClickListener(v -> showCreateDialog());

        Button refreshButton = new Button(this);
        refreshButton.setText("Обновить");
        refreshButton.setOnClickListener(v -> loadUsers());

        container.addView(title);
        container.addView(createButton);
        container.addView(refreshButton);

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

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            showMessage("Доступ запрещён или ошибка загрузки");
                            return;
                        }

                        container.removeViews(
                                3,
                                container.getChildCount() - 3
                        );

                        for (ApiModels.User user : response.body()) {
                            addUser(user);
                        }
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

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(12, 18, 12, 18);

        TextView info = new TextView(this);

        info.setText(
                "ID: " + user.id
                        + "\nЛогин: " + user.username
                        + "\nEmail: " + user.email
                        + "\nРоль: " + user.role
                        + "\nАктивен: " + user.enabled
        );

        info.setTextSize(16);

        Button editButton = new Button(this);
        editButton.setText("Изменить");

        editButton.setOnClickListener(v ->
                showEditDialog(user)
        );

        Button enabledButton = new Button(this);

        enabledButton.setText(
                user.enabled
                        ? "Отключить"
                        : "Включить"
        );

        enabledButton.setOnClickListener(v ->
                changeEnabled(user)
        );

        card.addView(info);
        card.addView(editButton);
        card.addView(enabledButton);

        container.addView(card);

        ViewDivider divider = new ViewDivider(this);
        container.addView(divider);
    }

    private void showCreateDialog() {

        LinearLayout form = createForm();

        EditText username = createInput("Логин");
        EditText email = createInput("Email");
        EditText password = createInput("Пароль");
        EditText role = createInput("ADMIN / MANAGER / TRAINER");

        form.addView(username);
        form.addView(email);
        form.addView(password);
        form.addView(role);

        role.setText("MANAGER");

        new AlertDialog.Builder(this)
                .setTitle("Создание пользователя")
                .setView(form)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Создать", (d, w) -> {

                    String login = username.getText().toString().trim();
                    String mail = email.getText().toString().trim();
                    String pass = password.getText().toString();
                    String userRole = role.getText()
                            .toString()
                            .trim()
                            .toUpperCase();

                    if (login.length() < 3
                            || pass.length() < 8
                            || !android.util.Patterns.EMAIL_ADDRESS
                                    .matcher(mail).matches()) {

                        showMessage("Проверьте введённые данные");
                        return;
                    }

                    if (!isValidRole(userRole)) {
                        showMessage("Недопустимая роль");
                        return;
                    }

                    ApiClient.getApi(getApplicationContext())
                            .createUser(
                                    new ApiModels.UserCreateRequest(
                                            login,
                                            mail,
                                            pass,
                                            userRole
                                    )
                            )
                            .enqueue(new Callback<ApiModels.User>() {

                                @Override
                                public void onResponse(
                                        Call<ApiModels.User> call,
                                        Response<ApiModels.User> response
                                ) {

                                    if (response.isSuccessful()) {
                                        showMessage("Пользователь создан");
                                        loadUsers();
                                    } else {
                                        showMessage("Ошибка создания пользователя");
                                    }
                                }

                                @Override
                                public void onFailure(
                                        Call<ApiModels.User> call,
                                        Throwable t
                                ) {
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
        EditText role = createInput("ADMIN / MANAGER / TRAINER");

        username.setText(user.username);
        email.setText(user.email);
        role.setText(user.role);

        form.addView(username);
        form.addView(email);
        form.addView(role);

        new AlertDialog.Builder(this)
                .setTitle("Редактирование пользователя")
                .setView(form)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", (d, w) -> {

                    String login = username.getText().toString().trim();
                    String mail = email.getText().toString().trim();
                    String userRole = role.getText()
                            .toString()
                            .trim()
                            .toUpperCase();

                    if (login.length() < 3
                            || !android.util.Patterns.EMAIL_ADDRESS
                                    .matcher(mail).matches()
                            || !isValidRole(userRole)) {

                        showMessage("Проверьте данные");
                        return;
                    }

                    ApiClient.getApi(getApplicationContext())
                            .updateUser(
                                    user.id,
                                    new ApiModels.UserUpdateRequest(
                                            login,
                                            mail,
                                            userRole
                                    )
                            )
                            .enqueue(new Callback<ApiModels.User>() {

                                @Override
                                public void onResponse(
                                        Call<ApiModels.User> call,
                                        Response<ApiModels.User> response
                                ) {

                                    if (response.isSuccessful()) {
                                        showMessage("Данные обновлены");
                                        loadUsers();
                                    } else {
                                        showMessage("Ошибка обновления");
                                    }
                                }

                                @Override
                                public void onFailure(
                                        Call<ApiModels.User> call,
                                        Throwable t
                                ) {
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
                        } else {
                            showMessage("Ошибка изменения статуса");
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.User> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка соединения");
                    }
                });
    }

    private LinearLayout createForm() {

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(15, 5, 15, 5);

        return form;
    }

    private EditText createInput(String hint) {

        EditText input = new EditText(this);
        input.setHint(hint);

        return input;
    }

    private boolean isValidRole(String role) {

        return "ADMIN".equals(role)
                || "MANAGER".equals(role)
                || "TRAINER".equals(role);
    }

    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}
