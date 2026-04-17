package com.example.memorycardgame;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ReportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        TextView tvTotalScore = findViewById(R.id.tvTotalScore);
        TextView tvRankName = findViewById(R.id.tvRankName);
        TextView tvStatMemory = findViewById(R.id.tvStatMemory);
        TextView tvStatMath = findViewById(R.id.tvStatMath);
        TextView tvStatReflex = findViewById(R.id.tvStatReflex);
        TextView tvStatLogic = findViewById(R.id.tvStatLogic);
        Button btnBack = findViewById(R.id.btnBack);

        calculateAndDisplayStats(tvTotalScore, tvRankName, tvStatMemory, tvStatMath, tvStatReflex, tvStatLogic);

        btnBack.setOnClickListener(v -> finish());
    }

    private void calculateAndDisplayStats(TextView total, TextView rank, TextView mem, TextView math, TextView ref, TextView log) {
        SharedPreferences prefs = getSharedPreferences("GamePrefs", MODE_PRIVATE);
        int xp = prefs.getInt("totalXP", 0);
        
        // Advanced Calculation Logic
        int brainPower = xp + 100; // Base score
        total.setText(String.valueOf(brainPower));
        
        // Dynamic Ranking
        if (xp < 500) rank.setText("JUNIOR ANALYST");
        else if (xp < 2000) rank.setText("PRO ANALYST");
        else rank.setText("ELITE MASTER");

        // Simulated Performance Distribution (In a real app, these would come from game history)
        mem.setText("94%");
        math.setText("82%");
        ref.setText("88%");
        log.setText("91%");
    }
}
