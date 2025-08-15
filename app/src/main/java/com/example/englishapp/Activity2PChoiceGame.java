package com.example.englishapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.TextViewCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.GenericTypeIndicator;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Activity2PChoiceGame extends AppCompatActivity {

    private Button[] buttonOptions;
    private TextView textViewTitle, textViewScoreP1, textViewScoreP2, textViewTime, textViewProgress;
    private int numOfQuestions, time;
    private String roomCode, player, host, mode;

    private FirebaseDatabase database;
    private DatabaseReference roomRef;
    private final Map<String, ArrayList<String>> questions = new HashMap<>();
    private Speaker speaker;
    private Button buttonWordRecord;
    private ChoiceGame multipleChoiceTest;
    private TimerHelper timerHelper;
    private View scoreBarP1, scoreBarP2;
    private int barMaxHeight, avatarId;
    private String username;
    ImageView imageViewAvatarP1;
    TextView textViewUsernameP1;
    ImageView imageViewAvatarP2;
    TextView textViewUsernameP2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_2p_choice_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getPreferenceData();

        initViews();

        initTools();

        setViews();

        getFirebaseData(() -> {
            startTest();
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
        multipleChoiceTest.cleanupListeners();
        timerHelper.stop();
    }

    private void initViews() {
        buttonOptions = new Button[]{
                findViewById(R.id.buttonOption1_2),
                findViewById(R.id.buttonOption2_2),
                findViewById(R.id.buttonOption3_2),
                findViewById(R.id.buttonOption4_2)
        };
        textViewTitle = findViewById(R.id.textViewTitle2);
        textViewScoreP1 = findViewById(R.id.textViewScoreP1);
        textViewScoreP2 = findViewById(R.id.textViewScoreP2);
        scoreBarP1 = findViewById(R.id.barP1);
        scoreBarP2 = findViewById(R.id.barP2);
        buttonWordRecord = findViewById(R.id.buttonWordRecord2);
        textViewTime = findViewById(R.id.textViewTime);
        textViewProgress = findViewById(R.id.textViewProgress2);

        imageViewAvatarP1 = findViewById(R.id.imageViewAvatarP1);
        textViewUsernameP1 = findViewById(R.id.textViewUsernameP1);
        imageViewAvatarP2 = findViewById(R.id.imageViewAvatarP2);
        textViewUsernameP2 = findViewById(R.id.textViewUsernameP2);

        for(int i = 0; i < buttonOptions.length; i++) {
//            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
//                    buttonOptions[i],
//                    16,    // 最小文字大小（sp）
//                    24,    // 最大文字大小（sp）
//                    1,     // 變動步長（sp）
//                    TypedValue.COMPLEX_UNIT_SP
//            );
            AutoSizeHelper.autoSize(buttonOptions[i], 16, 24);
        }
    }
    private void setViews(){
        imageViewAvatarP1.setImageResource(avatarId);
        textViewUsernameP1.setText(username);


        String opponent = player.equals("player1") ? "player2" : "player1";
        roomRef.child(opponent).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.child("id").exists()) {
                    String opponentID = snapshot.child("id").getValue(String.class);
                    String opponent_avatarName = snapshot.child("avatar_name").getValue(String.class);

                    textViewUsernameP2.setText(opponentID);

                    int resId = getResources().getIdentifier(opponent_avatarName, "drawable", getPackageName());
                    imageViewAvatarP2.setImageResource(resId);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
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
        Log.d("room_code", roomCode);

        sharedPreferences = getSharedPreferences("user_data", MODE_PRIVATE);
        username = sharedPreferences.getString("username", "user000");
        avatarId = sharedPreferences.getInt("avatar_id", R.drawable.avatar1);
    }

    private void initTools() {
        speaker = new Speaker(Activity2PChoiceGame.this);
        database = FirebaseDatabase.getInstance();
        roomRef = database.getReference("rooms").child(roomCode);
        timerHelper = new TimerHelper(textViewTime);



    }

    private void getFirebaseData(Runnable onComplete){
//        View optionLayout = findViewById(R.id.optionsLayout);
//        optionLayout.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
//            int height = optionLayout.getHeight();
//            barMaxHeight = height;
//        });
        roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                numOfQuestions = snapshot.child("game/total_questions").getValue(Integer.class);
                time = snapshot.child("game/countdown").getValue(Integer.class);
                host = snapshot.child("sHost").getValue(String.class);
                if(host == null) {
                    Log.d("錯誤", "host is null");
                }

                mode = snapshot.child("game/sMode").getValue(String.class);
                GenericTypeIndicator<ArrayList<String>> t = new GenericTypeIndicator<ArrayList<String>>() {};

                for (int i = 0; i < 4; i++) {
                    questions.put("option" + i, snapshot.child("game/questions").child("option" + i).getValue(t));
                }
                questions.put("title", snapshot.child("game/questions/title").getValue(t));
                questions.put("answer", snapshot.child("game/questions/answer").getValue(t));
                questions.put("answerID", snapshot.child("game/questions/answerID").getValue(t));
                if(onComplete != null) onComplete.run();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "載入題目失敗: " + error.getMessage());
            }
        });
    }

    private void startTest() {
        Log.d("456789123", String.valueOf(barMaxHeight));
        textViewTime.setText(String.valueOf(time));
        multipleChoiceTest = new ChoiceGame(
                Activity2PChoiceGame.this,
                numOfQuestions,
                buttonOptions,
                textViewTitle,
                textViewProgress,
                textViewScoreP1,
                textViewScoreP2,
                buttonWordRecord,
                questions,
                player,
                host,
                roomRef,
                speaker,
                timerHelper,
                mode,
                time,
                scoreBarP1,
                scoreBarP2,
                798
        );

        new Handler(Looper.getMainLooper()).postDelayed(multipleChoiceTest::run, 150);
    }
}
