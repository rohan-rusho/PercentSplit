package com.tiktokdownloaderlite;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextValue, editTextPercentages;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCardPercentSplit;
    private TextView textSplitAmounts;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextValue = findViewById(R.id.editTextValue);
        editTextPercentages = findViewById(R.id.editTextPercentages);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCardPercentSplit = findViewById(R.id.resultCardPercentSplit);
        textSplitAmounts = findViewById(R.id.textSplitAmounts);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateSplit();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateSplit() {
        String valueStr = editTextValue.getText().toString().trim();
        String percentsStr = editTextPercentages.getText().toString().trim();

        if (valueStr.isEmpty() || percentsStr.isEmpty()) {
            Toast.makeText(this, "Please enter a value and percentages.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double value = Double.parseDouble(valueStr);

            String[] percs = percentsStr.split(",");
            double totalPercent = 0.0;
            double[] percArray = new double[percs.length];

            for (int i = 0; i < percs.length; i++) {
                String p = percs[i].replace("%", "").trim();
                double v = Double.parseDouble(p);
                if (v < 0) {
                    Toast.makeText(this, "Percentages must be positive.", Toast.LENGTH_SHORT).show();
                    return;
                }
                percArray[i] = v;
                totalPercent += v;
            }

            if (Math.abs(totalPercent - 100.0) > 0.1) {
                Toast.makeText(this, "Percentages must sum to 100.", Toast.LENGTH_SHORT).show();
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < percArray.length; i++) {
                double amt = value * percArray[i] / 100.0;
                sb.append(String.format("%.1f%%: ৳ %.2f", percArray[i], amt));
                if (i != percArray.length - 1) sb.append("\n");
            }
            resultText = sb.toString();
            textSplitAmounts.setText(resultText);

            resultCardPercentSplit.setVisibility(View.VISIBLE);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

            editTextPercentages.setText("");
            editTextValue.setText("");

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers/percentages.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (!resultText.isEmpty()) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("PercentSplit Result", resultText);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareResult() {
        if (!resultText.isEmpty()) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
            startActivity(Intent.createChooser(shareIntent, "Share Result"));
        }
    }

    private void resetFields() {
        editTextValue.setText("");
        editTextPercentages.setText("");
        resultText = "";
        textSplitAmounts.setText("Results will appear here.");
        resultCardPercentSplit.setVisibility(View.GONE);
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}