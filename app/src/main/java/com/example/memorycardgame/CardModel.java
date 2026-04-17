package com.example.memorycardgame;

public class CardModel {
    private int id;
    private String emoji;
    private boolean isFaceUp;
    private boolean isMatched;

    public CardModel(int id, String emoji) {
        this.id = id;
        this.emoji = emoji;
        this.isFaceUp = false;
        this.isMatched = false;
    }

    public int getId() {
        return id;
    }

    public String getEmoji() {
        return emoji;
    }

    public boolean isFaceUp() {
        return isFaceUp;
    }

    public void setFaceUp(boolean faceUp) {
        isFaceUp = faceUp;
    }

    public boolean isMatched() {
        return isMatched;
    }

    public void setMatched(boolean matched) {
        isMatched = matched;
    }

    public boolean isFlipped() {
        return isFaceUp;
    }
}
