package com.edfaaly.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.edfaaly.app.R;
import com.edfaaly.app.model.Models.NotificationResponse;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.VH> {

    private final List<NotificationResponse> items;

    public NotificationAdapter(List<NotificationResponse> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        NotificationResponse n = items.get(position);
        holder.title.setText(n.title);
        holder.when.setText(n.createdAt != null ? n.createdAt : "");
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, when;

        VH(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvNotifTitle);
            when = itemView.findViewById(R.id.tvNotifWhen);
        }
    }
}
