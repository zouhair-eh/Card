package com.example.memorycardgame;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.android.material.card.MaterialCardView;
import java.util.Random;

public class ReflexActivity extends AppCompatActivity {

    private TextView tvScore, tvTimer;
    private MaterialCardView targetCircle;
    private Button btnStart;
    private ConstraintLayout container;
    private int hits = 0;
    private CountDownTimer gameTimer;
    private boolean isPlaying = false;
    private Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reflex);

        tvScore = findViewById(R.id.tvReflexScore);
        tvTimer = findViewById(R.id.tvReflexTimer);
        targetCircle = findViewById(R.id.targetCircle);
        btnStart = findViewById(R.id.btnStartReflex);
        container = findViewById(R.id.reflexContainer);

        targetCircle.setVisibility(View.GONE);

        btnStart.setOnClickListener(v -> startGame());
        targetCircle.setOnClickListener(v -> onTargetHit());
    }

    private void startGame() {
        hits = 0;
        isPlaying = true;
        tvScore.setText("Hits: 0");
        btnStart.setVisibility(View.GONE);
        targetCircle.setVisibility(View.VISIBLE);
        moveTarget();

        gameTimer = new CountDownTimer(20000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimer.setText(millisUntilFinished / 1000 + "s");
            }

            @Override
            public void onFinish() {
                endGame();
            }
        }.start();
    }

    private void onTargetHit() {
        if (!isPlaying) return;
        hits++;
        tvScore.setText("Hits: " + hits);
        moveTarget();
    }

    private void moveTarget() {
        int maxWidth = container.getWidth() - targetCircle.getWidth();
        int maxHeight = container.getHeight() - targetCircle.getHeight() - 150;

        if (maxWidth <= 0 || maxHeight <= 0) return;

        targetCircle.setX(random.nextInt(maxWidth));
        targetCircle.setY(random.nextInt(maxHeight) + 100);
    }

    private void endGame() {
        isPlaying = false;
        targetCircle.setVisibility(View.GONE);
        btnStart.setVisibility(View.VISIBLE);
        btnStart.setText("TRY AGAIN");
        
        Toast.makeText(this, "Game Over! Total Hits: " + hits, Toast.LENGTH_LONG).show();
        addXP(hits * 3);
    }

    private void addXP(int amount) {
        SharedPreferences prefs = getSharedPreferences("GamePrefs", MODE_PRIVATE);
        int currentXP = prefs.getInt("totalXP", 0);
        prefs.edit().putInt("totalXP", currentXP + amount).apply();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (gameTimer != null) gameTimer.cancel();
    }
}
