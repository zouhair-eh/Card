package com.example.memorycardgame;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class MenuActivity extends AppCompatActivity {

    private TextView tvPlayerLevel;
    private ProgressBar xpProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        tvPlayerLevel = findViewById(R.id.tvPlayerLevel);
        xpProgress = findViewById(R.id.xpProgress);
        Button btnViewReport = findViewById(R.id.btnViewReport);

        MaterialCardView cardMemory = findViewById(R.id.cardMemory);
        MaterialCardView cardMath = findViewById(R.id.cardMath);
        MaterialCardView cardSequence = findViewById(R.id.cardSequence);
        MaterialCardView cardReflex = findViewById(R.id.cardReflex);

        updatePlayerStats();

        cardMemory.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
        cardMath.setOnClickListener(v -> startActivity(new Intent(this, MathActivity.class)));
        cardSequence.setOnClickListener(v -> startActivity(new Intent(this, SequenceActivity.class)));
        cardReflex.setOnClickListener(v -> startActivity(new Intent(this, ReflexActivity.class)));

        btnViewReport.setOnClickListener(v -> startActivity(new Intent(this, ReportActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePlayerStats();
    }

    private void updatePlayerStats() {
        SharedPreferences prefs = getSharedPreferences("GamePrefs", MODE_PRIVATE);
        int xp = prefs.getInt("totalXP", 0);
        int level = (xp / 100) + 1;
        int progress = xp % 100;
        
        String rank = getRank(level);
        tvPlayerLevel.setText(String.format("Level %d: %s (%d XP)", level, rank, xp));
        
        if (xpProgress != null) {
            xpProgress.setProgress(progress);
        }
    }

    private String getRank(int level) {
        if (level < 5) return "Novice";
        if (level < 10) return "Pro";
        if (level < 20) return "Master";
        return "Legend";
    }
}
