package ru.mirea.fitness.android.ui;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.net.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MembershipTypesActivity extends AppCompatActivity {

    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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

        container.addView(ClientUi.heading(this, "Типы абонементов"));
        container.addView(ClientUi.text(
                this, "Доступные программы клуба", 13, ClientUi.MUTED
        ));

        ClientUi.space(container, this, 18);
        scroll.addView(container);
        setContentView(scroll);

        loadTypes();
    }

    private void loadTypes() {
        ApiClient.getApi(getApplicationContext())
                .getMembershipTypes()
                .enqueue(new Callback<List<ApiModels.MembershipType>>() {
                    @Override
                    public void onResponse(
                            Call<List<ApiModels.MembershipType>> call,
                            Response<List<ApiModels.MembershipType>> response
                    ) {
                        if (!response.isSuccessful() || response.body() == null) {
                            showMessage("Ошибка загрузки справочника");
                            return;
                        }

                        container.removeViews(
                                3, Math.max(0, container.getChildCount() - 3)
                        );

                        if (response.body().isEmpty()) {
                            container.addView(ClientUi.text(
                                    MembershipTypesActivity.this,
                                    "Типы абонементов пока не добавлены",
                                    14,
                                    ClientUi.MUTED
                            ));
                            return;
                        }

                        for (ApiModels.MembershipType type : response.body()) {
                            LinearLayout card = ClientUi.card(
                                    MembershipTypesActivity.this
                            );

                            TextView name = ClientUi.text(
                                    MembershipTypesActivity.this,
                                    type.name == null ? "Без названия" : type.name,
                                    17,
                                    ClientUi.TEXT
                            );
                            name.setTypeface(null, android.graphics.Typeface.BOLD);

                            TextView code = ClientUi.text(
                                    MembershipTypesActivity.this,
                                    "Код: " + type.code,
                                    12,
                                    ClientUi.ACCENT
                            );

                            TextView duration = ClientUi.text(
                                    MembershipTypesActivity.this,
                                    "Продолжительность: "
                                            + type.durationMonths + " мес.",
                                    14,
                                    ClientUi.MUTED
                            );

                            TextView description = ClientUi.text(
                                    MembershipTypesActivity.this,
                                    type.description == null
                                            ? "Описание отсутствует"
                                            : type.description,
                                    14,
                                    ClientUi.TEXT
                            );

                            card.addView(name);
                            ClientUi.space(card, MembershipTypesActivity.this, 6);
                            card.addView(code);
                            ClientUi.space(card, MembershipTypesActivity.this, 8);
                            card.addView(duration);
                            ClientUi.space(card, MembershipTypesActivity.this, 6);
                            card.addView(description);

                            ClientUi.addCard(
                                    container, card, MembershipTypesActivity.this
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<ApiModels.MembershipType>> call,
                            Throwable t
                    ) {
                        showMessage("Нет соединения с сервером");
                    }
                });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}