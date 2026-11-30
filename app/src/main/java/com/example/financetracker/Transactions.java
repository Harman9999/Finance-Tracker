package com.example.financetracker;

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
    private TransactionStore store;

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
        Button addButton = view.findViewById(R.id.addTransactionButton);

        store = new TransactionStore(requireContext());

        // Show the same categories that appear on the Home page.
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.transaction_categories,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        addButton.setOnClickListener(v -> addTransaction());
        showTransactions();
    }

    private void addTransaction() {
        String name = nameInput.getText().toString().trim();
        String amountText = amountInput.getText().toString().trim();

        if (name.isEmpty()) {
            nameInput.setError("Enter a transaction name");
            return;
        }

        long amountCents;
        try {
            // Convert dollars to cents before saving.
            amountCents = new BigDecimal(amountText)
                    .movePointRight(2)
                    .longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            amountInput.setError("Enter a cost with up to 2 decimal places");
            return;
        }

        if (amountCents <= 0) {
            amountInput.setError("Cost must be greater than zero");
            return;
        }

        String category = categorySpinner.getSelectedItem().toString();
        long rowId = store.addTransaction(name, amountCents, category);

        if (rowId == -1) {
            Toast.makeText(requireContext(), "Could not save transaction",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        nameInput.setText("");
        amountInput.setText("");
        categorySpinner.setSelection(0);

        showTransactions();
        Toast.makeText(requireContext(), "Transaction added",
                Toast.LENGTH_SHORT).show();
    }

    private void showTransactions() {
        transactionList.removeAllViews();

        try (Cursor cursor = store.getAllTransactions()) {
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
                row.setText(getString(
                        R.string.transaction_row,
                        name,
                        category,
                        TransactionStore.formatAmount(amountCents)));
                row.setTextSize(16);
                row.setPadding(0, 16, 0, 16);
                transactionList.addView(row);
            }
        }
    }

    @Override
    public void onDestroyView() {
        store.close();
        super.onDestroyView();
    }
}