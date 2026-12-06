package ru.mirea.fitness.android.ui;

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

    private LinearLayout root;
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

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(25, 25, 25, 25);

        TextView title = new TextView(this);
        title.setText("Карточка клиента");
        title.setTextSize(25);

        clientInfo = new TextView(this);
        clientInfo.setTextSize(16);
        clientInfo.setPadding(0, 20, 0, 20);

        Button editButton = new Button(this);
        editButton.setText("Редактировать");

        editButton.setOnClickListener(v -> {

            android.content.Intent intent =
                    new android.content.Intent(
                            this,
                            ClientFormActivity.class
                    );

            intent.putExtra("client_id", clientId);

            startActivity(intent);
        });

        Button archiveButton = new Button(this);
        archiveButton.setText("Архивировать");

        archiveButton.setOnClickListener(v ->
                archiveClient()
        );

        Button restoreButton = new Button(this);
        restoreButton.setText("Восстановить");

        restoreButton.setOnClickListener(v ->
                restoreClient()
        );

        Button deleteButton = new Button(this);
        deleteButton.setText("Окончательно удалить");

        deleteButton.setOnClickListener(v ->
                confirmPermanentDelete()
        );

        TextView notesTitle = new TextView(this);
        notesTitle.setText("Заметки");
        notesTitle.setTextSize(20);

        Button addNoteButton = new Button(this);
        addNoteButton.setText("Добавить заметку");
        addNoteButton.setOnClickListener(v -> showNoteDialog());

        notesContainer = new LinearLayout(this);
        notesContainer.setOrientation(LinearLayout.VERTICAL);

        TextView tagsTitle = new TextView(this);
        tagsTitle.setText("Теги");
        tagsTitle.setTextSize(20);

        Button addTagButton = new Button(this);
        addTagButton.setText("Добавить тег");
        addTagButton.setOnClickListener(v -> showTagDialog());

        tagsContainer = new LinearLayout(this);
        tagsContainer.setOrientation(LinearLayout.VERTICAL);

        root.addView(title);
        root.addView(clientInfo);
        root.addView(editButton);
        root.addView(archiveButton);
        root.addView(restoreButton);
        root.addView(deleteButton);
        root.addView(notesTitle);
        root.addView(addNoteButton);
        root.addView(notesContainer);
        root.addView(tagsTitle);
        root.addView(addTagButton);
        root.addView(tagsContainer);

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

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            showMessage("Клиент не найден");
                            return;
                        }

                        client = response.body();

                        clientInfo.setText(
                                "ID: " + client.id
                                        + "\nКод: " + client.clientCode
                                        + "\nФИО: " + client.fullName
                                        + "\nEmail: " + client.email
                                        + "\nТелефон: " + client.phone
                                        + "\nДата рождения: " + client.birthDate
                                        + "\nСтатус: " + client.clientStatus
                                        + "\nПосещения: " + client.totalVisits
                                        + "\nСогласие на маркетинг: "
                                        + client.marketingConsent
                                        + "\nУровень вовлечённости: "
                                        + client.engagementLevel
                                        + "\nАрхив: " + client.archived
                        );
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

    private void loadNotes() {

        ApiClient.getApi(getApplicationContext())
                .getNotes(clientId)
                .enqueue(new Callback<List<ApiModels.ClientNote>>() {

                    @Override
                    public void onResponse(
                            Call<List<ApiModels.ClientNote>> call,
                            Response<List<ApiModels.ClientNote>> response
                    ) {

                        if (!response.isSuccessful()
                                || response.body() == null) {
                            return;
                        }

                        notesContainer.removeAllViews();

                        for (ApiModels.ClientNote note : response.body()) {

                            TextView item = new TextView(
                                    ClientDetailActivity.this
                            );

                            item.setText(
                                    note.content
                                            + "\nСоздано: " + note.createdAt
                            );

                            item.setTextSize(15);
                            item.setPadding(10, 15, 10, 15);

                            item.setOnClickListener(v -> showEditNoteDialog(note));

                            item.setOnLongClickListener(v -> {
                                confirmDeleteNote(note.id);
                                return true;
                            });

                            notesContainer.addView(item);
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

                        if (!response.isSuccessful()
                                || response.body() == null) {
                            return;
                        }

                        tagsContainer.removeAllViews();

                        for (ApiModels.ClientTag tag : response.body()) {

                            TextView item = new TextView(
                                    ClientDetailActivity.this
                            );

                            item.setText("• " + tag.name);
                            item.setTextSize(16);
                            item.setPadding(10, 12, 10, 12);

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

    private void showNoteDialog() {

        EditText input = new EditText(this);
        input.setHint("Текст заметки");
        input.setMinLines(3);

        new AlertDialog.Builder(this)
                .setTitle("Новая заметка")
                .setView(input)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", (dialog, which) -> {

                    String content = input.getText()
                            .toString()
                            .trim();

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

    private void showTagDialog() {

        EditText input = new EditText(this);
        input.setHint("Название тега");

        new AlertDialog.Builder(this)
                .setTitle("Новый тег")
                .setView(input)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Добавить", (dialog, which) -> {

                    String name = input.getText()
                            .toString()
                            .trim();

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

        if (client != null
                && Boolean.TRUE.equals(client.archived)) {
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

                            showMessage("Только администратор может удалить клиента");
                            return;
                        }

                        if (client == null
                                || !Boolean.TRUE.equals(client.archived)) {

                            showMessage("Сначала архивируйте клиента");
                            return;
                        }

                        new AlertDialog.Builder(
                                ClientDetailActivity.this
                        )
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

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (clientInfo != null) {
            loadClient();
        }
    }

    private void showEditNoteDialog(ApiModels.ClientNote note) {

        EditText input = new EditText(this);

        input.setText(note.content);
        input.setMinLines(3);

        new AlertDialog.Builder(this)
                .setTitle("Редактирование заметки")
                .setView(input)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", (dialog, which) -> {

                    String content = input.getText()
                            .toString()
                            .trim();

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
}
