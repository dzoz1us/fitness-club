package ru.mirea.fitness.android.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;
import ru.mirea.fitness.android.ui.adapter.ClientAdapter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClientsActivity extends AppCompatActivity
        implements ClientAdapter.Listener {

    private ClientAdapter adapter;

    private SwipeRefreshLayout swipeRefresh;

    private EditText searchInput;
    private TextView pageInfo;
    private TextView selectionInfo;

    private Button previousButton;
    private Button nextButton;

    private int page = 0;
    private final int pageSize = 15;

    private boolean archivedMode = false;

    private byte[] pendingCsv;

    private ActivityResultLauncher<String[]> importLauncher;
    private ActivityResultLauncher<String> exportLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        registerFilePickers();

        createInterface();

        loadClients();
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

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 8);

        TextView title = new TextView(this);
        title.setText("Клиенты");
        title.setTextSize(25);

        searchInput = new EditText(this);
        searchInput.setHint("Имя, email или телефон");

        Button searchButton = new Button(this);
        searchButton.setText("Найти");
        searchButton.setOnClickListener(v -> {
            page = 0;
            loadClients();
        });

        Button addButton = new Button(this);
        addButton.setText("Добавить клиента");
        addButton.setOnClickListener(v -> {
            startActivity(
                    new Intent(this, ClientFormActivity.class)
            );
        });

        Button archiveModeButton = new Button(this);
        archiveModeButton.setText("Архив / Активные");
        archiveModeButton.setOnClickListener(v -> {
            archivedMode = !archivedMode;
            page = 0;
            loadClients();
        });

        selectionInfo = new TextView(this);
        selectionInfo.setText("Выбрано: 0");

        Button bulkButton = new Button(this);
        bulkButton.setText("Массовое архивирование");
        bulkButton.setOnClickListener(v -> bulkArchive());

        Button importButton = new Button(this);
        importButton.setText("Импорт CSV");
        importButton.setOnClickListener(v ->
                importLauncher.launch(new String[]{"text/*", "text/csv"})
        );

        Button exportButton = new Button(this);
        exportButton.setText("Экспорт CSV");
        exportButton.setOnClickListener(v -> exportCsv());

        pageInfo = new TextView(this);
        pageInfo.setTextSize(14);

        LinearLayout pagination = new LinearLayout(this);

        previousButton = new Button(this);
        previousButton.setText("Назад");
        previousButton.setOnClickListener(v -> {
            if (page > 0) {
                page--;
                loadClients();
            }
        });

        nextButton = new Button(this);
        nextButton.setText("Далее");
        nextButton.setOnClickListener(v -> {
            page++;
            loadClients();
        });

        pagination.addView(previousButton);
        pagination.addView(nextButton);

        RecyclerView recyclerView = new RecyclerView(this);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new ClientAdapter(this);
        recyclerView.setAdapter(adapter);

        swipeRefresh = new SwipeRefreshLayout(this);
        swipeRefresh.addView(recyclerView);

        swipeRefresh.setOnRefreshListener(() -> {
            page = 0;
            loadClients();
        });

        root.addView(title);
        root.addView(searchInput);
        root.addView(searchButton);
        root.addView(addButton);
        root.addView(archiveModeButton);
        root.addView(selectionInfo);
        root.addView(bulkButton);
        root.addView(importButton);
        root.addView(exportButton);
        root.addView(pageInfo);
        root.addView(pagination);

        root.addView(
                swipeRefresh,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        setContentView(root);
    }

    private void loadClients() {

        swipeRefresh.setRefreshing(true);

        if (archivedMode) {

            ApiClient.getApi(getApplicationContext())
                    .getArchivedClients()
                    .enqueue(new Callback<List<ApiModels.Client>>() {

                        @Override
                        public void onResponse(
                                Call<List<ApiModels.Client>> call,
                                Response<List<ApiModels.Client>> response
                        ) {

                            swipeRefresh.setRefreshing(false);

                            if (response.isSuccessful()
                                    && response.body() != null) {

                                adapter.setClients(response.body());

                                pageInfo.setText(
                                        "Архивных клиентов: "
                                                + response.body().size()
                                );

                                previousButton.setEnabled(false);
                                nextButton.setEnabled(false);

                            } else {
                                showError("Не удалось получить архив");
                            }
                        }

                        @Override
                        public void onFailure(
                                Call<List<ApiModels.Client>> call,
                                Throwable t
                        ) {

                            swipeRefresh.setRefreshing(false);
                            showError("Ошибка подключения");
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
        params.put("sortBy", "id");
        params.put("sortDirection", "desc");

        ApiClient.getApi(getApplicationContext())
                .getClients(params)
                .enqueue(new Callback<ApiModels.Page<ApiModels.Client>>() {

                    @Override
                    public void onResponse(
                            Call<ApiModels.Page<ApiModels.Client>> call,
                            Response<ApiModels.Page<ApiModels.Client>> response
                    ) {

                        swipeRefresh.setRefreshing(false);

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            showError("Ошибка получения клиентов");
                            return;
                        }

                        ApiModels.Page<ApiModels.Client> result =
                                response.body();

                        adapter.setClients(result.content);

                        pageInfo.setText(
                                "Страница: " + (result.number + 1)
                                        + " из " + result.totalPages
                                        + "\nВсего клиентов: "
                                        + result.totalElements
                        );

                        previousButton.setEnabled(!result.first);
                        nextButton.setEnabled(!result.last);
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.Page<ApiModels.Client>> call,
                            Throwable t
                    ) {

                        swipeRefresh.setRefreshing(false);
                        showError("Сервер недоступен");
                    }
                });
    }

    @Override
    public void onClientClick(ApiModels.Client client) {

        Intent intent = new Intent(
                this,
                ClientDetailActivity.class
        );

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
            showError("Выберите клиентов");
            return;
        }

        Call<ApiModels.BulkClientResponse> call;

        ApiModels.BulkClientRequest request =
                new ApiModels.BulkClientRequest(ids);

        if (archivedMode) {
            call = ApiClient.getApi(getApplicationContext()).bulkRestore(request);
        } else {
            call = ApiClient.getApi(getApplicationContext()).bulkArchive(request);
        }

        call.enqueue(new Callback<ApiModels.BulkClientResponse>() {

            @Override
            public void onResponse(
                    Call<ApiModels.BulkClientResponse> call,
                    Response<ApiModels.BulkClientResponse> response
            ) {

                if (response.isSuccessful()
                        && response.body() != null) {

                    ApiModels.BulkClientResponse result =
                            response.body();

                    Toast.makeText(
                            ClientsActivity.this,
                            "Запрошено: " + result.requested
                                    + "\nОбработано: " + result.processed
                                    + "\n" + result.message,
                            Toast.LENGTH_LONG
                    ).show();

                    loadClients();

                } else {
                    showError("Массовая операция не выполнена");
                }
            }

            @Override
            public void onFailure(
                    Call<ApiModels.BulkClientResponse> call,
                    Throwable t
            ) {
                showError("Ошибка соединения");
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

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            showError("Ошибка экспорта");
                            return;
                        }

                        try {
                            pendingCsv = response.body().bytes();
                            exportLauncher.launch("clients.csv");

                        } catch (Exception e) {
                            showError("Не удалось получить CSV");
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ResponseBody> call,
                            Throwable t
                    ) {
                        showError("Ошибка экспорта CSV");
                    }
                });
    }

    private void onExportLocationSelected(Uri uri) {

        if (uri == null || pendingCsv == null) {
            return;
        }

        try (OutputStream output =
                     getContentResolver().openOutputStream(uri)) {

            if (output == null) {
                showError("Не удалось открыть файл");
                return;
            }

            output.write(pendingCsv);
            output.flush();

            pendingCsv = null;

            Toast.makeText(
                    this,
                    "CSV успешно сохранён",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {
            showError("Ошибка сохранения CSV");
        }
    }

    private void onCsvSelected(Uri uri) {

        if (uri == null) {
            return;
        }

        try (InputStream input =
                     getContentResolver().openInputStream(uri)) {

            if (input == null) {
                showError("Не удалось прочитать файл");
                return;
            }

            byte[] bytes = readStream(input);

            String filename = "clients.csv";

            try (android.database.Cursor cursor =
                         getContentResolver().query(
                                 uri,
                                 null,
                                 null,
                                 null,
                                 null
                         )) {

                if (cursor != null
                        && cursor.moveToFirst()) {

                    int index = cursor.getColumnIndex(
                            OpenableColumns.DISPLAY_NAME
                    );

                    if (index >= 0) {
                        filename = cursor.getString(index);
                    }
                }
            }

            RequestBody requestBody = RequestBody.create(
                    MediaType.parse("text/csv"),
                    bytes
            );

            MultipartBody.Part part =
                    MultipartBody.Part.createFormData(
                            "file",
                            filename,
                            requestBody
                    );

            ApiClient.getApi(getApplicationContext())
                    .importClients(part)
                    .enqueue(new Callback<ApiModels.CsvImportResponse>() {

                        @Override
                        public void onResponse(
                                Call<ApiModels.CsvImportResponse> call,
                                Response<ApiModels.CsvImportResponse> response
                        ) {

                            if (!response.isSuccessful()
                                    || response.body() == null) {

                                showError("Ошибка импорта");
                                return;
                            }

                            ApiModels.CsvImportResponse result =
                                    response.body();

                            String message =
                                    "Строк: " + result.totalRows
                                            + "\nИмпортировано: "
                                            + result.importedRows
                                            + "\nПропущено: "
                                            + result.skippedRows;

                            if (result.errors != null) {
                                for (String error : result.errors) {
                                    message += "\n" + error;
                                }
                            }

                            new androidx.appcompat.app.AlertDialog.Builder(
                                    ClientsActivity.this
                            )
                                    .setTitle("Результат импорта")
                                    .setMessage(message)
                                    .setPositiveButton("OK", (d, w) -> loadClients())
                                    .show();
                        }

                        @Override
                        public void onFailure(
                                Call<ApiModels.CsvImportResponse> call,
                                Throwable t
                        ) {
                            showError("Не удалось выполнить импорт");
                        }
                    });

        } catch (Exception e) {
            showError("Ошибка чтения CSV");
        }
    }

    private void showError(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (adapter != null) {
            loadClients();
        }
    }

    private byte[] readStream(InputStream input)
        throws IOException {

            ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

            byte[] buffer = new byte[8192];

            int count;

            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }

            return output.toByteArray();
        }
}
