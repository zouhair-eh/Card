package com.example.memorycardgame;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class ColorMatchActivity extends AppCompatActivity {

    private TextView tvScore, tvTimer, tvWord;
    private int score = 0;
    private String[] colorNames = {"RED", "BLUE", "GREEN", "YELLOW", "PURPLE"};
    private int[] colorValues = {0xFFFF5252, 0xFF64B5F6, 0xFF81C784, 0xFFFFF176, 0xFF9C27B0};
    private int currentWordIndex, currentColorIndex;
    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_color_match);

        tvScore = findViewById(R.id.tvColorScore);
        tvTimer = findViewById(R.id.tvColorTimer);
        tvWord = findViewById(R.id.tvColorWord);
        Button btnNo = findViewById(R.id.btnWrong);
        Button btnYes = findViewById(R.id.btnRight);

        nextQuestion();
        startTimer();

        btnYes.setOnClickListener(v -> checkAnswer(true));
        btnNo.setOnClickListener(v -> checkAnswer(false));
    }

    private void nextQuestion() {
        Random r = new Random();
        currentWordIndex = r.nextInt(colorNames.length);
        // 50% chance to match
        if (r.nextBoolean()) {
            currentColorIndex = currentWordIndex;
        } else {
            currentColorIndex = r.nextInt(colorValues.length);
        }

        tvWord.setText(colorNames[currentWordIndex]);
        tvWord.setTextColor(colorValues[currentColorIndex]);
    }

    private void checkAnswer(boolean clickedYes) {
        boolean isMatch = (currentWordIndex == currentColorIndex);
        if (clickedYes == isMatch) {
            score++;
            tvScore.setText("Score: " + score);
        } else {
            score = Math.max(0, score - 1);
            tvScore.setText("Score: " + score);
        }
        nextQuestion();
    }

    private void startTimer() {
        timer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long l) {
                tvTimer.setText(l / 1000 + "s");
            }

            @Override
            public void onFinish() {
                Toast.makeText(ColorMatchActivity.this, "Time's up! Score: " + score, Toast.LENGTH_LONG).show();
                addXP(score * 4);
                finish();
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
        if (timer != null) timer.cancel();
    }
}
