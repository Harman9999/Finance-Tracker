package com.example.financetracker;

import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.math.BigDecimal;

public class Transactions extends Fragment {

    private EditText nameInput;
    private EditText amountInput;
    private Spinner categorySpinner;
    private LinearLayout transactionList;
    private LinearLayout transactionDel;
    private TransactionStore db;

    public Transactions() {
        // Required empty constructor.
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transactions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        nameInput = view.findViewById(R.id.transactionName);
        amountInput = view.findViewById(R.id.transactionAmount);
        categorySpinner = view.findViewById(R.id.categorySpinner);
        transactionList = view.findViewById(R.id.transactionList);
        //transactionDel = view.findViewById(R.id.transactionDel);
        Button addButton = view.findViewById(R.id.addTransactionButton);

        db = new TransactionStore(requireContext());

        addButton.setOnClickListener(v -> addTransaction());
        showTransactions();
    }

    private void addTransaction() {
        String name = nameInput.getText().toString().trim();
        String amountText = amountInput.getText().toString().trim();
        if(!(name.isEmpty() || amountText.isEmpty())){
            double num = Double.parseDouble(amountText);

            String check = "";
            boolean invalidDecimal = false;
            if(amountText.contains(".")){
                check = amountText.substring(amountText.indexOf(".") + 1);
                invalidDecimal = check.length() > 2 ;
            }

            if(invalidDecimal) {
                amountInput.setError("Enter a cost with up to 2 decimal places");
                return;
            }

            if (num <= 0) {
                amountInput.setError("Cost must be greater than zero");
                return;
            }

            String category = categorySpinner.getSelectedItem().toString();
            ContentValues values = new ContentValues();
            values.put(TransactionStore.NAME, name);
            values.put(TransactionStore.AMOUNT_CENTS, Math.round(num * 100));
            values.put(TransactionStore.CATEGORY, category);
            db.addTransaction(values);

            nameInput.setText("");
            amountInput.setText("");
            categorySpinner.setSelection(0);

            showTransactions();
            Toast.makeText(requireContext(), "Transaction added",
                    Toast.LENGTH_SHORT).show();
        }
        else if(name.isEmpty()){
            nameInput.setError("Enter a transaction name");
            return;
        }else{
            amountInput.setError("Enter a transaction amount");
            return;
        }
    }

    private void showTransactions() {
        transactionList.removeAllViews();

        try (Cursor cursor = db.getAll()) {
            int nameColumn = cursor.getColumnIndexOrThrow(TransactionStore.NAME);
            int amountColumn = cursor.getColumnIndexOrThrow(TransactionStore.AMOUNT_CENTS);
            int categoryColumn = cursor.getColumnIndexOrThrow(TransactionStore.CATEGORY);

            if (cursor.getCount() == 0) {
                TextView emptyMessage = new TextView(requireContext());
                emptyMessage.setText(R.string.no_transactions_yet);
                transactionList.addView(emptyMessage);
                return;
            }

            while (cursor.moveToNext()) {
                String name = cursor.getString(nameColumn);
                long amountCents = cursor.getLong(amountColumn);
                String category = cursor.getString(categoryColumn);

                TextView row = new TextView(requireContext());
                View view = getLayoutInflater().inflate(R.layout.transaction_item, transactionList, false);
                row.setText(getString(
                        R.string.transaction_row,
                        name,
                        category,
                        TransactionStore.formatAmount(amountCents)));
                row.setTextSize(16);
                row.setPadding(0, 16, 0, 16);
                Button delete = new Button(requireContext());
                delete.setText("Delete");
                delete.setMinimumWidth(0);
                transactionList.addView(row);
                transactionList.addView(delete);
            }
        }
    }

    @Override
    public void onDestroyView() {
        db.close();
        super.onDestroyView();
    }
}