package com.example.memorycardgame;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SequenceActivity extends AppCompatActivity {

    private List<Integer> sequence = new ArrayList<>();
    private List<Integer> playerSequence = new ArrayList<>();
    private MaterialCardView[] buttons = new MaterialCardView[4];
    private int[] colors = {0xFFE57373, 0xFF64B5F6, 0xFF81C784, 0xFFFFF176};
    private int[] darkColors = {0xFFB71C1C, 0xFF0D47A1, 0xFF1B5E20, 0xFFF57F17};
    
    private int level = 1;
    private TextView tvScore;
    private Button btnStart;
    private boolean isWatching = true;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sequence);

        tvScore = findViewById(R.id.tvSeqScore);
        btnStart = findViewById(R.id.btnStartSeq);
        
        buttons[0] = findViewById(R.id.btnRed);
        buttons[1] = findViewById(R.id.btnBlue);
        buttons[2] = findViewById(R.id.btnGreen);
        buttons[3] = findViewById(R.id.btnYellow);

        for (int i = 0; i < 4; i++) {
            final int index = i;
            buttons[i].setOnClickListener(v -> onButtonClick(index));
        }

        btnStart.setOnClickListener(v -> startNextLevel());
    }

    private void startNextLevel() {
        isWatching = true;
        playerSequence.clear();
        sequence.add(new Random().nextInt(4));
        tvScore.setText("LEVEL: " + sequence.size());
        btnStart.setVisibility(View.INVISIBLE);
        playSequence();
    }

    private void playSequence() {
        for (int i = 0; i < sequence.size(); i++) {
            final int index = sequence.get(i);
            handler.postDelayed(() -> flashButton(index), (i + 1) * 800);
        }
        handler.postDelayed(() -> {
            isWatching = false;
            Toast.makeText(this, "Your Turn!", Toast.LENGTH_SHORT).show();
        }, (sequence.size() + 1) * 800);
    }

    private void flashButton(int index) {
        buttons[index].setCardBackgroundColor(darkColors[index]);
        handler.postDelayed(() -> buttons[index].setCardBackgroundColor(colors[index]), 400);
    }

    private void onButtonClick(int index) {
        if (isWatching) return;

        flashButton(index);
        playerSequence.add(index);

        if (playerSequence.get(playerSequence.size() - 1) != sequence.get(playerSequence.size() - 1)) {
            gameOver();
            return;
        }

        if (playerSequence.size() == sequence.size()) {
            isWatching = true;
            Toast.makeText(this, "Great! Next Level...", Toast.LENGTH_SHORT).show();
            handler.postDelayed(this::startNextLevel, 1000);
        }
    }

    private void gameOver() {
        Toast.makeText(this, "Wrong Sequence! Game Over. Level: " + sequence.size(), Toast.LENGTH_LONG).show();
        addXP(sequence.size() * 5);
        sequence.clear();
        btnStart.setVisibility(View.VISIBLE);
        btnStart.setText("TRY AGAIN");
    }

    private void addXP(int amount) {
        SharedPreferences prefs = getSharedPreferences("GamePrefs", MODE_PRIVATE);
        int currentXP = prefs.getInt("totalXP", 0);
        prefs.edit().putInt("totalXP", currentXP + amount).apply();
    }
}
