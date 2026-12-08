package ru.mirea.fitness.android.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;
import ru.mirea.fitness.android.ui.adapter.ClientAdapter;

public class ClientsActivity extends AppCompatActivity
        implements ClientAdapter.Listener {

    private ClientAdapter adapter;
    private EditText searchInput;
    private TextView pageInfo;
    private TextView selectionInfo;
    private Button archiveModeButton;
    private Button bulkButton;

    private boolean archivedMode = false;
    private byte[] pendingCsv;

    private ActivityResultLauncher<String[]> importLauncher;
    private ActivityResultLauncher<String> exportLauncher;

    private final List<ApiModels.Client> loadedClients = new ArrayList<>();

    private int loadGeneration = 0;
    private boolean loading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        registerFilePickers();
        createInterface();

        // Загрузка выполняется только в onResume().
        // Это предотвращает два конкурирующих запроса при открытии экрана.
    }

    private void registerFilePickers() {
        importLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                this::onCsvSelected
        );

        exportLauncher = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("text/csv"),
                this::onExportLocationSelected
        );
    }

    private void createInterface() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(ClientUi.BACKGROUND);
        scroll.setClipToPadding(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(
                ClientUi.dp(this, 18),
                ClientUi.dp(this, 18),
                ClientUi.dp(this, 18),
                ClientUi.dp(this, 24)
        );

        root.addView(ClientUi.heading(this, "Клиенты"));
        root.addView(ClientUi.text(
                this, "Управление клиентской базой", 13, ClientUi.MUTED
        ));
        ClientUi.space(root, this, 16);

        LinearLayout searchCard = ClientUi.card(this);
        searchInput = ClientUi.edit(this, "Имя, email или телефон");

        Button searchButton = ClientUi.button(
                this, "Найти клиента", ClientUi.PRIMARY
        );
        searchButton.setOnClickListener(v -> loadClients());

        searchCard.addView(searchInput);
        ClientUi.space(searchCard, this, 10);
        searchCard.addView(searchButton);
        ClientUi.addCard(root, searchCard, this);

        LinearLayout actions = ClientUi.card(this);

        Button addButton = ClientUi.button(
                this, "+ Добавить клиента", ClientUi.PRIMARY
        );
        addButton.setOnClickListener(v ->
                startActivity(new Intent(this, ClientFormActivity.class))
        );

        archiveModeButton = ClientUi.button(
                this, "Показать архив", ClientUi.SURFACE
        );
        archiveModeButton.setOnClickListener(v -> {
            archivedMode = !archivedMode;
            archiveModeButton.setText(
                    archivedMode ? "Показать активных" : "Показать архив"
            );
            bulkButton.setText(
                    archivedMode
                            ? "Восстановить выбранных"
                            : "Архивировать выбранных"
            );
            loadClients();
        });

        selectionInfo = ClientUi.text(
                this, "Выбрано: 0", 13, ClientUi.MUTED
        );

        bulkButton = ClientUi.button(
                this, "Архивировать выбранных", ClientUi.SURFACE
        );
        bulkButton.setOnClickListener(v -> bulkArchive());

        Button refreshButton = ClientUi.button(
                this, "Обновить список", ClientUi.SURFACE
        );
        refreshButton.setOnClickListener(v -> loadClients());

        actions.addView(addButton);
        ClientUi.space(actions, this, 8);
        actions.addView(archiveModeButton);
        ClientUi.space(actions, this, 12);
        actions.addView(selectionInfo);
        ClientUi.space(actions, this, 5);
        actions.addView(bulkButton);
        ClientUi.space(actions, this, 8);
        actions.addView(refreshButton);

        ClientUi.addCard(root, actions, this);

        LinearLayout fileActions = new LinearLayout(this);
        fileActions.setOrientation(LinearLayout.HORIZONTAL);

        Button importButton = ClientUi.button(
                this, "Импорт CSV", ClientUi.SURFACE
        );
        importButton.setOnClickListener(v ->
                importLauncher.launch(new String[]{"text/*", "text/csv"})
        );

        Button exportButton = ClientUi.button(
                this, "Экспорт CSV", ClientUi.SURFACE
        );
        exportButton.setOnClickListener(v -> exportCsv());

        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
        );
        half.setMargins(0, 0, ClientUi.dp(this, 5), 0);
        fileActions.addView(importButton, half);

        LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
        );
        second.setMargins(ClientUi.dp(this, 5), 0, 0, 0);
        fileActions.addView(exportButton, second);

        root.addView(fileActions);
        ClientUi.space(root, this, 18);

        root.addView(ClientUi.heading(this, "Активные клиенты"));
        pageInfo = ClientUi.text(
                this, "Загрузка...", 12, ClientUi.MUTED
        );
        root.addView(pageInfo);
        ClientUi.space(root, this, 10);

        // RecyclerView измеряется по полной высоте содержимого.
        // Внешний ScrollView прокручивает всю страницу вместе с карточками.
        RecyclerView recyclerView = new RecyclerView(this) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int expandedHeightSpec = MeasureSpec.makeMeasureSpec(
                        Integer.MAX_VALUE >> 2,
                        MeasureSpec.AT_MOST
                );
                super.onMeasure(widthMeasureSpec, expandedHeightSpec);
            }
        };

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        recyclerView.setHasFixedSize(false);

        adapter = new ClientAdapter(this);
        recyclerView.setAdapter(adapter);

        root.addView(
                recyclerView,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );

        scroll.addView(
                root,
                new ScrollView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );

        setContentView(scroll);
    }

    private void loadClients() {
        final int generation = ++loadGeneration;

        loading = true;
        pageInfo.setText("Загрузка клиентов...");
        loadedClients.clear();
        adapter.setClients(new ArrayList<>());

        if (archivedMode) {
            ApiClient.getApi(getApplicationContext())
                    .getArchivedClients()
                    .enqueue(new Callback<List<ApiModels.Client>>() {
                        @Override
                        public void onResponse(
                                Call<List<ApiModels.Client>> call,
                                Response<List<ApiModels.Client>> response
                        ) {
                            if (generation != loadGeneration) return;

                            loading = false;

                            if (!response.isSuccessful() || response.body() == null) {
                                pageInfo.setText("Не удалось загрузить архив");
                                return;
                            }

                            loadedClients.addAll(response.body());
                            adapter.setClients(loadedClients);
                            pageInfo.setText(
                                    "В архиве: " + loadedClients.size()
                            );
                        }

                        @Override
                        public void onFailure(
                                Call<List<ApiModels.Client>> call,
                                Throwable t
                        ) {
                            if (generation != loadGeneration) return;

                            loading = false;
                            pageInfo.setText("Ошибка соединения");
                        }
                    });
            return;
        }

        loadClientPage(0, generation);
    }

    private void loadClientPage(int page, int generation) {
        Map<String, String> params = new HashMap<>();

        String search = searchInput.getText().toString().trim();
        if (!search.isEmpty()) {
            params.put("search", search);
        }

        params.put("page", String.valueOf(page));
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
                        if (generation != loadGeneration) return;

                        if (!response.isSuccessful() || response.body() == null) {
                            loading = false;
                            pageInfo.setText("Ошибка загрузки клиентов");
                            return;
                        }

                        ApiModels.Page<ApiModels.Client> result = response.body();

                        if (result.content != null) {
                            loadedClients.addAll(result.content);
                        }

                        if (!result.last) {
                            loadClientPage(page + 1, generation);
                        } else {
                            loading = false;
                            adapter.setClients(new ArrayList<>(loadedClients));
                            pageInfo.setText(
                                    "Всего клиентов: " + result.totalElements
                                            + " · Показано: " + loadedClients.size()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.Page<ApiModels.Client>> call,
                            Throwable t
                    ) {
                        if (generation != loadGeneration) return;

                        loading = false;
                        pageInfo.setText("Сервер недоступен");
                    }
                });
    }

    @Override
    public void onClientClick(ApiModels.Client client) {
        Intent intent = new Intent(this, ClientDetailActivity.class);
        intent.putExtra("client_id", client.id);
        startActivity(intent);
    }

    @Override
    public void onSelectionChanged(int count) {
        selectionInfo.setText("Выбрано: " + count);
    }

    private void bulkArchive() {
        List<Long> ids = adapter.getSelectedIds();

        if (ids.isEmpty()) {
            showMessage("Сначала выберите клиентов");
            return;
        }

        ApiModels.BulkClientRequest request =
                new ApiModels.BulkClientRequest(ids);

        Call<ApiModels.BulkClientResponse> call =
                archivedMode
                        ? ApiClient.getApi(getApplicationContext()).bulkRestore(request)
                        : ApiClient.getApi(getApplicationContext()).bulkArchive(request);

        call.enqueue(new Callback<ApiModels.BulkClientResponse>() {
            @Override
            public void onResponse(
                    Call<ApiModels.BulkClientResponse> call,
                    Response<ApiModels.BulkClientResponse> response
            ) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiModels.BulkClientResponse result = response.body();
                    showMessage(
                            "Запрошено: " + result.requested
                                    + ", обработано: " + result.processed
                    );
                    loadClients();
                } else {
                    showMessage("Массовая операция не выполнена");
                }
            }

            @Override
            public void onFailure(
                    Call<ApiModels.BulkClientResponse> call,
                    Throwable t
            ) {
                showMessage("Ошибка соединения");
            }
        });
    }

    private void exportCsv() {
        ApiClient.getApi(getApplicationContext())
                .exportClients()
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(
                            Call<ResponseBody> call,
                            Response<ResponseBody> response
                    ) {
                        if (!response.isSuccessful() || response.body() == null) {
                            showMessage("Ошибка экспорта");
                            return;
                        }

                        try {
                            pendingCsv = response.body().bytes();
                            exportLauncher.launch("clients.csv");
                        } catch (Exception e) {
                            showMessage("Не удалось получить CSV");
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        showMessage("Ошибка экспорта CSV");
                    }
                });
    }

    private void onExportLocationSelected(Uri uri) {
        if (uri == null || pendingCsv == null) return;

        try (OutputStream output = getContentResolver().openOutputStream(uri)) {
            if (output == null) {
                showMessage("Не удалось открыть файл");
                return;
            }

            output.write(pendingCsv);
            pendingCsv = null;
            showMessage("CSV успешно сохранён");
        } catch (Exception e) {
            showMessage("Ошибка сохранения CSV");
        }
    }

    private void onCsvSelected(Uri uri) {
        if (uri == null) return;

        try (InputStream input = getContentResolver().openInputStream(uri)) {
            if (input == null) {
                showMessage("Не удалось прочитать файл");
                return;
            }

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;

            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }

            String filename = "clients.csv";

            try (android.database.Cursor cursor =
                         getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index >= 0) filename = cursor.getString(index);
                }
            }

            RequestBody body = RequestBody.create(
                    MediaType.parse("text/csv"), output.toByteArray()
            );

            MultipartBody.Part part = MultipartBody.Part.createFormData(
                    "file", filename, body
            );

            ApiClient.getApi(getApplicationContext())
                    .importClients(part)
                    .enqueue(new Callback<ApiModels.CsvImportResponse>() {
                        @Override
                        public void onResponse(
                                Call<ApiModels.CsvImportResponse> call,
                                Response<ApiModels.CsvImportResponse> response
                        ) {
                            if (!response.isSuccessful() || response.body() == null) {
                                showMessage("Ошибка импорта");
                                return;
                            }

                            ApiModels.CsvImportResponse result = response.body();

                            new androidx.appcompat.app.AlertDialog.Builder(
                                    ClientsActivity.this
                            )
                                    .setTitle("Результат импорта")
                                    .setMessage(
                                            "Строк: " + result.totalRows
                                                    + "\nИмпортировано: " + result.importedRows
                                                    + "\nПропущено: " + result.skippedRows
                                                    + (result.errors == null ? "" :
                                                    "\n" + android.text.TextUtils.join(
                                                            "\n", result.errors
                                                    ))
                                    )
                                    .setPositiveButton("OK", (d, w) -> loadClients())
                                    .show();
                        }

                        @Override
                        public void onFailure(
                                Call<ApiModels.CsvImportResponse> call,
                                Throwable t
                        ) {
                            showMessage("Не удалось выполнить импорт");
                        }
                    });

        } catch (Exception e) {
            showMessage("Ошибка чтения CSV");
        }
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            loadClients();
        }
    }
}
