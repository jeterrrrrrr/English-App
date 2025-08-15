package com.example.englishapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Activity1PChoiceGame extends AppCompatActivity {
    private Speaker speaker;
    private Button[] buttonOptions;
    private int time;
    private TextView  textViewTitle, textViewScore, textViewProgress, textViewTime;
    private MySQLiteOpenHelper mySQL_Helper;
    private Map<String, String> filters;
    private ChoiceGame multipleChoiceTest;
    private Button buttonWordRecord;
    private Map<String, ArrayList<String>> mapQuestion;
    private String mode;
    private int numOfQuestions;
    private TimerHelper timerHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_1p_choice_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initViews();

        initTools();

        getIntentData();

        startTest();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timerHelper.stop();
    }
    private void initViews() {
        buttonOptions = new Button[4];
        buttonOptions[0] = findViewById(R.id.buttonOption1);
        buttonOptions[1] = findViewById(R.id.buttonOption2);
        buttonOptions[2] = findViewById(R.id.buttonOption3);
        buttonOptions[3] = findViewById(R.id.buttonOption4);
        textViewTitle = findViewById(R.id.textViewTitle);
        textViewScore = findViewById(R.id.textViewScore);
        buttonWordRecord = findViewById(R.id.buttonWordRecord);
        textViewProgress = findViewById(R.id.textViewProgress);
        textViewTime = findViewById(R.id.textViewTime3);

        textViewTime.setText(String.valueOf(time));
        timerHelper = new TimerHelper(textViewTime);

        for(int i = 0; i < buttonOptions.length; i++) {

            AutoSizeHelper.autoSize(buttonOptions[i], 16, 24);
        }
    }

    private void initTools() {
        mySQL_Helper = new MySQLiteOpenHelper(Activity1PChoiceGame.this);
        speaker = new Speaker(Activity1PChoiceGame.this);
        filters = new HashMap<>();
    }

    private void getIntentData(){
        numOfQuestions = getIntent().getIntExtra("total_questions", 1);
        mode = getIntent().getStringExtra("mode");
        time = getIntent().getIntExtra("time", 99);
        for (String column : new String[]{"first_char","level", "is_favorite"}) {
            if (getIntent().hasExtra(column)) {
                filters.put(column, getIntent().getStringExtra(column));
            }
        }
    }

    private void startTest(){
        try {
            mapQuestion = ChoiceGame.CreateQuestion(numOfQuestions, mySQL_Helper, filters, mode);

            if(mapQuestion == null){
                Toast.makeText(Activity1PChoiceGame.this, "至少要4個單字", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            multipleChoiceTest = new ChoiceGame(
                    Activity1PChoiceGame.this,
                    numOfQuestions,
                    buttonOptions,
                    textViewTitle,
                    textViewProgress,
                    textViewScore,
                    buttonWordRecord,
                    mapQuestion,
                    speaker,
                    mode,
                    timerHelper,
                    time
            );
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                multipleChoiceTest.run();
            }, 150);
        } catch (NumberFormatException | NullPointerException e) {
            e.printStackTrace();
        }
    }
}