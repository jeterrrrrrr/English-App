package com.example.englishapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Map;

public class ActivityFavorite extends AppCompatActivity {
    RecyclerView recyclerViewFavorite;
    Map<String, ArrayList<String>> dataMap;
    private MySQLiteOpenHelper myDB;
    private Speaker speaker;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorite);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();

        initTools();

        getWordData();

        setRecyclerView();
    }
    private void initViews(){
        recyclerViewFavorite = findViewById(R.id.recyclerViewFavorite);
    }
    private void initTools(){
        myDB = new MySQLiteOpenHelper(ActivityFavorite.this);
        speaker = new Speaker(ActivityFavorite.this);

    }

    private void getWordData(){
        dataMap = myDB.getFilteredData(
                Map.of("is_favorite", "1")
        );
        if(dataMap.get("english_word").isEmpty()){
            Toast.makeText(this, "還沒有收藏的單字", Toast.LENGTH_SHORT).show();
            finish();
        }
        Log.d("FavoriteCheck", "dataMap size = " + dataMap.size());
    }

    private void setRecyclerView(){
        CustomAdapter customAdapter = new CustomAdapter(
                ActivityFavorite.this,
                dataMap.get("english_word"),
                dataMap.get("chinese_text"),
                dataMap.get("part_of_speech"),
                dataMap.get("is_favorite"),
                speaker,
                null,
                "word"
        );
        recyclerViewFavorite.setAdapter(customAdapter);
        recyclerViewFavorite.setLayoutManager(new LinearLayoutManager(ActivityFavorite.this));
    }
}