package com.example.financetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class TransactionStore extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "finance_tracker.db";
    private static final int VERSION = 1;

    private static final String TABLE_NAME = "transactions";
    public static final String ID = "_id";

    public static final String NAME = "name";
    public static final String AMOUNT_CENTS = "amount_cents";
    public static final String CATEGORY = "category";

    public TransactionStore(Context context) {
        super(context, DATABASE_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = String.format("CREATE TABLE %s(" +
                "%s INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "%s DOUBLE NOT NULL," +
                "%s DOUBLE NOT NULL," +
                "%s FLOAT NOT NULL);", TABLE_NAME, ID, NAME, AMOUNT_CENTS, CATEGORY);
        db.execSQL(createTable);
}

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long addTransaction(/*String name, long amountCents, String category*/ContentValues contentValues) {
//        ContentValues values = new ContentValues();
//        values.put(NAME, name);
//        values.put(AMOUNT_CENTS, amountCents);
//        values.put(CATEGORY, category);
//        return getWritableDatabase().insert(TABLE_NAME, null, values);
        SQLiteDatabase database = getWritableDatabase();
        return database.insert(TABLE_NAME, null, contentValues);
    }

    public Cursor getAll() {
        SQLiteDatabase database = getWritableDatabase();
        return database.query(
                TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                ID + " DESC");
    }

    public static String formatAmount(long cents) {
        NumberFormat moneyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        return moneyFormat.format(BigDecimal.valueOf(cents, 2));
    }

    public void deleteTransactions(long id){
        SQLiteDatabase database = getWritableDatabase();
        database.delete(TABLE_NAME, ID + "=" + id, null);
    }
}