package com.example.englishapp;

import android.os.Bundle;

import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.gridlayout.widget.GridLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Activity1PCardGame extends AppCompatActivity {
    private GridLayout gridLayout;
    private TextView textViewScore, textViewTime;
    private MySQLiteOpenHelper myDB;
    private int numOfQuestions;
    private Map<String, String> filters;
    private Button buttonWordRecord;
    private CardGame cardGame;
    private Map<String, ArrayList<String>> mapQuestion;
    private TimerHelper timerHelper;
    private int time;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_1p_card_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        initTools();

        getIntentData();

        initViews();

        startGame();
    }


    private void initViews(){
        gridLayout = findViewById(R.id.gridLayout);
        textViewScore = findViewById(R.id.textViewScore2);
        buttonWordRecord = findViewById(R.id.buttonWordRecord4);
//        textViewTime = findViewById(R.id.textViewTime4);
//        textViewTime.setText(String.valueOf(time));

//        timerHelper = new TimerHelper(textViewTime);
    }

    private void initTools(){
        myDB = new MySQLiteOpenHelper(Activity1PCardGame.this);
    }
    private void getIntentData(){
        numOfQuestions = getIntent().getIntExtra("total_questions", 1);
        time = getIntent().getIntExtra("time", 99);
        filters = new HashMap<>();
        for (String column : new String[]{"first_char","level", "is_favorite"}) {
            if (getIntent().hasExtra(column)) {
                filters.put(column, getIntent().getStringExtra(column));
            }
        }
    }

    private void startGame(){
        mapQuestion = CardGame.createQuestion(numOfQuestions, myDB, filters);
        cardGame = new CardGame(
                Activity1PCardGame.this,
                numOfQuestions,
                gridLayout,
                textViewScore,
                buttonWordRecord,
                mapQuestion,
                timerHelper,
                time
        );
        cardGame.run();
    }
}