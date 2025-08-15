package com.example.englishapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.TextViewCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Random;

public class MainActivity extends AppCompatActivity {
    private Button buttonWord, buttonFavorites, buttonSinglePlayer, buttonMultiPlayer, buttonSettings;
    LinearLayout layout;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();

        setViews();

        setListeners();

        uploadPreferenceData();
    }
    private void initViews(){
        buttonWord = findViewById(R.id.buttonWord);
        buttonFavorites = findViewById(R.id.buttonFavorites);
        buttonSinglePlayer = findViewById(R.id.buttonSinglePlayer);
        buttonMultiPlayer = findViewById(R.id.buttonMultiPlayer);
        buttonSettings = findViewById(R.id.buttonSettings);
        layout = findViewById(R.id.main);
    }

    private void setViews(){

        layout.setBackgroundColor(Color.parseColor("#F5F5F5"));

        layout.setBackgroundResource(R.drawable.background_image);
    }

    private void setListeners(){
        buttonWord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ActivityWord.class));
            }
        });
        buttonFavorites.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ActivityFavorite.class));
            }
        });
        buttonSinglePlayer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ActivityGameSetup.class));
            }
        });

        buttonMultiPlayer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                View dialogView = LayoutInflater.from(MainActivity.this).inflate(R.layout.dialog_room_code, null);
                EditText editTextRoomCode = dialogView.findViewById(R.id.editTextRoomCode);
                Button buttonCreate = dialogView.findViewById(R.id.buttonCreate);
                Button buttonJoin = dialogView.findViewById(R.id.buttonJoin);

                AutoSizeHelper.autoSize(buttonCreate, 12, 18);
                AutoSizeHelper.autoSize(buttonJoin, 12, 18);

                AlertDialog dialog = new AlertDialog.Builder(MainActivity.this)
                        .setView(dialogView)
                        .setCancelable(true)
                        .create();
                buttonCreate.setOnClickListener(view -> {
                    String roomCode = editTextRoomCode.getText().toString().trim();
                    if (roomCode.isEmpty()) {
                        showToast("請輸入房間代碼");
                        return;
                    }else if(roomCode.length() > 4){
                        showToast("代碼長度不能大於4");
                        return;
                    }
                    FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
                    DatabaseReference roomRef = firebaseDatabase.getReference("rooms").child(roomCode);
                    roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                showToast("房間已存在");
                            } else {
                                Intent intent = new Intent(MainActivity.this, ActivityRoom.class);
                                intent.putExtra("room_code", roomCode)
                                        .putExtra("sPlayer", "player1");
                                startActivity(intent);
                                dialog.dismiss();
                            }
                        }
                        @Override public void onCancelled(@NonNull DatabaseError error) {
                            showToast("錯誤：" + error.getMessage());
                            Log.e("FIREBASE_ERROR", "onCancelled: " + error.getMessage());
                        }
                    });
                });

                buttonJoin.setOnClickListener(view -> {
                    String roomCode = editTextRoomCode.getText().toString().trim();
                    if (roomCode.isEmpty()) {
                        showToast("請輸入房間代碼");
                        return;
                    }

                    DatabaseReference roomRef = FirebaseDatabase.getInstance().getReference("rooms").child(roomCode);
                    roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (!snapshot.exists()) {
                                showToast("房間不存在");
                                return;
                            }

                            String sStatus_P1 = snapshot.child("player1/status").getValue(String.class);
                            String sStatus_P2 = snapshot.child("player2/status").getValue(String.class);
                            if(sStatus_P1 == null) sStatus_P1 = "no_player";
                            if(sStatus_P2 == null) sStatus_P2 = "no_player";
                            String host = snapshot.child("sHost").getValue(String.class);

                            String key = sStatus_P1 + ":" + sStatus_P2;
                            switch (key){
                                case "in_room:no_player":
                                case "no_player:in_room":
                                    Intent intent = new Intent(MainActivity.this, ActivityRoom.class);
                                    intent.putExtra("room_code", roomCode)
                                            .putExtra("sPlayer", "player1".equals(host) ? "player2" : "player1")
                                            .putExtra("sHost", host);
                                    showToast("房間存在，可加入！");
                                    startActivity(intent);
                                    dialog.dismiss();
                                    break;
                                case "out_room:in_room":
                                case "in_room:out_room":
                                case "in_room:in_room": showToast("人數已滿"); break;
                                case "in_game:in_game": showToast("遊戲進行中，請稍後"); break;
                                case "out_room:no_player":
                                case "no_player:out_room": showToast("請房主回到房間才能加入"); break;
                                case "in_game:no_player":
                                case "no_player:in_game": showToast("請房主結束遊戲並回到房間"); break;
                                default:
                                    Log.d("DEBUG", "Unknown p1_status: " + sStatus_P1);
                                    Log.d("DEBUG", "Unknown p2_status: " + sStatus_P2);
                                    break;
                            }
                        }

                        @Override public void onCancelled(@NonNull DatabaseError error) {
                            Log.e("Firebase", "資料庫錯誤：" + error.getMessage());
                        }
                    });
                });

                dialog.show();
            }
        });

        buttonSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ActivitySettings.class));
            }
        });
    }

    private void showToast(String message) {
        Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
    }

    private void uploadPreferenceData(){
        SharedPreferences sharePrefer;
        sharePrefer = getSharedPreferences("user_data", MODE_PRIVATE);
        if(!sharePrefer.contains("avatar_id") && !sharePrefer.contains("username")){
            sharePrefer.edit()
                    .putInt("avatar_id", R.drawable.avatar1)
                    .putString("username", "User" + new Random().nextInt(1000))
                    .apply();
        }
    }
}