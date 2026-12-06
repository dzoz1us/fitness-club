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
        scroll.setBackgroundColor(ClientUi.BACKGROUND);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(
                ClientUi.dp(this, 18),
                ClientUi.dp(this, 20),
                ClientUi.dp(this, 18),
                ClientUi.dp(this, 24)
        );

        root.addView(ClientUi.heading(this, "Аналитика"));
        root.addView(ClientUi.text(
                this, "Показатели работы фитнес-клуба", 13, ClientUi.MUTED
        ));

        ClientUi.space(root, this, 18);
        scroll.addView(root);
        setContentView(scroll);

        loadClientAnalytics();
        loadApplicationAnalytics();
    }

    private void addSection(String title) {
        TextView heading = ClientUi.text(this, title, 18, ClientUi.TEXT);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(heading);
        ClientUi.space(root, this, 10);
    }

    private void addMetric(String title, String value) {
        LinearLayout card = ClientUi.card(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView label = ClientUi.text(this, title, 14, ClientUi.MUTED);
        TextView result = ClientUi.text(this, value, 16, ClientUi.ACCENT);
        result.setTypeface(null, android.graphics.Typeface.BOLD);
        result.setGravity(android.view.Gravity.END);

        card.addView(label, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
        ));
        card.addView(result);

        ClientUi.addCard(root, card, this);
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
                        if (!response.isSuccessful() || response.body() == null) {
                            showError("Ошибка аналитики клиентов");
                            return;
                        }

                        ApiModels.ClientAnalytics data = response.body();

                        addSection("Клиенты");
                        addMetric("Активные клиенты", String.valueOf(data.activeClients));
                        addMetric("Архивные клиенты", String.valueOf(data.archivedClients));
                        addMetric("Всего посещений", String.valueOf(data.totalVisits));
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
                                addMetric(entry.getKey(), String.valueOf(entry.getValue()));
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
                        if (!response.isSuccessful() || response.body() == null) {
                            showError("Ошибка аналитики заявок");
                            return;
                        }

                        ApiModels.ApplicationAnalytics data = response.body();

                        addSection("Заявки на абонементы");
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
                                data.totalRequestedAmount == null
                                        ? "—" : data.totalRequestedAmount
                        );

                        addSection("Заявки по статусам");

                        if (data.applicationsByStatus != null) {
                            for (Map.Entry<String, Long> entry :
                                    data.applicationsByStatus.entrySet()) {
                                addMetric(entry.getKey(), String.valueOf(entry.getValue()));
                            }
                        }

                        addSection("Заявки по типам абонементов");

                        if (data.applicationsByMembershipType != null) {
                            for (Map.Entry<String, Long> entry :
                                    data.applicationsByMembershipType.entrySet()) {
                                addMetric(entry.getKey(), String.valueOf(entry.getValue()));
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
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}