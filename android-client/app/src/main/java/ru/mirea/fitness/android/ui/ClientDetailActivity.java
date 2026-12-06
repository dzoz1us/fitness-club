package ru.mirea.fitness.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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

public class ClientDetailActivity extends AppCompatActivity {

    private long clientId;

    private LinearLayout notesContainer;
    private LinearLayout tagsContainer;

    private TextView clientInfo;
    private ApiModels.Client client;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        clientId = getIntent().getLongExtra("client_id", -1);

        if (clientId <= 0) {
            finish();
            return;
        }

        createInterface();
        loadClient();
        loadNotes();
        loadTags();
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

        root.addView(ClientUi.heading(this, "Карточка клиента"));

        TextView subtitle = ClientUi.text(
                this,
                "Информация и история взаимодействия",
                13,
                ClientUi.MUTED
        );
        root.addView(subtitle);
        ClientUi.space(root, this, 16);

        LinearLayout infoCard = ClientUi.card(this);

        TextView infoTitle = ClientUi.text(
                this,
                "Основная информация",
                17,
                ClientUi.TEXT
        );
        infoTitle.setTypeface(null, android.graphics.Typeface.BOLD);

        clientInfo = ClientUi.text(
                this,
                "Загрузка данных...",
                14,
                ClientUi.MUTED
        );
        clientInfo.setLineSpacing(
                ClientUi.dp(this, 4),
                1.0f
        );

        infoCard.addView(infoTitle);
        ClientUi.space(infoCard, this, 12);
        infoCard.addView(clientInfo);

        ClientUi.addCard(root, infoCard, this);

        LinearLayout actionsCard = ClientUi.card(this);

        TextView actionsTitle = ClientUi.text(
                this,
                "Действия",
                17,
                ClientUi.TEXT
        );
        actionsTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        actionsCard.addView(actionsTitle);
        ClientUi.space(actionsCard, this, 10);

