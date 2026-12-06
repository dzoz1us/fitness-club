package ru.mirea.fitness.android.ui.adapter;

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

public class ClientAdapter
        extends RecyclerView.Adapter<ClientAdapter.Holder> {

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

        if (items != null) {
            clients.addAll(items);
        }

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

        LinearLayout row = new LinearLayout(parent.getContext());

        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(12, 18, 12, 18);

        CheckBox checkBox = new CheckBox(parent.getContext());

        TextView info = new TextView(parent.getContext());
        info.setTextSize(15);
        info.setPadding(12, 0, 0, 0);

        row.addView(checkBox);

        row.addView(
                info,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        return new Holder(row, checkBox, info);
    }

    @Override
    public void onBindViewHolder(
            @NonNull Holder holder,
            int position
    ) {

        ApiModels.Client client = clients.get(position);

        holder.info.setText(
                client.fullName
                        + "\n" + client.email
                        + "\n" + client.phone
                        + "\nСтатус: " + client.clientStatus
                        + "\nПосещения: " + client.totalVisits
        );

        holder.checkBox.setOnCheckedChangeListener(null);

        holder.checkBox.setChecked(
                selectedIds.contains(client.id)
        );

        holder.checkBox.setOnCheckedChangeListener(
                (button, checked) -> {

                    if (checked) {
                        selectedIds.add(client.id);
                    } else {
                        selectedIds.remove(client.id);
                    }

                    listener.onSelectionChanged(
                            selectedIds.size()
                    );
                }
        );

        holder.itemView.setOnClickListener(v ->
                listener.onClientClick(client)
        );
    }

    @Override
    public int getItemCount() {
        return clients.size();
    }

    static class Holder extends RecyclerView.ViewHolder {

        CheckBox checkBox;
        TextView info;

        Holder(
                @NonNull LinearLayout itemView,
                CheckBox checkBox,
                TextView info
        ) {
            super(itemView);

            this.checkBox = checkBox;
            this.info = info;
        }
    }
}
