package ru.mirea.fitness.android.ui.adapter;

import android.graphics.Typeface;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import ru.mirea.fitness.android.model.ApiModels;
import ru.mirea.fitness.android.ui.ClientUi;

public class ClientAdapter extends RecyclerView.Adapter<ClientAdapter.Holder> {

    public interface Listener {
        void onClientClick(ApiModels.Client client);
        void onSelectionChanged(int count);
    }

    private final List<ApiModels.Client> clients = new ArrayList<>();
    private final Set<Long> selectedIds = new LinkedHashSet<>();
    private final Listener listener;

    public ClientAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setClients(List<ApiModels.Client> items) {
        clients.clear();
        selectedIds.clear();

        if (items != null) clients.addAll(items);

        notifyDataSetChanged();
        listener.onSelectionChanged(0);
    }

    public List<Long> getSelectedIds() {
        return new ArrayList<>(selectedIds);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        android.content.Context context = parent.getContext();

        LinearLayout outer = new LinearLayout(context);
        outer.setOrientation(LinearLayout.VERTICAL);

        LinearLayout card = ClientUi.card(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(android.view.Gravity.CENTER_VERTICAL);

        CheckBox checkBox = new CheckBox(context);
        checkBox.setButtonTintList(
                android.content.res.ColorStateList.valueOf(ClientUi.ACCENT)
        );

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
                ClientUi.dp(context, 10),
                ClientUi.dp(context, 2),
                0,
                ClientUi.dp(context, 2)
        );

        TextView name = ClientUi.text(context, "", 16, ClientUi.TEXT);
        name.setTypeface(null, Typeface.BOLD);

        TextView email = ClientUi.text(context, "", 13, ClientUi.MUTED);
        TextView phone = ClientUi.text(context, "", 13, ClientUi.MUTED);
        TextView status = ClientUi.text(context, "", 12, ClientUi.ACCENT);

        content.addView(name);
        ClientUi.space(content, context, 5);
        content.addView(email);
        ClientUi.space(content, context, 3);
        content.addView(phone);
        ClientUi.space(content, context, 7);
        content.addView(status);

        card.addView(checkBox);
        card.addView(content, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        ));

        outer.addView(card);

        LinearLayout.LayoutParams cardParams =
                (LinearLayout.LayoutParams) card.getLayoutParams();
        cardParams.bottomMargin = ClientUi.dp(context, 12);
        card.setLayoutParams(cardParams);

        return new Holder(outer, checkBox, name, email, phone, status);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ApiModels.Client client = clients.get(position);

        holder.name.setText(
                client.fullName == null ? "Без имени" : client.fullName
        );
        holder.email.setText(
                client.email == null ? "Email не указан" : client.email
        );
        holder.phone.setText(
                client.phone == null ? "Телефон не указан" : client.phone
        );

        holder.status.setText(
                "Статус: " + (client.clientStatus == null ? "—" : client.clientStatus)
                        + "   •   Посещения: "
                        + (client.totalVisits == null ? 0 : client.totalVisits)
        );

        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(selectedIds.contains(client.id));

        holder.checkBox.setOnCheckedChangeListener((button, checked) -> {
            if (checked) selectedIds.add(client.id);
            else selectedIds.remove(client.id);

            listener.onSelectionChanged(selectedIds.size());
        });

        holder.itemView.setOnClickListener(v -> listener.onClientClick(client));
    }

    @Override
    public int getItemCount() {
        return clients.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        TextView name;
        TextView email;
        TextView phone;
        TextView status;

        Holder(
                @NonNull LinearLayout itemView,
                CheckBox checkBox,
                TextView name,
                TextView email,
                TextView phone,
                TextView status
        ) {
            super(itemView);
            this.checkBox = checkBox;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.status = status;
        }
    }
}