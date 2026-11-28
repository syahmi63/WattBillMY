package com.example.wattbillmy;
import android.content.Intent;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private DatabaseHelper databaseHelper;

    private final ArrayList<HashMap<String, String>>
            billList = new ArrayList<>();

    private final ArrayList<Long>
            billIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        androidx.core.view.WindowCompat
                .getInsetsController(
                        getWindow(),
                        getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        listViewBills = findViewById(R.id.listViewBills);

        TextView textEmpty = findViewById(R.id.textEmpty);
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        databaseHelper = new DatabaseHelper(this);

        // Display a message when no records exist
        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    long selectedBillId = billIds.get(position);

                    Intent intent = new Intent(
                            HistoryActivity.this,
                            DetailsActivity.class);

                    intent.putExtra("BILL_ID", selectedBillId);

                    startActivity(intent);
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    // Retrieve saved bills from SQLite
    private void loadBills() {

        billList.clear();
        billIds.clear();

        try (Cursor cursor = databaseHelper.getAllBills()) {

            while (cursor.moveToNext()) {

                long id = cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_ID));

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_MONTH));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_FINAL));

                HashMap<String, String> bill =
                        new HashMap<>();

                bill.put("month", month);

                bill.put("finalCost",
                        String.format(Locale.US,
                                "RM %.2f", finalCost));

                billList.add(bill);
                billIds.add(id);
            }

        } catch (android.database.sqlite.SQLiteException e) {

            billList.clear();
            billIds.clear();

            Toast.makeText(this,
                    "Unable to load saved bills.",
                    Toast.LENGTH_LONG).show();

            android.util.Log.e(
                    "WattBillMY", "Database error", e);
        }

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                billList,
                R.layout.item_bill,
                new String[]{"month", "finalCost"},
                new int[]{
                        R.id.textItemMonth,
                        R.id.textItemFinalCost
                }
        );

        listViewBills.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {
            databaseHelper.close();
        }

        super.onDestroy();
    }
}