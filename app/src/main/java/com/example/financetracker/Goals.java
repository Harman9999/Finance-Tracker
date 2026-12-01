package com.example.financetracker;

import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

public class Goals extends Fragment {

    private EditText nameInput;
    private EditText targetInput;
    private LinearLayout goalList;
    private GoalStore db;

    public Goals() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_goals, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        nameInput = view.findViewById(R.id.goalName);
        targetInput = view.findViewById(R.id.goalTarget);
        goalList = view.findViewById(R.id.goalList);
        Button addButton = view.findViewById(R.id.addGoalButton);

        db = new GoalStore(getContext());

        addButton.setOnClickListener(v -> addGoal());
        showGoals();
    }

    private void addGoal() {
        String name = nameInput.getText().toString().trim();
        String targetText = targetInput.getText().toString().trim();

        if (name.isEmpty()) {
            nameInput.setError("Enter a goal name");
            return;
        }

        if (isValid(targetText)) {
            ContentValues values = new ContentValues();
            values.put(GoalStore.NAME, name);
            values.put(GoalStore.TARGET, Double.parseDouble(targetText));
            values.put(GoalStore.SAVED, 0.0);
            db.insert(values);

            nameInput.setText("");
            targetInput.setText("");
            showGoals();
        }
    }

    private void showGoals() {
        goalList.removeAllViews();
        Cursor cursor = db.getAllGoals();

        if (!cursor.moveToFirst()) {
            TextView empty = new TextView(getContext());
            empty.setText(R.string.no_goals_yet);
            goalList.addView(empty);
            cursor.close();
            return;
        }

        do {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(GoalStore.ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(GoalStore.NAME));
            double target = cursor.getDouble(cursor.getColumnIndexOrThrow(GoalStore.TARGET));
            double saved = cursor.getDouble(cursor.getColumnIndexOrThrow(GoalStore.SAVED));
            int percent = (int) (saved / target * 100);

            TextView row = new TextView(getContext());
            row.setText(getString(R.string.goal_row, name, saved, target, percent));
            row.setTextSize(16);
            row.setPadding(0, 16, 0, 16);
            row.setOnClickListener(v -> showGoalDialog(id, saved));
            goalList.addView(row);
        } while (cursor.moveToNext());

        cursor.close();
    }

    // tapping a goal lets you add money to it or delete it
    private void showGoalDialog(long id, double saved) {
        EditText amountInput = new EditText(getContext());
        amountInput.setHint(R.string.goal_amount_hint);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.add_money_title)
                .setView(amountInput)
                .setPositiveButton(R.string.add, (dialog, which) -> {
                    String amountText = amountInput.getText().toString().trim();
                    if (isValid(amountText)) {
                        ContentValues values = new ContentValues();
                        values.put(GoalStore.SAVED, saved + Double.parseDouble(amountText));
                        db.updateSaved(id, values);
                        showGoals();
                    }
                })
                .setNeutralButton(R.string.delete, (dialog, which) -> {
                    db.deleteGoal(id);
                    showGoals();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    // amount must be a number above 0 with at most 2 decimals
    private boolean isValid(String input) {
        if (input.isEmpty()) {
            Toast.makeText(getContext(), "Please enter an amount",
                    Toast.LENGTH_SHORT).show();
            return false;
        }
        double num;
        try {
            num = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Please enter a valid number",
                    Toast.LENGTH_SHORT).show();
            return false;
        }
        int dot = input.indexOf('.');
        if (dot >= 0 && input.length() - dot - 1 > 2) {
            Toast.makeText(getContext(), "2 decimal digits max.",
                    Toast.LENGTH_SHORT).show();
            return false;
        }
        if (num <= 0) {
            Toast.makeText(getContext(), "Amount must be more than 0",
                    Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}