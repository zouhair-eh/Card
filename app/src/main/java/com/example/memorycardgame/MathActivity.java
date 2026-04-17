package com.example.memorycardgame;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class MathActivity extends AppCompatActivity {

    private TextView tvScore, tvTimer, tvQuestion;
    private EditText etAnswer;
    private int score = 0;
    private int correctAnswer;
    private CountDownTimer countDownTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_math);

        tvScore = findViewById(R.id.tvMathScore);
        tvTimer = findViewById(R.id.tvMathTimer);
        tvQuestion = findViewById(R.id.tvQuestion);
        etAnswer = findViewById(R.id.etAnswer);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        generateQuestion();
        startTimer();

        btnSubmit.setOnClickListener(v -> checkAnswer());
    }

    private void generateQuestion() {
        Random random = new Random();
        int a = random.nextInt(20) + 1;
        int b = random.nextInt(20) + 1;
        int operation = random.nextInt(2); // 0 for +, 1 for -

        if (operation == 0) {
            correctAnswer = a + b;
            tvQuestion.setText(String.format(java.util.Locale.getDefault(), "%d + %d = ?", a, b));
        } else {
            if (a < b) { int temp = a; a = b; b = temp; }
            correctAnswer = a - b;
            tvQuestion.setText(String.format(java.util.Locale.getDefault(), "%d - %d = ?", a, b));
        }
        etAnswer.setText("");
    }

    private void checkAnswer() {
        String input = etAnswer.getText().toString();
        if (input.isEmpty()) return;

        try {
            int userAnswer = Integer.parseInt(input);
            if (userAnswer == correctAnswer) {
                score++;
                tvScore.setText(String.format(java.util.Locale.getDefault(), "Score: %d", score));
                generateQuestion();
            } else {
                Toast.makeText(this, "Wrong! Try again", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimer.setText(String.format(java.util.Locale.getDefault(), "%ds", millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                tvTimer.setText("0s");
                etAnswer.setEnabled(false);
                findViewById(R.id.btnSubmit).setEnabled(false);
                Toast.makeText(MathActivity.this, "Time's up! Final Score: " + score, Toast.LENGTH_LONG).show();
                addXP(score * 2);
            }
        }.start();
    }

    private void addXP(int amount) {
        SharedPreferences prefs = getSharedPreferences("GamePrefs", MODE_PRIVATE);
        int currentXP = prefs.getInt("totalXP", 0);
        prefs.edit().putInt("totalXP", currentXP + amount).apply();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}
