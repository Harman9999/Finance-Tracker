package com.example.financetracker;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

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
                if(category.equals("Income")){
                    income += amountCents;
                }else{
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

        for (int i = 0; i < amountViewIds.length; i++) {
            TextView amountView = view.findViewById(amountViewIds[i]);
            amountView.setText(TransactionStore.formatAmount(categoryTotals[i]));
        }

        TextView balanceView = view.findViewById(R.id.balanceAmount);
        balanceView.setText(TransactionStore.formatAmount(income-totalSpent));
    }
}