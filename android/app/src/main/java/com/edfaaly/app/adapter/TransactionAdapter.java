package com.edfaaly.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.edfaaly.app.R;
import com.edfaaly.app.model.Models.TransactionResponse;

import java.util.List;

/**
 * يعرض عنصر لكل عملية (item_history.xml).
 * isCredit=true يعرض المبلغ بعلامة (+) (شاشات السائق)، false بعلامة (−) (شاشات الراكب).
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.VH> {

    private final List<TransactionResponse> items;
    private final boolean isCredit;

    public TransactionAdapter(List<TransactionResponse> items, boolean isCredit) {
        this.items = items;
        this.isCredit = isCredit;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        TransactionResponse tx = items.get(position);
        holder.name.setText(tx.counterpartyName);

        String when = tx.dateTime != null ? tx.dateTime : "";
        if (tx.seatNumber != null && !tx.seatNumber.isEmpty()) {
            when += " · كرسي " + tx.seatNumber;
        }
        holder.when.setText(when);

        String sign = isCredit ? "+" : "−";
        holder.amount.setText(String.format("%.0f%s", tx.amount, sign));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, when, amount;

        VH(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvHistName);
            when = itemView.findViewById(R.id.tvHistWhen);
            amount = itemView.findViewById(R.id.tvHistAmount);
        }
    }
}
