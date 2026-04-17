package com.example.memorycardgame;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class CardAdapter extends BaseAdapter {
    private Context context;
    private List<CardModel> cards;

    public CardAdapter(Context context, List<CardModel> cards) {
        this.context = context;
        this.cards = cards;
    }

    @Override
    public int getCount() {
        return cards.size();
    }

    @Override
    public Object getItem(int position) {
        return cards.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_1, parent, false);
        }

        TextView textView = convertView.findViewById(android.R.id.text1);
        CardModel card = cards.get(position);

        textView.setTextSize(32);
        textView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        textView.setPadding(0, 50, 0, 50);

        if (card.isFaceUp() || card.isMatched()) {
            textView.setText(card.getEmoji());
            textView.setBackgroundResource(R.drawable.card_front_bg);
        } else {
            textView.setText("");
            textView.setBackgroundResource(R.drawable.card_back);
        }

        return convertView;
    }
}
