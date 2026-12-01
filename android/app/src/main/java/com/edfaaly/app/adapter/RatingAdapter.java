package com.edfaaly.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.edfaaly.app.R;
import com.edfaaly.app.model.Models.FeedbackResponse;

import java.util.List;

public class RatingAdapter extends RecyclerView.Adapter<RatingAdapter.VH> {

    private final List<FeedbackResponse> items;

    public RatingAdapter(List<FeedbackResponse> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_rating, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        FeedbackResponse f = items.get(position);
        holder.name.setText(f.riderName);
        holder.comment.setText(f.comment != null && !f.comment.isEmpty() ? f.comment : "بدون تعليق");

        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            stars.append(i < f.rating ? "★" : "☆");
        }
        holder.stars.setText(stars.toString());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, comment, stars;

        VH(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvRaterName);
            comment = itemView.findViewById(R.id.tvRaterComment);
            stars = itemView.findViewById(R.id.tvRaterStars);
        }
    }
}
