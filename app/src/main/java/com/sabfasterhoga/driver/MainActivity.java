package com.sabfasterhoga.driver;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    EditText etDate;
    Button btnCalculate, btnCopy, btnShare, btnReset;
    TextView tvResult;
    View resultCard;

    int yearSel, monthSel, daySel;
    boolean isDateSelected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etDate = findViewById(R.id.etDate);
        btnCalculate = findViewById(R.id.btnCalculateEventAge);
        btnCopy = findViewById(R.id.btnCopyEventAge);
        btnShare = findViewById(R.id.btnShareEventAge);
        btnReset = findViewById(R.id.btnResetEventAge);
        tvResult = findViewById(R.id.tvEventAgeResult);
        resultCard = findViewById(R.id.resultCardEventAge);

        etDate.setOnClickListener(v -> openDatePicker());
        btnCalculate.setOnClickListener(v -> calculateAge());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetAll());
    }

    private void openDatePicker() {
        Calendar c = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    month += 1;
                    yearSel = year;
                    monthSel = month;
                    daySel = day;

                    etDate.setText(day + "/" + month + "/" + year);
                    isDateSelected = true;
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void calculateAge() {
        if (!isDateSelected) {
            Toast.makeText(this, "Please select a date!", Toast.LENGTH_SHORT).show();
            return;
        }

        LocalDate eventDate = LocalDate.of(yearSel, monthSel, daySel);
        LocalDate today = LocalDate.now();

        if (eventDate.isAfter(today)) {
            Toast.makeText(this, "Future date not allowed!", Toast.LENGTH_SHORT).show();
            return;
        }

        Period diff = Period.between(eventDate, today);

        String result = "Years: " + diff.getYears() +
                "\nMonths: " + diff.getMonths() +
                "\nDays: " + diff.getDays();

        tvResult.setText(result);

        // Show result card + buttons
        resultCard.setVisibility(View.VISIBLE);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);

        Toast.makeText(this, "Calculated", Toast.LENGTH_SHORT).show();
    }

    private void copyResult() {
        String text = tvResult.getText().toString();

        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Event Age", text);
        cm.setPrimaryClip(clip);

        Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String text = tvResult.getText().toString();

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(intent, "Share via"));

        Toast.makeText(this, "Sharing...", Toast.LENGTH_SHORT).show();
    }

    private void resetAll() {
        etDate.setText("");
        tvResult.setText("Years: --\nMonths: --\nDays: --");
        resultCard.setVisibility(View.GONE);
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        isDateSelected = false;

        Toast.makeText(this, "Reset complete", Toast.LENGTH_SHORT).show();
    }
}
