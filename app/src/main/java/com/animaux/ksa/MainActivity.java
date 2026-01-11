package com.animaux.ksa;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextWakeTime, editTextMood;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textWakeScoreResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextWakeTime = findViewById(R.id.editTextWakeTime);
        editTextMood = findViewById(R.id.editTextMood);
        btnCalculate = findViewById(R.id.btnCalculateWakeScore);
        btnCopy = findViewById(R.id.btnCopyWakeScore);
        btnShare = findViewById(R.id.btnShareWakeScore);
        btnReset = findViewById(R.id.btnResetWakeScore);
        resultCard = findViewById(R.id.resultCardWakeScore);
        textWakeScoreResult = findViewById(R.id.textWakeScoreResult);

        resultCard.setVisibility(View.VISIBLE);
        textWakeScoreResult.setText("Morning readiness score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateWakeScore());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateWakeScore() {
        String wakeStr = editTextWakeTime.getText().toString().trim();
        String moodStr = editTextMood.getText().toString().trim();

        if (wakeStr.isEmpty() || moodStr.isEmpty()) {
            resultText = "Enter wake time and mood.";
            textWakeScoreResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        try {
            String[] parts = wakeStr.split(":");
            if (parts.length != 2) throw new Exception();
            int wakeHour = Integer.parseInt(parts[0]);
            int wakeMin = Integer.parseInt(parts[1]);
            int mood = Integer.parseInt(moodStr);

            if (wakeHour < 0 || wakeHour > 23 || wakeMin < 0 || wakeMin > 59 || mood < 1 || mood > 10) {
                resultText = "Wake: HH:mm 24h, Mood: 1–10.";
            } else {
                int baseHour = 4, baseMin = 30;
                int wakeTotal = wakeHour * 60 + wakeMin;
                int baseTotal = baseHour * 60 + baseMin;
                int diff = wakeTotal - baseTotal; // Delay in minutes
                if (diff < 0) diff = 0;
                int lostPts = (diff / 60) * 2;
                int score = 100 - lostPts + mood * 6;
                if (score > 100) score = 100;
                if (score < 0) score = 0;
                resultText = "Morning Readiness Score: " + score + " / 100";
            }

            textWakeScoreResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Morning Readiness Score:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Morning Readiness Score:") ? View.VISIBLE : View.GONE);

        } catch (Exception e) {
            resultText = "Please use HH:mm (e.g., 06:30) and mood 1–10.";
            textWakeScoreResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Morning Readiness Score:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WakeScore Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Morning Readiness Score:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextWakeTime.setText("");
        editTextMood.setText("");
        resultText = "";
        textWakeScoreResult.setText("Morning readiness score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}