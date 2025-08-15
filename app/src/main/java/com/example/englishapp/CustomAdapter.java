package com.example.englishapp;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;


public class CustomAdapter extends RecyclerView.Adapter<CustomAdapter.MyViewHolder> {
    private final Context context;
    private final ArrayList english_word, chinese_text, part_of_speech, is_favorite;
    private final Speaker speaker;
    private final ArrayList<String> correctRecord;
    private final String mode;
    CustomAdapter(Context context, ArrayList english_word, ArrayList chinese_text, ArrayList part_of_speech,
                  ArrayList is_favorite, Speaker speaker, ArrayList<String> correctRecord, String mode){
        this.context =  context;
        this.english_word = english_word;
        this.chinese_text = chinese_text;
        this.part_of_speech = part_of_speech;
        this.is_favorite = is_favorite;
        this.speaker = speaker;
        this.correctRecord = correctRecord;
        this.mode = mode;
    }
    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.my_item_row, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.textViewEnglishWord.setText(String.valueOf(english_word.get(position)));
        holder.textViewChineseText.setText(String.valueOf(part_of_speech.get(position)) + " " + String.valueOf(chinese_text.get(position)));
        holder.imageButtonFavorite.setImageResource(String.valueOf(is_favorite.get(position)).equals("1") ? R.drawable.add_to_favorites_red : R.drawable.add_to_favorites);
        if(correctRecord != null && correctRecord.get(position).equals("0")){
                holder.textViewEnglishWord.setTextColor(Color.RED);
                holder.textViewChineseText.setTextColor(Color.RED);

        }
        holder.imageButtonFavorite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();
                boolean isCurrentlyFavorite = String.valueOf(is_favorite.get(currentPosition)).equals("1");
                MySQLiteOpenHelper myDB = new MySQLiteOpenHelper(context);

                myDB.setFavorite(
                        String.valueOf(english_word.get(currentPosition)),
                        String.valueOf(chinese_text.get(currentPosition)),
                        !isCurrentlyFavorite
            );

                is_favorite.set(currentPosition, isCurrentlyFavorite ? "0" : "1");

                holder.imageButtonFavorite.setImageResource(!isCurrentlyFavorite ? R.drawable.add_to_favorites_red : R.drawable.add_to_favorites);
            }
        });
        if("word".equals(mode)) {
            holder.textViewChineseText.setVisibility(TextView.INVISIBLE);
        }
        holder.itemRowLinearLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();
                speaker.speak(String.valueOf(english_word.get(currentPosition)));
                if("word".equals(mode)) {
                    if (holder.textViewChineseText.getVisibility() == TextView.VISIBLE) {
                        holder.textViewChineseText.setVisibility(TextView.INVISIBLE);
                    } else {
                        holder.textViewChineseText.setVisibility(TextView.VISIBLE);
                    }
                }
                }
        });

        holder.imageButtonDictionary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();
                Intent intent = new Intent(context, ActivityWeb.class);
                intent.putExtra("english_word", String.valueOf(english_word.get(currentPosition)));
                intent.putExtra("web", "cambridge");
                context.startActivity(intent);
            }
        });
        holder.imageButtonWebVideo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();
                Intent intent = new Intent(context, ActivityWeb.class);
                intent.putExtra("english_word", String.valueOf(english_word.get(currentPosition)));
                intent.putExtra("web", "youglish");
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return english_word.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView textViewEnglishWord, textViewChineseText;
        LinearLayout itemRowLinearLayout;
        ImageButton imageButtonFavorite, imageButtonDictionary, imageButtonWebVideo;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewEnglishWord = itemView.findViewById(R.id.textViewEnglish);
            textViewChineseText = itemView.findViewById(R.id.textViewChinese);
            itemRowLinearLayout = itemView.findViewById(R.id.itemRowLinearLayout);
            imageButtonFavorite = itemView.findViewById(R.id.imageButtonFavorite);
            imageButtonDictionary = itemView.findViewById(R.id.imageButtonDictionary);
            imageButtonWebVideo = itemView.findViewById(R.id.imageButtonWebVideo);
        }
    }
}
