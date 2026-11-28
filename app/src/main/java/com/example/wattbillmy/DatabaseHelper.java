
package com.example.wattbillmy;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database information
    private static final String DATABASE_NAME =
            "ElectricityBill.db";

    private static final int DATABASE_VERSION = 1;

    // Table name
    public static final String TABLE_NAME = "bills";

    // Column names
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL = "total_charges";
    public static final String COL_FINAL = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null,
                DATABASE_VERSION);
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT NOT NULL, "
                + COL_UNITS + " REAL NOT NULL, "
                + COL_REBATE + " INTEGER NOT NULL, "
                + COL_TOTAL + " REAL NOT NULL, "
                + COL_FINAL + " REAL NOT NULL)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        // No database migration is required for version 1.
        throw new IllegalStateException(
                "Database migration not implemented");
    }

    // CREATE: Insert a new bill
    public long insertBill(String month, double units,
                           int rebate, double totalCharges,
                           double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_FINAL, finalCost);

        return db.insert(TABLE_NAME, null, values);
    }

    // READ: Retrieve all bills in calendar month order
    public Cursor getAllBills() {

        SQLiteDatabase db = getReadableDatabase();

        String orderBy = "CASE " + COL_MONTH
                + " WHEN 'January' THEN 1"
                + " WHEN 'February' THEN 2"
                + " WHEN 'March' THEN 3"
                + " WHEN 'April' THEN 4"
                + " WHEN 'May' THEN 5"
                + " WHEN 'June' THEN 6"
                + " WHEN 'July' THEN 7"
                + " WHEN 'August' THEN 8"
                + " WHEN 'September' THEN 9"
                + " WHEN 'October' THEN 10"
                + " WHEN 'November' THEN 11"
                + " WHEN 'December' THEN 12"
                + " ELSE 13 END, " + COL_ID + " DESC";

        return db.query(TABLE_NAME, null, null,
                null, null, null, orderBy);
    }

    // READ: Retrieve a specific bill
    public Cursor getBillById(long id) {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_NAME,
                null,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }

    // UPDATE: Edit an existing bill
    public boolean updateBill(long id, String month,
                              double units, int rebate,
                              double totalCharges,
                              double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_FINAL, finalCost);

        int result = db.update(
                TABLE_NAME,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // DELETE: Remove a bill
    public boolean deleteBill(long id) {

        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete(
                TABLE_NAME,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
}
