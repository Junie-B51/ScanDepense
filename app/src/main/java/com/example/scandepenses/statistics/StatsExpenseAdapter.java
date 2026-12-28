package com.example.scandepenses.statistics;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.scandepenses.R;
import com.example.scandepenses.database.Expense;

import java.util.ArrayList;
import java.util.List;

/** Liste des dépenses de l'écran Statistiques (layout : item_stats_expense.xml). */
public class StatsExpenseAdapter extends RecyclerView.Adapter<StatsExpenseAdapter.ViewHolder> {

    private final List<Expense> items = new ArrayList<>();

    public void setItems(List<Expense> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_stats_expense, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Expense e = items.get(position);
        holder.shop.setText(e.getShopName());
        holder.date.setText(StatsFormat.toDisplayDate(e.getExpenseDate()));
        holder.amount.setText(StatsFormat.formatFcfa(e.getTotalAmount()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView shop;
        final TextView date;
        final TextView amount;

        ViewHolder(View itemView) {
            super(itemView);
            shop = itemView.findViewById(R.id.tvItemShop);
            date = itemView.findViewById(R.id.tvItemDate);
            amount = itemView.findViewById(R.id.tvItemAmount);
        }
    }
}
