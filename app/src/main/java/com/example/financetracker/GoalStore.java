package com.example.financetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class GoalStore extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "goalsDatabase";
    private static final int VERSION = 1;

    private static final String TABLE_NAME = "goals";
    protected static final String ID = "_id";
    protected static final String NAME = "name";
    protected static final String TARGET = "target";
    protected static final String SAVED = "saved";

    static final String CREATE_TABLE =
            String.format("CREATE TABLE %s (" +
                    "%s INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "%s TEXT NOT NULL, " +
                    "%s DOUBLE NOT NULL, " +
                    "%s DOUBLE NOT NULL);", TABLE_NAME, ID, NAME, TARGET, SAVED);

    public GoalStore(@Nullable Context context) {
        super(context, DATABASE_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldV, int newV) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(sqLiteDatabase);
    }

    public long insert(ContentValues contentValues) {
        SQLiteDatabase database = getWritableDatabase();
        return database.insert(TABLE_NAME, null, contentValues);
    }

    public Cursor getAllGoals() {
        SQLiteDatabase database = getWritableDatabase();
        return database.query(TABLE_NAME,
                new String[]{ID, NAME, TARGET, SAVED},
                null, null, null, null, ID);
    }

    public int updateSaved(long id, ContentValues contentValues) {
        SQLiteDatabase database = getWritableDatabase();
        return database.update(TABLE_NAME, contentValues, ID + "=" + id, null);
    }

    public int deleteGoal(long id) {
        SQLiteDatabase database = getWritableDatabase();
        return database.delete(TABLE_NAME, ID + "=" + id, null);
    }
}