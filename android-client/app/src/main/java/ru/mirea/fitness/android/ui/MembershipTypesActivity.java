package ru.mirea.fitness.android.ui;

import android.os.Bundle;
import android.view.ViewGroup;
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

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(30, 30, 30, 30);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(container);

        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("Типы абонементов");
        title.setTextSize(25);

        container.addView(title);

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

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            Toast.makeText(
                                    MembershipTypesActivity.this,
                                    "Ошибка загрузки справочника",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        container.removeViews(
                                1,
                                Math.max(0, container.getChildCount() - 1)
                        );

                        for (ApiModels.MembershipType type : response.body()) {

                            TextView item = new TextView(
                                    MembershipTypesActivity.this
                            );

                            item.setText(
                                    type.name
                                            + "\nКод: " + type.code
                                            + "\nПродолжительность: "
                                            + type.durationMonths + " мес."
                                            + "\n" + type.description
                            );

                            item.setTextSize(16);
                            item.setPadding(15, 20, 15, 20);

                            container.addView(
                                    item,
                                    new LinearLayout.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.WRAP_CONTENT
                                    )
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<ApiModels.MembershipType>> call,
                            Throwable t
                    ) {

                        Toast.makeText(
                                MembershipTypesActivity.this,
                                "Нет соединения с сервером",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }
}
