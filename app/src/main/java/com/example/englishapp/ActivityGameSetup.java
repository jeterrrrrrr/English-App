package com.example.englishapp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.TextViewCompat;


public class ActivityGameSetup extends AppCompatActivity {

    private final String[] arrLevel = {"level1", "level2", "level3", "level4", "level5", "level6", "all"};
    private int time = 99;
    private final String[] arrLetter = {"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k",
                "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z", "all"};
    private final String[] arrGame = {"選擇題", "卡牌遊戲"};
    private final String[] arrGameMode = {"英選中", "中選英", "聽力練習"};
    private final String[] arrTimeMode = {"5秒", "10秒", "不限時"};

    private Spinner spiLevel, spiFirstChar, spiGame, spiMode, spiTime;
    private CheckBox chkFavorite;
    private Button btnStartTest;
    private EditText txtNumOfQuestion;

    private String sLevel = "1", firstChar = "a", sGame = arrGame[0], sGameMode = arrGameMode[0];
    private boolean bFavorite = false;
    private String sNumOfQuestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game_setup);

        setViews();
        setSpinners();
        setListeners();
    }

    private void setViews() {
        spiLevel = findViewById(R.id.spinnerTestLevel);
        spiFirstChar = findViewById(R.id.spinnerTestFirstChar);
        spiGame = findViewById(R.id.spinnerGame);
        spiMode = findViewById(R.id.spinnerMode);
        chkFavorite = findViewById(R.id.checkBoxTestFarvorite);
        btnStartTest = findViewById(R.id.buttonStartTest);
        txtNumOfQuestion = findViewById(R.id.editTextNumberSigned);
        spiTime = findViewById(R.id.spinnerTime2);
    }

    private void setSpinners() {

        spiLevel.setAdapter(AutoSizeHelper.getAutoSizeAdapter(this, R.layout.spinner_item, arrLevel));
        spiFirstChar.setAdapter(AutoSizeHelper.getAutoSizeAdapter(this, R.layout.spinner_item, arrLetter));
        spiGame.setAdapter(AutoSizeHelper.getAutoSizeAdapter(this, R.layout.spinner_item, arrGame));
        spiMode.setAdapter(AutoSizeHelper.getAutoSizeAdapter(this, R.layout.spinner_item, arrGameMode));
        spiTime.setAdapter(AutoSizeHelper.getAutoSizeAdapter(this, R.layout.spinner_item, arrTimeMode));

        spiLevel.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sLevel = (position == 6) ? "all" : String.valueOf(position + 1);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spiFirstChar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                firstChar = arrLetter[position];
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spiGame.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sGame = arrGame[position];
                if("選擇題".equals(sGame)) {
                    spiMode.setEnabled(true);
                    spiMode.setVisibility(View.VISIBLE);
                }else{
                    spiMode.setEnabled(false);
                    spiMode.setVisibility(View.INVISIBLE);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spiMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sGameMode = arrGameMode[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spiTime.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position){
                    case 0: time = 5; break;
                    case 1: time = 10; break;
                    case 2: time = 99; break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        chkFavorite.setOnCheckedChangeListener((buttonView, isChecked) -> bFavorite = isChecked);
    }

    private void setListeners() {
        btnStartTest.setOnClickListener(v -> {
            if (!validateTotalQuestions()) return;

            Intent intent = new Intent(this, sGame.equals(arrGame[0]) ? Activity1PChoiceGame.class : Activity1PCardGame.class);
            intent.putExtra("level", sLevel)
                    .putExtra("first_char", firstChar)
                    .putExtra("is_favorite", bFavorite ? "1" : "all")
                    .putExtra("total_questions", Integer.parseInt(sNumOfQuestion))
                    .putExtra("mode", sGameMode)
                    .putExtra("time", time);

            startActivity(intent);
        });
    }

    private boolean validateTotalQuestions() {
        sNumOfQuestion = txtNumOfQuestion.getText().toString();
        if (sNumOfQuestion.isEmpty()) {
            showToast("請輸入題目數量");
            return false;
        }
        if (Integer.parseInt(sNumOfQuestion) <= 0) {
            showToast("題目數量需大於 0");
            return false;
        }
        return true;
    }

    private void showToast(String message) {
        Toast.makeText(ActivityGameSetup.this, message, Toast.LENGTH_SHORT).show();
    }


}