        Button editButton = ClientUi.button(
                this,
                "Редактировать клиента",
                ClientUi.PRIMARY
        );

        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, ClientFormActivity.class);
            intent.putExtra("client_id", clientId);
            startActivity(intent);
        });

        Button archiveButton = ClientUi.button(
                this,
                "Архивировать",
                ClientUi.SURFACE
        );
        archiveButton.setOnClickListener(v -> archiveClient());

        Button restoreButton = ClientUi.button(
                this,
                "Восстановить из архива",
                ClientUi.SURFACE
        );
        restoreButton.setOnClickListener(v -> restoreClient());

        Button deleteButton = ClientUi.button(
                this,
                "Окончательно удалить",
                ClientUi.DANGER
        );
        deleteButton.setOnClickListener(v -> confirmPermanentDelete());

        ClientUi.addButton(actionsCard, editButton, this);
        ClientUi.addButton(actionsCard, archiveButton, this);
        ClientUi.addButton(actionsCard, restoreButton, this);
        ClientUi.addButton(actionsCard, deleteButton, this);

        ClientUi.addCard(root, actionsCard, this);

        LinearLayout notesCard = ClientUi.card(this);

        TextView notesTitle = ClientUi.text(
                this,
                "Заметки",
                17,
                ClientUi.TEXT
        );
        notesTitle.setTypeface(null, android.graphics.Typeface.BOLD);

        Button addNoteButton = ClientUi.button(
                this,
                "+ Добавить заметку",
                ClientUi.PRIMARY
        );
        addNoteButton.setOnClickListener(v -> showNoteDialog());

        notesContainer = new LinearLayout(this);
        notesContainer.setOrientation(LinearLayout.VERTICAL);

        notesCard.addView(notesTitle);
        ClientUi.space(notesCard, this, 10);
        notesCard.addView(addNoteButton);
        ClientUi.space(notesCard, this, 8);
        notesCard.addView(notesContainer);

        ClientUi.addCard(root, notesCard, this);

        LinearLayout tagsCard = ClientUi.card(this);

        TextView tagsTitle = ClientUi.text(
                this,
                "Теги",
                17,
                ClientUi.TEXT
        );
        tagsTitle.setTypeface(null, android.graphics.Typeface.BOLD);

        Button addTagButton = ClientUi.button(
                this,
                "+ Добавить тег",
                ClientUi.PRIMARY
        );
        addTagButton.setOnClickListener(v -> showTagDialog());

        tagsContainer = new LinearLayout(this);
        tagsContainer.setOrientation(LinearLayout.VERTICAL);

        tagsCard.addView(tagsTitle);
        ClientUi.space(tagsCard, this, 10);
        tagsCard.addView(addTagButton);
        ClientUi.space(tagsCard, this, 8);
        tagsCard.addView(tagsContainer);

        ClientUi.addCard(root, tagsCard, this);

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
                            return;
                        }

                        client = response.body();

                        String info =
                                "ID: " + value(client.id)
                                        + "\nКод клиента: " + value(client.clientCode)
                                        + "\n\nФИО: " + value(client.fullName)
                                        + "\nEmail: " + value(client.email)
                                        + "\nТелефон: " + value(client.phone)
                                        + "\nДата рождения: " + value(client.birthDate)
                                        + "\n\nСтатус: " + value(client.clientStatus)
                                        + "\nПосещения: " + value(client.totalVisits)
                                        + "\nСоздан: " + value(client.createdAt)
                                        + "\nВ архиве: "
                                        + Boolean.TRUE.equals(client.archived);

                        clientInfo.setText(info);
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.Client> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка получения клиента");
                    }
                });
    }

    private String value(Object value) {
        return value == null ? "—" : String.valueOf(value);
    }

    private void loadNotes() {
        ApiClient.getApi(getApplicationContext())
                .getNotes(clientId)
                .enqueue(new Callback<List<ApiModels.ClientNote>>() {

                    @Override
                    public void onResponse(
                            Call<List<ApiModels.ClientNote>> call,
                            Response<List<ApiModels.ClientNote>> response
                    ) {
                        if (!response.isSuccessful() || response.body() == null) {
                            return;
                        }

                        notesContainer.removeAllViews();

                        if (response.body().isEmpty()) {
                            notesContainer.addView(
                                    ClientUi.text(
                                            ClientDetailActivity.this,
                                            "Заметок пока нет",
                                            13,
                                            ClientUi.MUTED
                                    )
                            );
                            return;
                        }

                        for (ApiModels.ClientNote note : response.body()) {
                            LinearLayout item = ClientUi.card(
                                    ClientDetailActivity.this
                            );

                            TextView content = ClientUi.text(
                                    ClientDetailActivity.this,
                                    note.content,
                                    14,
                                    ClientUi.TEXT
                            );

                            TextView date = ClientUi.text(
                                    ClientDetailActivity.this,
                                    "Создано: " + value(note.createdAt),
                                    12,
                                    ClientUi.MUTED
                            );

                            TextView hint = ClientUi.text(
                                    ClientDetailActivity.this,
                                    "Нажмите для редактирования · Удерживайте для удаления",
                                    11,
                                    ClientUi.ACCENT
                            );

                            item.addView(content);
                            ClientUi.space(item, ClientDetailActivity.this, 7);
                            item.addView(date);
                            ClientUi.space(item, ClientDetailActivity.this, 5);
                            item.addView(hint);

                            item.setOnClickListener(v -> showEditNoteDialog(note));

                            item.setOnLongClickListener(v -> {
                                confirmDeleteNote(note.id);
                                return true;
                            });

                            ClientUi.addCard(
                                    notesContainer,
                                    item,
                                    ClientDetailActivity.this
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<ApiModels.ClientNote>> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка загрузки заметок");
                    }
                });
    }

    private void loadTags() {
        ApiClient.getApi(getApplicationContext())
                .getTags(clientId)
                .enqueue(new Callback<List<ApiModels.ClientTag>>() {

                    @Override
                    public void onResponse(
                            Call<List<ApiModels.ClientTag>> call,
                            Response<List<ApiModels.ClientTag>> response
                    ) {
                        if (!response.isSuccessful() || response.body() == null) {
                            return;
                        }

                        tagsContainer.removeAllViews();

                        if (response.body().isEmpty()) {
                            tagsContainer.addView(
                                    ClientUi.text(
                                            ClientDetailActivity.this,
                                            "Тегов пока нет",
                                            13,
                                            ClientUi.MUTED
                                    )
                            );
                            return;
                        }

                        for (ApiModels.ClientTag tag : response.body()) {
                            TextView item = ClientUi.text(
                                    ClientDetailActivity.this,
                                    "●  " + tag.name
                                            + "     (удерживайте для удаления)",
                                    14,
                                    ClientUi.ACCENT
                            );

                            item.setPadding(
                                    ClientUi.dp(ClientDetailActivity.this, 8),
                                    ClientUi.dp(ClientDetailActivity.this, 12),
                                    ClientUi.dp(ClientDetailActivity.this, 8),
                                    ClientUi.dp(ClientDetailActivity.this, 12)
                            );

                            item.setOnLongClickListener(v -> {
                                confirmDeleteTag(tag.id);
                                return true;
                            });

                            tagsContainer.addView(item);
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<ApiModels.ClientTag>> call,
                            Throwable t
                    ) {
                        showMessage("Ошибка загрузки тегов");
                    }
                });
    }

    private EditText createDialogInput(String hint, String initialValue) {
        EditText input = ClientUi.edit(this, hint);

        if (initialValue != null) {
            input.setText(initialValue);
        }

        return input;
    }

    private void showNoteDialog() {
        EditText input = createDialogInput("Текст заметки", null);
        input.setSingleLine(false);
        input.setMinLines(3);

        new AlertDialog.Builder(this)
                .setTitle("Новая заметка")
                .setView(input)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String content = input.getText().toString().trim();

                    if (content.isEmpty()) {
                        showMessage("Введите текст заметки");
                        return;
                    }

                    ApiClient.getApi(getApplicationContext())
                            .createNote(
                                    clientId,
                                    new ApiModels.ClientNoteRequest(content)
                            )
                            .enqueue(new Callback<ApiModels.ClientNote>() {

                                @Override
                                public void onResponse(
                                        Call<ApiModels.ClientNote> call,
                                        Response<ApiModels.ClientNote> response
                                ) {
                                    if (response.isSuccessful()) {
                                        loadNotes();
                                    } else {
                                        showMessage("Не удалось создать заметку");
                                    }
                                }

                                @Override
                                public void onFailure(
                                        Call<ApiModels.ClientNote> call,
                                        Throwable t
                                ) {
                                    showMessage("Ошибка соединения");
                                }
                            });
                })
                .show();
    }

    private void showEditNoteDialog(ApiModels.ClientNote note) {
        EditText input = createDialogInput("Текст заметки", note.content);
        input.setSingleLine(false);
        input.setMinLines(3);

        new AlertDialog.Builder(this)
                .setTitle("Редактирование заметки")
                .setView(input)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String content = input.getText().toString().trim();

                    if (content.isEmpty()) {
                        showMessage("Заметка не может быть пустой");
                        return;
                    }

                    ApiClient.getApi(getApplicationContext())
                            .updateNote(
                                    clientId,
                                    note.id,
                                    new ApiModels.ClientNoteRequest(content)
                            )
                            .enqueue(new Callback<ApiModels.ClientNote>() {

                                @Override
                                public void onResponse(
                                        Call<ApiModels.ClientNote> call,
                                        Response<ApiModels.ClientNote> response
                                ) {
                                    if (response.isSuccessful()) {
                                        loadNotes();
                                        showMessage("Заметка обновлена");
                                    } else {
                                        showMessage("Ошибка изменения заметки");
                                    }
                                }

                                @Override
                                public void onFailure(
                                        Call<ApiModels.ClientNote> call,
                                        Throwable t
                                ) {
                                    showMessage("Ошибка соединения");
                                }
                            });
                })
                .show();
    }

    private void showTagDialog() {
        EditText input = createDialogInput("Название тега", null);

        new AlertDialog.Builder(this)
                .setTitle("Новый тег")
                .setView(input)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Добавить", (dialog, which) -> {
                    String name = input.getText().toString().trim();

                    if (name.isEmpty()) {
                        showMessage("Введите название тега");
                        return;
                    }

                    ApiClient.getApi(getApplicationContext())
                            .addTag(
                                    clientId,
                                    new ApiModels.ClientTagRequest(name)
                            )
                            .enqueue(new Callback<ApiModels.ClientTag>() {

                                @Override
                                public void onResponse(
                                        Call<ApiModels.ClientTag> call,
                                        Response<ApiModels.ClientTag> response
                                ) {
                                    if (response.isSuccessful()) {
                                        loadTags();
                                    } else {
                                        showMessage("Не удалось добавить тег");
                                    }
                                }

                                @Override
                                public void onFailure(
                                        Call<ApiModels.ClientTag> call,
                                        Throwable t
                                ) {
                                    showMessage("Ошибка соединения");
                                }
                            });
                })
                .show();
    }

    private void confirmDeleteNote(long noteId) {
        new AlertDialog.Builder(this)
                .setTitle("Удаление заметки")
                .setMessage("Удалить выбранную заметку?")
                .setNegativeButton("Нет", null)
                .setPositiveButton("Удалить", (d, w) -> {
                    ApiClient.getApi(getApplicationContext())
                            .deleteNote(clientId, noteId)
                            .enqueue(new Callback<Void>() {

                                @Override
                                public void onResponse(
                                        Call<Void> call,
                                        Response<Void> response
                                ) {
                                    if (response.isSuccessful()) {
                                        loadNotes();
                                    } else {
                                        showMessage("Ошибка удаления");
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
                })
                .show();
    }

    private void confirmDeleteTag(long tagId) {
        new AlertDialog.Builder(this)
                .setTitle("Удаление тега")
                .setMessage("Удалить выбранный тег?")
                .setNegativeButton("Нет", null)
                .setPositiveButton("Удалить", (d, w) -> {
                    ApiClient.getApi(getApplicationContext())
                            .deleteTag(clientId, tagId)
                            .enqueue(new Callback<Void>() {

                                @Override
                                public void onResponse(
                                        Call<Void> call,
                                        Response<Void> response
                                ) {
                                    if (response.isSuccessful()) {
                                        loadTags();
                                    } else {
                                        showMessage("Ошибка удаления");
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
                })
                .show();
    }

    private void archiveClient() {
        if (client != null && Boolean.TRUE.equals(client.archived)) {
            showMessage("Клиент уже архивирован");
            return;
        }

        ApiClient.getApi(getApplicationContext())
                .archiveClient(clientId)
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(
                            Call<Void> call,
                            Response<Void> response
                    ) {
                        if (response.isSuccessful()) {
                            showMessage("Клиент архивирован");
                            loadClient();
                        } else {
                            showMessage("Не удалось архивировать");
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

    private void restoreClient() {
        ApiClient.getApi(getApplicationContext())
                .restoreClient(clientId)
                .enqueue(new Callback<ApiModels.Client>() {

                    @Override
                    public void onResponse(
                            Call<ApiModels.Client> call,
                            Response<ApiModels.Client> response
                    ) {
                        if (response.isSuccessful()) {
                            showMessage("Клиент восстановлен");
                            loadClient();
                        } else {
                            showMessage("Не удалось восстановить клиента");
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

    private void confirmPermanentDelete() {
        ApiClient.getApi(getApplicationContext())
                .getCurrentUser()
                .enqueue(new Callback<ApiModels.User>() {

                    @Override
                    public void onResponse(
                            Call<ApiModels.User> call,
                            Response<ApiModels.User> response
                    ) {
                        if (!response.isSuccessful()
                                || response.body() == null
                                || !"ADMIN".equals(response.body().role)) {
                            showMessage(
                                    "Только администратор может удалить клиента"
                            );
                            return;
                        }

                        if (client == null
                                || !Boolean.TRUE.equals(client.archived)) {
                            showMessage("Сначала архивируйте клиента");
                            return;
                        }

                        new AlertDialog.Builder(ClientDetailActivity.this)
                                .setTitle("Окончательное удаление")
                                .setMessage(
                                        "Это действие необратимо. Удалить клиента?"
                                )
                                .setNegativeButton("Отмена", null)
                                .setPositiveButton("Удалить", (d, w) -> {
                                    ApiClient.getApi(getApplicationContext())
                                            .permanentlyDeleteClient(clientId)
                                            .enqueue(new Callback<Void>() {

                                                @Override
                                                public void onResponse(
                                                        Call<Void> call,
                                                        Response<Void> response
                                                ) {
                                                    if (response.isSuccessful()) {
                                                        showMessage("Клиент удалён");
                                                        finish();
                                                    } else {
                                                        showMessage(
                                                                "Удаление запрещено или невозможно"
                                                        );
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
                                })
                                .show();
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.User> call,
                            Throwable t
                    ) {
                        showMessage("Не удалось проверить права");
                    }
                });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (clientInfo != null) {
            loadClient();
        }
    }
}