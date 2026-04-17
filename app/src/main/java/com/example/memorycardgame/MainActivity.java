package com.example.memorycardgame;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private GridLayout gridLayout;
    private TextView tvMoves, tvTimer, tvBest;
    private GameManager gameManager;
    private List<TextView> cardViews;

    private CardModel firstFlipped = null;
    private CardModel secondFlipped = null;
    private boolean isBusy = false;

    private int seconds = 0;
    private boolean isTimerRunning = false;
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gridLayout = findViewById(R.id.gridLayout);
        tvMoves = findViewById(R.id.tvMoves);
        tvTimer = findViewById(R.id.tvTimer);
        tvBest = findViewById(R.id.tvBest);
        Button btnRestart = findViewById(R.id.btnRestart);

        gameManager = new GameManager();
        loadBestScore();
        setupGrid();
        updateUI();

        btnRestart.setOnClickListener(v -> restartGame());
    }

    private void startTimer() {
        if (isTimerRunning) return;
        isTimerRunning = true;
        timerHandler.post(new Runnable() {
            @Override
            public void run() {
                if (isTimerRunning) {
                    seconds++;
                    int mins = seconds / 60;
                    int secs = seconds % 60;
                    tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));
                    timerHandler.postDelayed(this, 1000);
                }
            }
        });
    }

    private void stopTimer() {
        isTimerRunning = false;
    }

    private void setupGrid() {
        gridLayout.removeAllViews();
        cardViews = new ArrayList<>();
        List<CardModel> cards = gameManager.getCards();
        int columns = 4;

        for (int i = 0; i < cards.size(); i++) {
            final CardModel card = cards.get(i);
            final int index = i;

            TextView cardView = new TextView(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.rowSpec = GridLayout.spec(i / columns, 1f);
            params.columnSpec = GridLayout.spec(i % columns, 1f);
            params.setMargins(10, 10, 10, 10);
            cardView.setLayoutParams(params);

            cardView.setBackgroundResource(R.drawable.card_back);
            cardView.setGravity(Gravity.CENTER);
            cardView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);
            cardView.setText("?");
            cardView.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            cardView.setElevation(4f);

            cardView.setOnClickListener(v -> onCardClicked(card, index));

            gridLayout.addView(cardView);
            cardViews.add(cardView);
        }
    }

    private void onCardClicked(CardModel card, int index) {
        if (isBusy || card.isFaceUp() || card.isMatched()) return;

        if (!isTimerRunning && seconds == 0) startTimer();

        flipAnimation(cardViews.get(index), card.getEmoji(), true);
        card.setFaceUp(true);

        if (firstFlipped == null) {
            firstFlipped = card;
        } else {
            secondFlipped = card;
            isBusy = true;

            boolean isMatch = gameManager.checkMatch(firstFlipped, secondFlipped);
            updateUI();

            if (isMatch) {
                matchAnimation(cardViews.get(firstFlipped.getId()));
                matchAnimation(cardViews.get(secondFlipped.getId()));
                
                if (gameManager.isGameOver()) {
                    stopTimer();
                    handleWin();
                }
                firstFlipped = null;
                secondFlipped = null;
                isBusy = false;
            } else {
                handler.postDelayed(() -> {
                    flipAnimation(cardViews.get(firstFlipped.getId()), "?", false);
                    flipAnimation(cardViews.get(secondFlipped.getId()), "?", false);
                    firstFlipped.setFaceUp(false);
                    secondFlipped.setFaceUp(false);
                    firstFlipped = null;
                    secondFlipped = null;
                    isBusy = false;
                }, 1000);
            }
        }
    }

    private void flipAnimation(TextView view, String text, boolean isFront) {
        view.animate().rotationY(90f).setDuration(150).withEndAction(() -> {
            view.setText(text);
            if (isFront) {
                view.setBackgroundResource(R.drawable.card_front_bg);
                view.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            } else {
                view.setBackgroundResource(R.drawable.card_back);
                view.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            }
            view.setRotationY(-90f);
            view.animate().rotationY(0f).setDuration(150).start();
        }).start();
    }

    private void matchAnimation(TextView view) {
        view.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200).withEndAction(() -> {
            view.animate().scaleX(1f).scaleY(1f).setDuration(200).start();
        }).start();
    }

    private void updateUI() {
        tvMoves.setText(String.valueOf(gameManager.getMoves()));
    }

    private void handleWin() {
        SharedPreferences prefs = getSharedPreferences("MemoryGame", MODE_PRIVATE);
        int bestMoves = prefs.getInt("bestMoves", Integer.MAX_VALUE);
        
        String timeStr = tvTimer.getText().toString();
        if (gameManager.getMoves() < bestMoves) {
            prefs.edit().putInt("bestMoves", gameManager.getMoves()).apply();
            tvBest.setText(String.valueOf(gameManager.getMoves()));
            Toast.makeText(this, getString(R.string.new_record, timeStr, gameManager.getMoves()), Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, getString(R.string.you_win, timeStr, gameManager.getMoves()), Toast.LENGTH_LONG).show();
        }
    }

    private void loadBestScore() {
        SharedPreferences prefs = getSharedPreferences("MemoryGame", MODE_PRIVATE);
        int bestMoves = prefs.getInt("bestMoves", -1);
        if (bestMoves != -1) {
            tvBest.setText(String.valueOf(bestMoves));
        }
    }

    private void restartGame() {
        stopTimer();
        seconds = 0;
        tvTimer.setText(R.string.default_time);
        gameManager.initializeGame();
        setupGrid();
        updateUI();
        isBusy = false;
        firstFlipped = null;
        secondFlipped = null;
    }
}
