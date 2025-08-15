package com.example.englishapp;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ActivityWord extends AppCompatActivity {
    private MySQLiteOpenHelper myDB;
    private RecyclerView recyclerView;
    private Speaker speaker;
    Map<String, String> filters;
    Map<String, ArrayList<String>> dataMap;
    private Spinner spinnerFirstChar, spinnerLevel;
    private String level = "1", first_char = "a";
    private String[] chars = {"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k",
            "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"};
    private String[] word_level = {"level1", "level2", "level3", "level4", "level5", "level6"};
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_word);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initViews();

        initTools();

        getWordData();

        setRecyclerView();

        setSpinner();

        setListener();
    }

    @Override
    protected void onDestroy() {
        if (speaker != null) {
            speaker.shutdown(); // 活動結束才 shutdown
        }
        super.onDestroy();
    }

    private void initViews(){
        recyclerView = findViewById(R.id.recyclerView);
        spinnerFirstChar = findViewById(R.id.spinnerFirstChar);

        spinnerLevel = findViewById(R.id.spinner);
    }

    private void initTools(){
        myDB = new MySQLiteOpenHelper(ActivityWord.this);
        speaker = new Speaker(ActivityWord.this);
        filters = new HashMap<>();
    }

    private void setSpinner(){
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(ActivityWord.this,
                R.layout.spinner_item, chars);
        spinnerFirstChar.setAdapter(adapter);

        ArrayAdapter<String> adapter2 = new ArrayAdapter<String>(ActivityWord.this,
                R.layout.spinner_item, word_level);
        spinnerLevel.setAdapter(adapter2);
    }

    private void setListener(){
        spinnerFirstChar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                first_char = chars[position];
                getWordData();
                setRecyclerView();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        spinnerLevel.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                level = String.valueOf(position + 1);
                getWordData();
                setRecyclerView();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

//    private void getIntentData(){
//        for(String key : new String[]{"level", "first_char", "is_favorite"}){
//            if(getIntent().hasExtra(key)) filters.put(key, getIntent().getStringExtra(key));
//        }
//    }

    private void getWordData(){
        filters.put("level", level);
        filters.put("first_char", first_char);
        dataMap = myDB.getFilteredData(filters);
    }

    private void setRecyclerView(){
        CustomAdapter customAdapter = new CustomAdapter(
                ActivityWord.this,
                dataMap.get("english_word"),
                dataMap.get("chinese_text"),
                dataMap.get("part_of_speech"),
                dataMap.get("is_favorite"),
                speaker,
                null,
                "word"
        );
        recyclerView.setAdapter(customAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(ActivityWord.this));
    }
}