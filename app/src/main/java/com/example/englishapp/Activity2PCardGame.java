package com.example.englishapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import androidx.gridlayout.widget.GridLayout;

import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.GenericTypeIndicator;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Activity2PCardGame extends AppCompatActivity {
    private GridLayout gridLayout;
    private TextView textViewScore, textViewTurn, textViewOpponentScore, textViewTime;
    private Button buttonWordRecord;
    private int numOfQuestions, time;
    private String roomCode, player, host;
    private FirebaseDatabase database;
    private DatabaseReference roomRef;
    private Map<String, ArrayList<String>> mapQuestion = new HashMap<>();
    private CardGame cardGame;
    private TimerHelper timerHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_2p_card_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getPreferenceData();

        initViews();

        initTools();

        getFirebaseData(() -> {
            startGame();
        });
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        getPreferenceData();
        roomRef.child(player + "/status").setValue("in_game");
    }

    @Override
    protected void onPause() {
        super.onPause();
        roomRef.child(player + "/status").setValue("out_game");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cardGame.cleanupListeners();
        timerHelper.stop();
    }

    private void initViews(){
        gridLayout = findViewById(R.id.gridLayout2);
        textViewScore = findViewById(R.id.textViewScore3);
        textViewTurn = findViewById(R.id.textViewTurn);
        textViewOpponentScore = findViewById(R.id.textViewScoreP2_2);
        buttonWordRecord = findViewById(R.id.buttonWordRecord3);
        textViewTime = findViewById(R.id.textViewTime2);
    }

    private void getPreferenceData() {
        SharedPreferences sharedPreferences;
        sharedPreferences = getSharedPreferences("game_data", MODE_PRIVATE);
        if (sharedPreferences.contains("sPlayer") && sharedPreferences.contains("room_code")) {
            player = sharedPreferences.getString("sPlayer", "");
            roomCode = sharedPreferences.getString("room_code", "");
        } else {
            Log.e("SharedPreferences", "player 或 room_code 不存在");
        }
    }

    private void initTools(){
        database = FirebaseDatabase.getInstance();
        roomRef = database.getReference("rooms").child(roomCode);
        timerHelper = new TimerHelper(textViewTime);
    }

    private void getFirebaseData(Runnable onComplete){
        roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                numOfQuestions = snapshot.child("game/total_questions").getValue(Integer.class);
                time = snapshot.child("game/countdown").getValue(Integer.class);
                host = snapshot.child("sHost").getValue(String.class);
                GenericTypeIndicator<ArrayList<String>> t = new GenericTypeIndicator<ArrayList<String>>() {};

                mapQuestion.put("word", snapshot.child("game/questions").child("word").getValue(t));
                mapQuestion.put("matched_word", snapshot.child("game/questions").child("matched_word").getValue(t));
                mapQuestion.put("language", snapshot.child("game/questions").child("language").getValue(t));
                mapQuestion.put("answerID", snapshot.child("game/questions").child("answerID").getValue(t));
                if(onComplete != null) onComplete.run();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "載入題目失敗: " + error.getMessage());
            }
        });
    }

    private void startGame(){
        textViewTurn.setText("回合: " + host);
        cardGame = new CardGame(
                Activity2PCardGame.this,
                numOfQuestions,
                gridLayout,
                textViewScore,
                textViewOpponentScore,
                textViewTurn,
                buttonWordRecord,
                mapQuestion,
                player,
                host,
                roomRef,
                timerHelper,
                time
                );
        cardGame.run();
    }
}