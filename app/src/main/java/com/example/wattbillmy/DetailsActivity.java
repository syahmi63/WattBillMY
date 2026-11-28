package com.example.wattbillmy;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import androidx.appcompat.app.AlertDialog;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class DetailsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private TextView textDetailMonth;
    private TextView textDetailUnits;
    private TextView textDetailTotal;
    private TextView textDetailRebate;
    private TextView textDetailFinal;

    private Button btnEdit;
    private Button btnDelete;
    private Button btnBackHistory;

    private long billId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_details);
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

        // Connect XML components
        textDetailMonth = findViewById(R.id.textDetailMonth);
        textDetailUnits = findViewById(R.id.textDetailUnits);
        textDetailTotal = findViewById(R.id.textDetailTotal);
        textDetailRebate = findViewById(R.id.textDetailRebate);
        textDetailFinal = findViewById(R.id.textDetailFinal);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBackHistory = findViewById(R.id.btnBackHistory);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Receive selected bill ID
        billId = getIntent().getLongExtra("BILL_ID", -1);

        if (billId == -1) {

            Toast.makeText(this,
                    "Invalid bill record",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        // Return to Bill History
        btnBackHistory.setOnClickListener(v -> finish());

        // Open Edit Bill page
        btnEdit.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DetailsActivity.this,
                    EditActivity.class);

            intent.putExtra("BILL_ID", billId);

            startActivity(intent);
        });

        // Temporary Delete button
        // Delete selected bill record
        btnDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(DetailsActivity.this)
                    .setTitle("Delete Record")
                    .setMessage("Are you sure you want to delete this bill?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        boolean deleted = databaseHelper.deleteBill(billId);

                        if (deleted) {

                            Toast.makeText(this,
                                    "Bill deleted successfully!",
                                    Toast.LENGTH_SHORT).show();

                            finish();

                        } else {

                            Toast.makeText(this,
                                    "Failed to delete bill.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", (dialog, which) ->
                            dialog.dismiss())
                    .show();
        });
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (billId != -1 && !isFinishing()) {
            loadBillDetails();
        }
    }

    // Retrieve the selected bill from SQLite
    private void loadBillDetails() {

        try (Cursor cursor =
                     databaseHelper.getBillById(billId)) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_MONTH));

                double units = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_UNITS));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_REBATE));

                double totalCharges = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_TOTAL));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_FINAL));

                // Display retrieved values
                textDetailMonth.setText(month);

                textDetailUnits.setText(
                        String.format(Locale.US,
                                "%s kWh",
                                java.math.BigDecimal.valueOf(units)
                                        .stripTrailingZeros()
                                        .toPlainString()));

                textDetailTotal.setText(
                        String.format(Locale.US,
                                "RM %.2f", totalCharges));

                textDetailRebate.setText(
                        String.format(Locale.US,
                                "%d%%", rebate));

                textDetailFinal.setText(
                        String.format(Locale.US,
                                "RM %.2f", finalCost));

            } else {

                Toast.makeText(this,
                        "Bill record not found",
                        Toast.LENGTH_SHORT).show();

                finish();
            }

        } catch (android.database.sqlite.SQLiteException e) {

            Toast.makeText(this,
                    "Unable to load bill details",
                    Toast.LENGTH_LONG).show();

            android.util.Log.e("WattBillMY",
                    "Database error", e);

            finish();
        }
    }

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {
            databaseHelper.close();
        }

        super.onDestroy();
    }
}