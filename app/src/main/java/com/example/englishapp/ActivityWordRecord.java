package com.example.englishapp;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Map;

public class ActivityWordRecord extends AppCompatActivity {
    RecyclerView recyclerViewWordRecord;
    private ArrayList<String> english_word, chinese_text, part_of_speech, is_favorite, answerID, correctRecord;
    Speaker speaker;
    MySQLiteOpenHelper myDB;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_word_record);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();

        initTools();

        getIntentData();

        getAnswerData();

        setRecyclerView();
    }
    private void initViews(){
        recyclerViewWordRecord = findViewById(R.id.recyclerViewWordRecord);
    }
    private void initTools(){
        myDB = new MySQLiteOpenHelper(ActivityWordRecord.this);
        speaker = new Speaker(ActivityWordRecord.this);

        english_word = new ArrayList<>();
        chinese_text = new ArrayList<>();
        part_of_speech = new ArrayList<>();
        is_favorite = new ArrayList<>();
    }
    private void getIntentData(){
        if(getIntent().hasExtra("answerID")) {
            answerID = getIntent().getStringArrayListExtra("answerID");
        }else{
            Log.d("987", "answerID");
        }
        if(getIntent().hasExtra("correct_record")) {
            correctRecord = getIntent().getStringArrayListExtra("correct_record");
        }else{
            Log.d("987", "correctRecord");
        }
        Log.d("45678", String.valueOf(answerID.size()));
    }

    private void getAnswerData(){
        for(int i = 0; i < answerID.size(); i++){
            Map<String, String> filters = Map.of(
                    "_id" , answerID.get(i)
            );

            Map<String, ArrayList<String>> dataMap = myDB.getFilteredData(filters);
            english_word.add(dataMap.get("english_word").get(0));
            chinese_text.add(dataMap.get("chinese_text").get(0));
            part_of_speech.add(dataMap.get("part_of_speech").get(0));
            is_favorite.add(dataMap.get("is_favorite").get(0));
        }
    }
    private void setRecyclerView(){
        CustomAdapter customAdapter = new CustomAdapter(
                ActivityWordRecord.this,
                english_word,
                chinese_text,
                part_of_speech,
                is_favorite,
                speaker,
                correctRecord,
                "record"
        );

        recyclerViewWordRecord.setAdapter(customAdapter);
        recyclerViewWordRecord.setLayoutManager(new LinearLayoutManager(ActivityWordRecord.this));
    }

}