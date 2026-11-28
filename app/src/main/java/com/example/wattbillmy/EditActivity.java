package com.example.wattbillmy;

import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;
import java.util.Locale;

public class EditActivity extends AppCompatActivity {

    private Spinner spinnerEditMonth;
    private EditText editBillUnits;
    private SeekBar seekBarEditRebate;

    private TextView textEditRebate;
    private TextView textEditTotal;
    private TextView textEditFinal;

    private Button btnUpdate;
    private Button btnCancelEdit;

    private DatabaseHelper databaseHelper;

    private long billId = -1;

    private final String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit);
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
        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        editBillUnits = findViewById(R.id.editBillUnits);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);

        textEditRebate = findViewById(R.id.textEditRebate);
        textEditTotal = findViewById(R.id.textEditTotal);
        textEditFinal = findViewById(R.id.textEditFinal);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);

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

        setupMonthSpinner();

        seekBarEditRebate.setMax(5);

        // Retrieve existing record
        if (!loadExistingBill()) {
            finish();
            return;
        }

        setupInputListeners();

        // Display initial calculation
        calculatePreview();

        // Update existing record
        btnUpdate.setOnClickListener(v -> updateBill());

        // Return without saving
        btnCancelEdit.setOnClickListener(v -> finish());
    }

    // Populate month dropdown
    private void setupMonthSpinner() {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerEditMonth.setAdapter(adapter);
    }

    // Retrieve existing bill from SQLite
    private boolean loadExistingBill() {

        try (Cursor cursor =
                     databaseHelper.getBillById(billId)) {

            if (!cursor.moveToFirst()) {

                Toast.makeText(this,
                        "Bill record not found",
                        Toast.LENGTH_SHORT).show();

                return false;
            }

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_MONTH));

            double units = cursor.getDouble(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_UNITS));

            int rebate = cursor.getInt(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_REBATE));

            // Select previously saved month
            for (int i = 0; i < months.length; i++) {

                if (months[i].equals(month)) {
                    spinnerEditMonth.setSelection(i);
                    break;
                }
            }

            // Display previously saved usage
            editBillUnits.setText(
                    BigDecimal.valueOf(units)
                            .stripTrailingZeros()
                            .toPlainString());

            // Display previously saved rebate
            seekBarEditRebate.setProgress(rebate);

            textEditRebate.setText(
                    "Rebate: " + rebate + "%");

            return true;

        } catch (SQLiteException e) {

            Toast.makeText(this,
                    "Unable to load bill record",
                    Toast.LENGTH_LONG).show();

            android.util.Log.e("WattBillMY",
                    "Load edit record failed", e);

            return false;
        }
    }

    // Detect changes to usage and rebate
    private void setupInputListeners() {

        editBillUnits.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start,
                            int count, int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s, int start,
                            int before, int count) {

                        calculatePreview();
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                });

        seekBarEditRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress,
                            boolean fromUser) {

                        textEditRebate.setText(
                                "Rebate: " + progress + "%");

                        calculatePreview();
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar) {
                    }
                });
    }

    // Validate electricity usage
    private Double getValidUnits() {

        String input = editBillUnits.getText()
                .toString().trim();

        editBillUnits.setError(null);

        if (input.isEmpty()) {

            editBillUnits.setError(
                    "Please enter electricity usage");

            return null;
        }

        double units;

        try {

            units = Double.parseDouble(input);

        } catch (NumberFormatException e) {

            editBillUnits.setError(
                    "Please enter a valid number");

            return null;
        }

        if (Double.isNaN(units)
                || Double.isInfinite(units)
                || units < 1 || units > 1000) {

            editBillUnits.setError(
                    "Electricity usage must be 1 to 1000 kWh");

            return null;
        }

        return units;
    }

    // Automatically calculate updated bill
    private void calculatePreview() {

        Double units = getValidUnits();

        if (units == null) {

            textEditTotal.setText("RM 0.00");
            textEditFinal.setText("RM 0.00");

            btnUpdate.setEnabled(false);

            return;
        }

        int rebate = seekBarEditRebate.getProgress();

        double totalCharges =
                MainActivity.calculateElectricityCharges(units);

        double finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        textEditTotal.setText(
                String.format(Locale.US,
                        "RM %.2f", totalCharges));

        textEditFinal.setText(
                String.format(Locale.US,
                        "RM %.2f", finalCost));

        btnUpdate.setEnabled(true);
    }

    // Update selected record in SQLite
    private void updateBill() {

        Double units = getValidUnits();

        if (units == null) {

            editBillUnits.requestFocus();
            return;
        }

        String month = spinnerEditMonth
                .getSelectedItem().toString();

        int rebate = seekBarEditRebate.getProgress();

        double totalCharges =
                MainActivity.calculateElectricityCharges(units);

        double finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        try {

            boolean result = databaseHelper.updateBill(
                    billId,
                    month,
                    units,
                    rebate,
                    totalCharges,
                    finalCost
            );

            if (result) {

                Toast.makeText(this,
                        "Bill updated successfully!",
                        Toast.LENGTH_SHORT).show();

                finish();

            } else {

                Toast.makeText(this,
                        "Failed to update bill",
                        Toast.LENGTH_LONG).show();
            }

        } catch (SQLiteException e) {

            Toast.makeText(this,
                    "Database error. Unable to update bill.",
                    Toast.LENGTH_LONG).show();

            android.util.Log.e("WattBillMY",
                    "Update bill failed", e);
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