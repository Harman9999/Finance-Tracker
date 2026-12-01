package com.example.financetracker;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.graphics.Color;

import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;
import java.util.List;

public class Home extends Fragment {

    public Home() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateAmounts();
    }

    private void updateAmounts() {
        View view = getView();
        if (view == null) {
            return;
        }

        String[] categories =
                getResources().getStringArray(R.array.transaction_categories);


        int[] amountViewIds = {
                R.id.shoppingBalance,
                R.id.entertainmentBalance,
                R.id.transportBalance,
                R.id.healthBalance,
                R.id.subBalance,
                R.id.incomeBalance,
                R.id.otherBalance
        };

        long[] categoryTotals = new long[categories.length];
        long totalSpent = 0;
        long income = 0;

        TransactionStore store = new TransactionStore(getContext());

        try (Cursor cursor = store.getAll()) {
            int amountColumn = cursor.getColumnIndexOrThrow(TransactionStore.AMOUNT_CENTS);
            int categoryColumn = cursor.getColumnIndexOrThrow(TransactionStore.CATEGORY);

            while (cursor.moveToNext()) {
                long amountCents = cursor.getLong(amountColumn);
                String category = cursor.getString(categoryColumn);
                if (category.equals("Income")) {
                    income += amountCents;
                } else {
                    totalSpent += amountCents;
                }

                for (int i = 0; i < categories.length; i++) {
                    if (categories[i].equals(category)) {
                        categoryTotals[i] += amountCents;
                        break;
                    }
                }
            }
        }
        store.close();

        for (int i = 0; i < amountViewIds.length; i++) {
            TextView amountView = view.findViewById(amountViewIds[i]);
            amountView.setText(TransactionStore.formatAmount(categoryTotals[i]));
        }

        TextView balanceView = view.findViewById(R.id.balanceAmount);
        balanceView.setText(TransactionStore.formatAmount(income - totalSpent));

        updateChart(view, categories, categoryTotals, totalSpent);
    }

    private void updateChart(View view, String[] categories, long[] categoryTotals, long totalSpent) {
        PieChart chart = view.findViewById(R.id.spendingChart);
        int[] colorIds = {
                R.color.category_shopping,
                R.color.category_entertainment,
                R.color.category_transport,
                R.color.category_health,
                R.color.category_subscriptions,
                0,
                R.color.category_other
        };

        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        for (int i = 0; i < categories.length; i++) {

            if (!categories[i].equals("Income") && categoryTotals[i] > 0) {
                entries.add(new PieEntry(categoryTotals[i], categories[i]));
                colors.add(ContextCompat.getColor(requireContext(), colorIds[i]));
            }
        }

        if (entries.isEmpty()) {
            chart.clear();
            chart.setNoDataText(getString(R.string.chart_empty_state));
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setDrawValues(false);

        chart.setData(new PieData(dataSet));
        chart.setDrawHoleEnabled(true);
        chart.setCenterText(getString(R.string.total_spent_label) +"\n"+ TransactionStore.formatAmount(totalSpent));
        chart.setCenterTextSize(14f);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setEntryLabelColor(Color.BLACK);
        chart.animateY(600);
        chart.invalidate();
    }
}