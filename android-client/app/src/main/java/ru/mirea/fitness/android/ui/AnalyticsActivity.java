package ru.mirea.fitness.android.ui;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Map;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyticsActivity extends AppCompatActivity {

    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(25, 25, 25, 25);

        TextView title = new TextView(this);
        title.setText("Аналитическая панель");
        title.setTextSize(26);

        root.addView(title);

        scroll.addView(root);

        setContentView(scroll);

        loadClientAnalytics();
        loadApplicationAnalytics();
    }

    private void addSection(String title) {

        TextView text = new TextView(this);

        text.setText(title);
        text.setTextSize(20);
        text.setPadding(0, 25, 0, 12);

        root.addView(text);
    }

    private void addMetric(String title, String value) {

        TextView text = new TextView(this);

        text.setText(title + ": " + value);
        text.setTextSize(16);
        text.setPadding(10, 12, 10, 12);

        root.addView(text);
    }

    private void loadClientAnalytics() {

        ApiClient.getApi(getApplicationContext())
                .getClientAnalytics()
                .enqueue(new Callback<ApiModels.ClientAnalytics>() {

                    @Override
                    public void onResponse(
                            Call<ApiModels.ClientAnalytics> call,
                            Response<ApiModels.ClientAnalytics> response
                    ) {

                        if (!response.isSuccessful()
                                || response.body() == null) {
                            showError("Ошибка аналитики клиентов");
                            return;
                        }

                        ApiModels.ClientAnalytics data =
                                response.body();

                        addSection("Статистика клиентов");

                        addMetric(
                                "Активные клиенты",
                                String.valueOf(data.activeClients)
                        );

                        addMetric(
                                "Архивные клиенты",
                                String.valueOf(data.archivedClients)
                        );

                        addMetric(
                                "Общее количество посещений",
                                String.valueOf(data.totalVisits)
                        );

                        addMetric(
                                "Среднее число посещений",
                                String.format(
                                        java.util.Locale.getDefault(),
                                        "%.2f",
                                        data.averageVisitsPerActiveClient
                                )
                        );

                        addSection("Клиенты по статусам");

                        if (data.activeClientsByStatus != null) {

                            for (Map.Entry<String, Long> entry :
                                    data.activeClientsByStatus.entrySet()) {

                                addMetric(
                                        entry.getKey(),
                                        String.valueOf(entry.getValue())
                                );
                            }
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.ClientAnalytics> call,
                            Throwable t
                    ) {
                        showError("Нет соединения с сервером");
                    }
                });
    }

    private void loadApplicationAnalytics() {

        ApiClient.getApi(getApplicationContext())
                .getApplicationAnalytics()
                .enqueue(new Callback<ApiModels.ApplicationAnalytics>() {

                    @Override
                    public void onResponse(
                            Call<ApiModels.ApplicationAnalytics> call,
                            Response<ApiModels.ApplicationAnalytics> response
                    ) {

                        if (!response.isSuccessful()
                                || response.body() == null) {
                            showError("Ошибка аналитики заявок");
                            return;
                        }

                        ApiModels.ApplicationAnalytics data =
                                response.body();

                        addSection("Статистика заявок");

                        addMetric(
                                "Активные заявки",
                                String.valueOf(data.activeApplications)
                        );

                        addMetric(
                                "Архивные заявки",
                                String.valueOf(data.archivedApplications)
                        );

                        addMetric(
                                "Общая сумма заявок",
                                data.totalRequestedAmount
                        );

                        addSection("Заявки по статусам");

                        if (data.applicationsByStatus != null) {

                            for (Map.Entry<String, Long> entry :
                                    data.applicationsByStatus.entrySet()) {

                                addMetric(
                                        entry.getKey(),
                                        String.valueOf(entry.getValue())
                                );
                            }
                        }

                        addSection("Заявки по типам абонементов");

                        if (data.applicationsByMembershipType != null) {

                            for (Map.Entry<String, Long> entry :
                                    data.applicationsByMembershipType.entrySet()) {

                                addMetric(
                                        entry.getKey(),
                                        String.valueOf(entry.getValue())
                                );
                            }
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ApiModels.ApplicationAnalytics> call,
                            Throwable t
                    ) {
                        showError("Нет соединения с сервером");
                    }
                });
    }

    private void showError(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
