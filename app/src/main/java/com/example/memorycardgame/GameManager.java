package com.example.memorycardgame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameManager {
    private List<CardModel> cards;
    private int score;
    private int moves;

    public GameManager() {
        initializeGame();
    }

    public void initializeGame() {
        cards = new ArrayList<>();
        score = 0;
        moves = 0;
        String[] emojis = {"🍎", "🍌", "🍇", "🍓", "🍒", "🍍", "🥝", "🍉"};
        
        List<String> deck = new ArrayList<>();
        for (String emoji : emojis) {
            deck.add(emoji);
            deck.add(emoji);
        }
        Collections.shuffle(deck);

        for (int i = 0; i < deck.size(); i++) {
            cards.add(new CardModel(i, deck.get(i)));
        }
    }

    public List<CardModel> getCards() {
        return cards;
    }

    public int getScore() {
        return score;
    }

    public int getMoves() {
        return moves;
    }

    public boolean checkMatch(CardModel c1, CardModel c2) {
        moves++;
        if (c1.getEmoji().equals(c2.getEmoji())) {
            c1.setMatched(true);
            c2.setMatched(true);
            score += 10;
            return true;
        }
        return false;
    }

    public boolean isGameOver() {
        for (CardModel card : cards) {
            if (!card.isMatched()) return false;
        }
        return true;
    }
}
