package com.example.englishapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import com.bumptech.glide.Glide;

import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ActivityRoom extends AppCompatActivity {

    private String sRoomCode, sPlayID, sPlayer, sMode, sGame, sLevel, sFirstChar;
    private int numOfQuestion;
    private Map<String, String> mapFilter;
    private TextView textViewUsernameP1, textViewUsernameP2, textViewRoomCode;
    private ImageView imageViewCrownP1, imageViewCrownP2;
    private Button btnStartBattle;
    private FirebaseDatabase dbFirebase;
    private DatabaseReference roomRef;
    private ValueEventListener listener;
    private SharedPreferences sharePrefer;
    private boolean isSwitchingActivity = false;
    private Spinner spiLevel, spiFirstChar, spiGame, spiMode, spiTimeMode;
    private EditText txtNumOfQuestion;
    private static final int REQUEST_CODE_PICK_IMAGE = 1001;
    private final String[] arrLevel = {"level1", "level2", "level3", "level4", "level5", "level6", "all"};
    private String[] arrLetter = {"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k",
            "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z", "all"};
    private final String[] arrGame = {"選擇題", "卡牌遊戲"};
    private final String[] arrGameMode = {"英選中", "中選英", "聽力練習"};
    private final String[] arrTimeMode = {"5秒", "10秒", "不限時"};
    private int time, avatarId;
    private ImageView imageViewAvatarP1, imageViewAvatarP2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_room);

        initViews();

    }

    @Override
    protected void onStart() {
        super.onStart();
        uploadGameData(() -> {
            loadGameData();
            roomRef.child(sPlayer + "/status").setValue("in_room");
            setViews();
            setSpinners();
            setSpinnerListeners();
            setRealtimeListeners();
            enableHostControls();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        isSwitchingActivity = false;
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (listener != null) roomRef.removeEventListener(listener);

        if (!isSwitchingActivity) {
            roomRef.child(sPlayer + "/status").setValue("out_room");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        roomRef.child(sPlayer + "/status").setValue("no_player");
        deletePreference();
        updateStatusLeave();
    }

    private void initViews() {
        textViewUsernameP1 = findViewById(R.id.textViewUsernameP1_room);
        textViewUsernameP2 = findViewById(R.id.textViewUsernameP2_room);
        textViewRoomCode = findViewById(R.id.textViewRoomCode);
        btnStartBattle = findViewById(R.id.buttonStartBattle);
        spiLevel = findViewById(R.id.spinnerLevel);
        spiFirstChar = findViewById(R.id.spinnerFirstChar2);
        spiGame = findViewById(R.id.spinnerGame2);
        spiMode = findViewById(R.id.spinnerMode2);
        spiTimeMode = findViewById(R.id.spinnerTime);
        txtNumOfQuestion = findViewById(R.id.editTextNumber);
        imageViewAvatarP1 = findViewById(R.id.imageViewAvatarP1_room);
        imageViewAvatarP2 = findViewById(R.id.imageViewAvatarP2_room);
        imageViewCrownP1 = findViewById(R.id.imageViewCrownP1);
        imageViewCrownP2 = findViewById(R.id.imageViewCrownP2);
    }

    private void setViews() {
        ("player1".equals(sPlayer) ? textViewUsernameP1 : textViewUsernameP2).setText(sPlayID);
        textViewRoomCode.setText(sRoomCode);
//        btnStartBattle.setEnabled(true);
    }

    private void setSpinners(){
        spiLevel.setAdapter(AutoSizeHelper.getAutoSizeAdapter(ActivityRoom.this, R.layout.spinner_item, arrLevel));
        spiFirstChar.setAdapter(AutoSizeHelper.getAutoSizeAdapter(ActivityRoom.this, R.layout.spinner_item, arrLetter));
        spiGame.setAdapter(AutoSizeHelper.getAutoSizeAdapter(ActivityRoom.this, R.layout.spinner_item, arrGame));
        spiMode.setAdapter(AutoSizeHelper.getAutoSizeAdapter(ActivityRoom.this, R.layout.spinner_item, arrGameMode));
        spiTimeMode.setAdapter(AutoSizeHelper.getAutoSizeAdapter(ActivityRoom.this, R.layout.spinner_item, arrTimeMode));
    }

    private void setSpinnerListeners(){
        spiFirstChar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sFirstChar = arrLetter[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spiLevel.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sLevel = (position == 6) ? "all" : String.valueOf(position + 1);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spiGame.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sGame = arrGame[position];
                if("選擇題".equals(sGame)) spiMode.setEnabled(true);
                else if("卡牌遊戲".equals(sGame)) spiGame.setEnabled(false);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spiMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sMode = arrGameMode[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spiTimeMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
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
    }

    private void enableHostControls() {
        roomRef.child("sHost").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String host = snapshot.getValue(String.class);
                if (sPlayer.equals(host)) {
                    spiLevel.setEnabled(true);
                    spiFirstChar.setEnabled(true);
                    spiGame.setEnabled(true);
                    spiMode.setEnabled(true);
                    spiTimeMode.setEnabled(true);
                    txtNumOfQuestion.setEnabled(true);
                    btnStartBattle.setEnabled(true);
                } else {
                    spiLevel.setEnabled(false);
                    spiFirstChar.setEnabled(false);
                    spiGame.setEnabled(false);
                    spiMode.setEnabled(false);
                    spiTimeMode.setEnabled(false);
                    txtNumOfQuestion.setEnabled(false);
                    btnStartBattle.setEnabled(false);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void uploadGameData(Runnable onComplete) {
        Intent intent = getIntent();
        String tmpPlayer = intent.getStringExtra("sPlayer");
        String tmpCode = intent.getStringExtra("room_code");
        Log.d("sPlayer", tmpPlayer);
        dbFirebase = FirebaseDatabase.getInstance();
        roomRef = dbFirebase.getReference("rooms").child(tmpCode);
        sharePrefer = getSharedPreferences("game_data", MODE_PRIVATE);
        sharePrefer.edit()
                .putString("sPlayer", tmpPlayer)
                .putString("room_code", tmpCode)
                .apply();

        if(!intent.hasExtra("sHost")) roomRef.child("sHost").setValue("player1");
        if (onComplete != null) onComplete.run();
    }

    private void loadGameData() {
        sharePrefer = getSharedPreferences("game_data", MODE_PRIVATE);
        if (sharePrefer.contains("sPlayer") && sharePrefer.contains("room_code"))
        {
            sPlayer = sharePrefer.getString("sPlayer", "");
            sRoomCode = sharePrefer.getString("room_code", "");
            Log.d("SharedPreferences", "sPlayer: " + sPlayer  + "   room_code: " + sRoomCode);
        } else
        {
            Log.e("SharedPreferences", "sPlayer 或 room_code 不存在");
        }
        sharePrefer = getSharedPreferences("user_data", MODE_PRIVATE);
        sPlayID = sharePrefer.getString("username", "user000");


        avatarId = sharePrefer.getInt("avatar_id", R.drawable.avatar1);
        roomRef.child(sPlayer + "/id").setValue(sPlayID);

        ("player1".equals(sPlayer) ? imageViewAvatarP1 : imageViewAvatarP2).setImageResource(avatarId);
        roomRef.child(sPlayer + "/avatar_name").setValue(getResources().getResourceEntryName(avatarId));

//        SharedPreferences prefs = getSharedPreferences("user_data", MODE_PRIVATE);
//        String avatarUriString = prefs.getString("avatar_uri", null);
//        if (avatarUriString != null) {
//            // 自訂頭像
//            Uri avatarUri = Uri.parse(avatarUriString);
//            ("player1".equals(sPlayer) ? imageViewAvatarP1 : imageViewAvatarP2).setImageURI(avatarUri);
//            roomRef.child(sPlayer + "/avatar_name").setValue(avatarUriString);
//
//            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
//            intent.addCategory(Intent.CATEGORY_OPENABLE);
//            intent.setType("image/*");
//            startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE);
//
//        } else {
//            // 使用預設頭像
//            int avatarResId = prefs.getInt("avatar_id", R.drawable.avatar1);
//            ("player1".equals(sPlayer) ? imageViewAvatarP1 : imageViewAvatarP2).setImageResource(avatarResId);
//            roomRef.child(sPlayer + "/avatar_name").setValue(getResources().getResourceEntryName(avatarId));
//        }
    }

//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
//            Uri imageUri = data.getData();
//            if (imageUri != null) {
//                Glide.with(this)
//                        .load(imageUri)
//                        .circleCrop()
//                        .into(("player1".equals(sPlayer) ? imageViewAvatarP1 : imageViewAvatarP2));
//            }
//        }
//    }

    private void setRealtimeListeners() {
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String sStatus_P1 = snapshot.child("player1/status").getValue(String.class);
                String sStatus_P2 = snapshot.child("player2/status").getValue(String.class);
                String sHost = snapshot.child("sHost").getValue(String.class);


                if(sStatus_P1 == null) sStatus_P1 = "no_player";
                if(sStatus_P2 == null) sStatus_P2 = "no_player";


                String key = sStatus_P1 + ":" + sStatus_P2;
                switch (key){
                    case "in_room:no_player":
                    case "no_player:in_room":
                        ("player1".equals(sPlayer) ? textViewUsernameP2 : textViewUsernameP1).setText("");
                        ("player1".equals(sPlayer) ? imageViewAvatarP2 : imageViewAvatarP1).setVisibility(View.INVISIBLE);
                        if("no_player".equals(sStatus_P1)) sHost = "player2";
                        else sHost = "player1";
                        roomRef.child("sHost").setValue(sHost);

                        if("player1".equals(sHost)){
                            imageViewCrownP1.setVisibility(View.VISIBLE);
                            imageViewCrownP2.setVisibility(View.INVISIBLE);
                        }else{
                            imageViewCrownP1.setVisibility(View.INVISIBLE);
                            imageViewCrownP2.setVisibility(View.VISIBLE);
                        }

                        enableHostControls();
                        break;
                    case "in_room:in_room":
                        String opponent = sPlayer.equals("player1") ? "player2" : "player1";
                        String opponentID = snapshot.child(opponent + "/id").getValue(String.class);
                        String opponent_avatarName = snapshot.child(opponent + "/avatar_name").getValue(String.class);

                        if("player1".equals(sHost)){
                            imageViewCrownP1.setVisibility(View.VISIBLE);
                            imageViewCrownP2.setVisibility(View.INVISIBLE);
                        }else{
                            imageViewCrownP1.setVisibility(View.INVISIBLE);
                            imageViewCrownP2.setVisibility(View.VISIBLE);
                        }

                        ("player1".equals(opponent) ? textViewUsernameP1 : textViewUsernameP2).setText(opponentID);

//                        if(opponent_avatarName.contains("avatar")) {
//                            int resId = getResources().getIdentifier(opponent_avatarName, "drawable", getPackageName());
//
//                            ("player1".equals(opponent) ? imageViewAvatarP1 : imageViewAvatarP2).setVisibility(View.VISIBLE);
//                            ("player1".equals(opponent) ? imageViewAvatarP1 : imageViewAvatarP2).setImageResource(resId);
//                        }else{
//                            Glide.with(ActivityRoom.this)
//                                    .load(opponent_avatarName)
//                                    .into(("player1".equals(opponent) ? imageViewAvatarP1 : imageViewAvatarP2));
//                        }
                        int resId = getResources().getIdentifier(opponent_avatarName, "drawable", getPackageName());

                            ("player1".equals(opponent) ? imageViewAvatarP1 : imageViewAvatarP2).setVisibility(View.VISIBLE);
                            ("player1".equals(opponent) ? imageViewAvatarP1 : imageViewAvatarP2).setImageResource(resId);
                        if (sPlayer.equals(sHost)) btnStartBattle.setEnabled(true);
                        break;
                    case "in_game:in_game":
                        isSwitchingActivity = true;
                        sGame = snapshot.child("game/name").getValue(String.class);
                        startActivity(
                                new Intent(ActivityRoom.this,
                                        "選擇題".equals(sGame) ?
                                                Activity2PChoiceGame.class :
                                                Activity2PCardGame.class
                                ));
                        break;
                    default:
                        Log.d("DEBUG", "Unknown p1_status: " + sStatus_P1);
                        Log.d("DEBUG", "Unknown p2_status: " + sStatus_P2);
                        break;
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        roomRef.addValueEventListener(listener);

        btnStartBattle.setOnClickListener(v -> {
            if(initGame()) {
                roomRef.child("player1/status").setValue("in_game");
                roomRef.child("player2/status").setValue("in_game");
            }
        });
    }

    private Boolean initGame() {
        mapFilter = new HashMap<>();
        if(txtNumOfQuestion.getText().toString().isEmpty()){
            Toast.makeText(ActivityRoom.this, "請輸入題目數量", Toast.LENGTH_SHORT).show();
            return false;
        }
        numOfQuestion = Integer.valueOf(txtNumOfQuestion.getText().toString());
        if(sGame == null || sMode == null || sLevel == null ||
                sFirstChar == null || numOfQuestion <= 0 || time <= 0) {
            Toast.makeText(ActivityRoom.this, "資料有錯", Toast.LENGTH_SHORT).show();
            return false;
        }

        mapFilter.put("level", sLevel);
        mapFilter.put("first_char", sFirstChar);
        mapFilter.put("is_favorite", "all");

        roomRef.child("game/total_questions").setValue(numOfQuestion);
        roomRef.child("game/sMode").setValue(sMode);
        roomRef.child("game/countdown").setValue(time);
        roomRef.child("game/name").setValue(sGame);

        roomRef.child("player1/score").setValue(0);
        roomRef.child("player2/score").setValue(0);

        Map<String, ArrayList<String>> questions = new HashMap<>();
        if("選擇題".equals(sGame)) {
            questions = ChoiceGame.CreateQuestion(numOfQuestion, new MySQLiteOpenHelper(this), mapFilter, sMode);
        }else if("卡牌遊戲".equals(sGame)){
            questions = CardGame.createQuestion(numOfQuestion, new MySQLiteOpenHelper(this), mapFilter);
        }

        if(questions == null){
            Toast.makeText(ActivityRoom.this, "單字數量不夠", Toast.LENGTH_SHORT).show();
            return false;
        }

        roomRef.child("game/questions").setValue(questions)
                .addOnSuccessListener(aVoid -> Log.d("Firebase", "題目建立成功！"))
                .addOnFailureListener(e -> Log.e("Firebase", "題目建立失敗：" + e.getMessage()));

        roomRef.child("game/player_status/p1_status").setValue("waiting");
        roomRef.child("game/player_status/p2_status").setValue("waiting");
        if("選擇題".equals(sGame)) {
            roomRef.child("game/current_question_index").setValue(0);
        }else if("卡牌遊戲".equals(sGame)){
            roomRef.child("game/card_status/1st_card_idx").setValue(-1);
            roomRef.child("game/card_status/2st_card_idx").setValue(-1);
        }
        return true;
    }

    void deletePreference(){
        SharedPreferences sharePrefer = getSharedPreferences("Data", MODE_PRIVATE);
        sharePrefer.edit()
                .remove("sPlayer")
                .remove("room_code")
                .apply();
    }
    void updateStatusLeave(){
        roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String sStatus_P1 = snapshot.child("player1/status").getValue(String.class);
                String sStatus_P2 = snapshot.child("player2/status").getValue(String.class);
                if(sStatus_P1 == null) sStatus_P1 = "no_player";
                if(sStatus_P2 == null) sStatus_P2 = "no_player";

                if("no_player".equals(sStatus_P1) && "no_player".equals(sStatus_P2)) {
                    roomRef.removeValue();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
