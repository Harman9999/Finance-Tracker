package com.example.financetracker;

import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class Transactions extends Fragment {

    private EditText nameInput;
    private EditText amountInput;
    private Spinner categorySpinner;
    private LinearLayout transactionList;
    private final ArrayList<CheckBox> checkBoxCounter = new ArrayList<>();
    private final ArrayList<Long> idCounter = new ArrayList<>();
    private TransactionStore db;

    public Transactions() {
        // Required empty constructor.
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transactions, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        nameInput = view.findViewById(R.id.transactionName);
        amountInput = view.findViewById(R.id.transactionAmount);
        categorySpinner = view.findViewById(R.id.categorySpinner);
        transactionList = view.findViewById(R.id.transactionList);
        Button addButton = view.findViewById(R.id.addTransactionButton);
        Button del = view.findViewById(R.id.deleteBtn);

        db = new TransactionStore(getContext());

        addButton.setOnClickListener(v -> addTransaction());
        del.setOnClickListener(v -> deleteTransactions());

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
            Toast.makeText(getContext(), "Transaction added",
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
        checkBoxCounter.clear();
        idCounter.clear();

        try (Cursor cursor = db.getAll()) {
            int idColumn = cursor.getColumnIndexOrThrow(TransactionStore.ID);
            int nameColumn = cursor.getColumnIndexOrThrow(TransactionStore.NAME);
            int amountColumn = cursor.getColumnIndexOrThrow(TransactionStore.AMOUNT_CENTS);
            int categoryColumn = cursor.getColumnIndexOrThrow(TransactionStore.CATEGORY);

            if (cursor.getCount() == 0) {
                TextView emptyMessage = new TextView(getContext());
                emptyMessage.setText(R.string.no_transactions_yet);
                transactionList.addView(emptyMessage);
                return;
            }

            while (cursor.moveToNext()) {
                long id = cursor.getLong(idColumn);
                String name = cursor.getString(nameColumn);
                long amountCents = cursor.getLong(amountColumn);
                String category = cursor.getString(categoryColumn);

                CheckBox row = new CheckBox(getContext());
                //View view = getLayoutInflater().inflate(R.layout.transaction_item, transactionList, false);
                row.setText(getString(
                        R.string.transaction_row,
                        name,
                        category,
                        TransactionStore.formatAmount(amountCents)));
                row.setTextSize(16);
                row.setPadding(40, 16, 0, 16);
                checkBoxCounter.add(row);
                idCounter.add(id);
                transactionList.addView(row);
            }
        }
    }
    private void deleteTransactions(){
        for(int i = 0; i < checkBoxCounter.size(); i++){
            if(checkBoxCounter.get(i).isChecked()){
                db.deleteTransactions(idCounter.get(i));
            }
        }
        showTransactions();
    }
}