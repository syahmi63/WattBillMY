
package com.example.wattbillmy;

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
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Declare interface components
    private Spinner spinnerMonth;
    private EditText editUnits;
    private SeekBar seekBarRebate;
    private TextView textRebate;
    private TextView textTotalCharges;
    private TextView textFinalCost;
    private Button btnCalculate;
    private Button btnSave;
    private Button btnHistory;
    private Button btnAbout;

    // Calculation variables
    private int rebatePercentage = 0;
    private double totalCharges = 0.0;
    private double finalCost = 0.0;
    private DatabaseHelper databaseHelper;
    private double calculatedUnits = 0.0;
    private boolean isCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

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

        // Connect Java variables to XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textRebate = findViewById(R.id.textRebate);
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);
        databaseHelper = new DatabaseHelper(this);

        setupMonthSpinner();
        setupRebateSlider();
        setupInputListener();

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());

        // Save bill to local database
        btnSave.setEnabled(false);
        btnSave.setOnClickListener(v -> saveBill());

        // Temporary navigation notices
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class);

            startActivity(intent);
        });

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class);

            startActivity(intent);
        });
    }

    // Populate the month dropdown
    private void setupMonthSpinner() {

        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerMonth.setAdapter(adapter);
    }

    // Handle rebate slider
    private void setupRebateSlider() {

        seekBarRebate.setMax(5);

        rebatePercentage = seekBarRebate.getProgress();
        textRebate.setText("Rebate: " + rebatePercentage + "%");

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress,
                            boolean fromUser) {

                        rebatePercentage = progress;

                        textRebate.setText(
                                "Rebate: " + progress + "%");

                        resetResults();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });
    }

    // Clear old results when electricity usage changes
    private void setupInputListener() {

        editUnits.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start,
                    int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start,
                    int before, int count) {

                resetResults();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // Reset calculation results
    private void resetResults() {

        totalCharges = 0.0;
        finalCost = 0.0;
        calculatedUnits = 0.0;
        isCalculated = false;

        textTotalCharges.setText("RM 0.00");
        textFinalCost.setText("RM 0.00");

        btnSave.setEnabled(false);
    }

    // Validate input and calculate electricity bill
    private void calculateBill() {

        String input = editUnits.getText()
                .toString().trim();

        editUnits.setError(null);

        // Check empty input
        if (input.isEmpty()) {

            editUnits.setError(
                    "Please enter electricity usage");

            editUnits.requestFocus();
            return;
        }

        double units;

        // Check valid number
        try {
            units = Double.parseDouble(input);

        } catch (NumberFormatException e) {

            editUnits.setError(
                    "Please enter a valid number");

            editUnits.requestFocus();
            return;
        }

        // Check allowed range
        if (Double.isNaN(units)
                || Double.isInfinite(units)
                || units < 1 || units > 1000) {

            editUnits.setError(
                    "Electricity usage must be 1 to 1000 kWh");

            editUnits.requestFocus();
            return;
        }

        // Calculate charges
        totalCharges = calculateElectricityCharges(units);

        // Calculate final cost after rebate
        finalCost = totalCharges -
                (totalCharges * rebatePercentage / 100.0);

        // Display formatted results
        textTotalCharges.setText(
                String.format(Locale.US,
                        "RM %.2f", totalCharges));

        textFinalCost.setText(
                String.format(Locale.US,
                        "RM %.2f", finalCost));
        calculatedUnits = units;
        isCalculated = true;
        btnSave.setEnabled(true);

        Toast.makeText(this,

                "Bill calculated successfully",
                Toast.LENGTH_SHORT).show();
    }

    // Electricity tariff block calculation
    public static double calculateElectricityCharges(double units) {

        double charges;

        if (units <= 200) {

            // Block 1
            charges = units * 0.218;

        } else if (units <= 300) {

            // Block 1 + Block 2
            charges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {

            // Block 1 + Block 2 + Block 3
            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {

            // Block 1 + Block 2 + Block 3 + Block 4
            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        return charges;
    }

    private void saveBill() {

        if (!isCalculated) {

            Toast.makeText(this,
                    "Please calculate your bill first",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        String month = spinnerMonth
                .getSelectedItem().toString();

        try {

            long result = databaseHelper.insertBill(
                    month,
                    calculatedUnits,
                    rebatePercentage,
                    totalCharges,
                    finalCost
            );

            if (result != -1) {

                Toast.makeText(this,
                        "Bill saved successfully!",
                        Toast.LENGTH_SHORT).show();

                isCalculated = false;
                btnSave.setEnabled(false);

            } else {

                Toast.makeText(this,
                        "Failed to save bill. Please try again.",
                        Toast.LENGTH_LONG).show();
            }

        } catch (android.database.sqlite.SQLiteException e) {

            Toast.makeText(this,
                    "Database error. Unable to save bill.",
                    Toast.LENGTH_LONG).show();

            android.util.Log.e("WattBillMY",
                    "Failed to save bill", e);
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
