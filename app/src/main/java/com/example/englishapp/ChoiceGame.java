package com.example.englishapp;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class ChoiceGame {

    private final Button[] buttonOptions;
    private TextView textViewTitle, textViewScore;
    private TextView textViewOpponentScore, textViewProgress;
    private final Map<String, ArrayList<String>> mapQuestion;
    private final Button buttonWordRecord;
    private DatabaseReference roomRef;
    private String player, host;
    private final String mode;
    private final Speaker speaker;
    private final ArrayList<String> correctRecord = new ArrayList<>();;

    private int idxCorrect, curQuestion_Idx = 0, score = 0;
    private final int NumOfQuestion;

    private ValueEventListener statusListener, questionIndexListener, opponentScoreListener, opponentStatusListener;
    private final Handler handler = new Handler();
    private final Context context;
    private boolean isFirst = true;
    private TimerHelper timerHelper;
    private int time;
    private View scoreBarP1;
    private View scoreBarP2;
    private int barMaxHeight;

    public ChoiceGame(
            Context context,
            int NumOfQuestion,
            Button[] buttonOptions,
            TextView textViewTitle,
            TextView textViewProgress,
            TextView textViewScore,
            Button buttonWordRecord,
            Map<String, ArrayList<String>> mapQuestion,
            Speaker speaker,
            String mode,
            TimerHelper timerHelper,
            int time
    ) {
        this.context = context;
        this.NumOfQuestion = NumOfQuestion;
        this.buttonOptions = buttonOptions;
        this.textViewTitle = textViewTitle;
        this.textViewProgress = textViewProgress;
        this.textViewScore = textViewScore;
        this.buttonWordRecord = buttonWordRecord;
        this.mapQuestion = mapQuestion;
        this.speaker = speaker;
        this.mode = mode;
        this.timerHelper = timerHelper;
        this.time = time;
    }

    public ChoiceGame(
            Context context,
            int NumOfQuestion,
            Button[] buttonOptions,
            TextView textViewTitle,
            TextView textViewProgress,
            TextView textViewScore,
            TextView textViewOpponentScore,
            Button buttonWordRecord,
            Map<String, ArrayList<String>> mapQuestion,
            String player,
            String host,
            DatabaseReference roomRef,
            Speaker speaker,
            TimerHelper timerHelper,
            String mode,
            int time,
            View scoreBarP1,
            View scoreBarP2,
            int barMaxHeight
    ) {
        this(
                context,
                NumOfQuestion,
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
        this.textViewOpponentScore = textViewOpponentScore;
        this.player = player;
        this.host = host;
        this.roomRef = roomRef;
        this.scoreBarP1 = scoreBarP1;
        this.scoreBarP2 = scoreBarP2;
        this.barMaxHeight = barMaxHeight;
    }


    public static Map<String, ArrayList<String>> CreateQuestion(int NumOfQuestion, MySQLiteOpenHelper mySQL_Helper, Map<String, String> filters, String mode) {
        Map<String, ArrayList<String>> mapQuestion = new HashMap<>();
        for (String key : new String[]{"title", "option0", "option1", "option2", "option3", "answer", "answerID"}) {
            mapQuestion.put(key, new ArrayList<>());
        }


        Random random = new Random();
        for (int i = 0; i < NumOfQuestion; i++) {
            int answerIndex = random.nextInt(4);
            Map<String, ArrayList<String>> optionsMap = mySQL_Helper.getRandomData(filters, 4);

            if(optionsMap == null) return null;

            mapQuestion.get("title").add(optionsMap.get("中選英".equals(mode) ? "chinese_text" : "english_word").get(answerIndex));
            mapQuestion.get("answer").add(String.valueOf(answerIndex));
            mapQuestion.get("answerID").add(optionsMap.get("_id").get(answerIndex));


            for (int j = 0; j < 4; j++) {
                mapQuestion.get("option" + j).add(optionsMap.get("中選英".equals(mode) ? "english_word" : "chinese_text").get(j));
            }
        }
        return mapQuestion;
    }

    private void animateScoreBar(View barView, int score, int maxScore, int barContainerHeight) {
        int targetHeight = (int) ((float) score / maxScore * barContainerHeight);

        ValueAnimator animator = ValueAnimator.ofInt(barView.getHeight(), targetHeight);
        animator.setDuration(300); // 動畫時間
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            ViewGroup.LayoutParams params = barView.getLayoutParams();
            params.height = (int) animation.getAnimatedValue();
            barView.setLayoutParams(params);
        });
        animator.start();
    }

    private void vibratePhone(long ms) {
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(ms);
        }
    }


    public void run() {
        buttonWordRecord.setVisibility(Button.INVISIBLE);
        buttonWordRecord.setEnabled(false);


        if(timerHelper != null && player != null) {
            timerHelper.setOnCountdownFinishListener(() -> {
                new Handler(Looper.getMainLooper()).post(() -> {
//                    if(player.equals(host)) {
//                        roomRef.child("game/player_status/" + ("player1".equals(player) ? "p1" : "p2") + "_status").setValue("ready");
//                        roomRef.child("game/player_status/" + ("player2".equals(player) ? "p1" : "p2") + "_status").setValue("ready");
//                    }
                    for(Button button : buttonOptions) button.setEnabled(false);
                    if(player.equals(host)) {
                        roomRef.child("game/player_status/" + ("player1".equals(player) ? "p1" : "p2") + "_status").setValue("ready");
                        roomRef.child("game/player_status/" + ("player2".equals(player) ? "p1" : "p2") + "_status").setValue("ready");
                    }
                    if(correctRecord.size() <= curQuestion_Idx) {
//                        roomRef.child("game/player_status/" + ("player1".equals(player) ? "p1" : "p2") + "_status").setValue("ready");

                        correctRecord.add("0");
                        buttonOptions[idxCorrect].setBackgroundResource(R.drawable.button_outline_wrong);

                        vibratePhone(400);

                        MediaPlayer mediaPlayer = MediaPlayer.create(context, R.raw.wrong);
                        mediaPlayer.start();
                    }
                });
            });
        }else {
            timerHelper.setOnCountdownFinishListener(() -> {
                new Handler(Looper.getMainLooper()).post(() -> {
                    for(Button button : buttonOptions) button.setEnabled(false);
                    if(correctRecord.size() <= curQuestion_Idx) {

                        correctRecord.add("0");
                        buttonOptions[idxCorrect].setBackgroundResource(R.drawable.button_outline_wrong);

                        vibratePhone(400);

                        MediaPlayer mediaPlayer = MediaPlayer.create(context, R.raw.wrong);
                        mediaPlayer.start();

                        handler.postDelayed(() -> {
                            curQuestion_Idx++;
                            updateOptions();
                        }, 500);
                    }
                });
            });
        }

        updateOptions();

        if (player != null) setRealtimeListeners();
        setOtherListener();

        for (int i = 0; i < buttonOptions.length; i++) {
            int index = i;
            buttonOptions[i].setOnClickListener(v -> handleAnswerSelected(index));
        }
    }

    private void handleAnswerSelected(int idxSelect)
    {
        disableAllOption();
        if(idxSelect == idxCorrect)
        {
            buttonOptions[idxSelect].setBackgroundResource(R.drawable.button_outline_correct);
            correctRecord.add("1");

            vibratePhone(200);

            MediaPlayer mediaPlayer = MediaPlayer.create(context, R.raw.correct);
            mediaPlayer.start();

            if(timerHelper != null) score += timerHelper.getSec() / 10 * 70 + 30;
            else score += 1;
        }else
        {
            buttonOptions[idxSelect].setBackgroundResource(R.drawable.button_outline_wrong);
            buttonOptions[idxCorrect].setBackgroundResource(R.drawable.button_outline_correct);

            correctRecord.add("0");

            vibratePhone(400);

            MediaPlayer mediaPlayer = MediaPlayer.create(context, R.raw.wrong);
            mediaPlayer.start();
        }
        if(roomRef == null) {
            textViewScore.setText("分數：" + score);
        }
        else {
            textViewScore.setText(String.valueOf(score));
            animateScoreBar(scoreBarP1, score, NumOfQuestion * 100, barMaxHeight);
        }


        if (player != null)    roomRef.child(player).child("score").setValue(score);

        handler.postDelayed(() -> {
            if (player != null) {
                roomRef.child("game/player_status/" + ("player1".equals(player) ? "p1" : "p2") + "_status").setValue("ready");
            } else {
                curQuestion_Idx++;
                updateOptions();
            }
        }, 500);
    }

    private void setRealtimeListeners() {
        statusListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                String p1Status = snapshot.child("p1_status").getValue(String.class);
                String p2Status = snapshot.child("p2_status").getValue(String.class);
                Log.d("p1_status", p1Status);
                Log.d("p2_status", p2Status);
                if ("ready".equals(p1Status) && "ready".equals(p2Status)) {
                    roomRef.child("game/player_status/p1_status").setValue("waiting");
                    roomRef.child("game/player_status/p2_status").setValue("waiting");
                    roomRef.child("game/current_question_index").setValue(curQuestion_Idx + 1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };


        questionIndexListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                curQuestion_Idx = snapshot.getValue(Integer.class);
                updateOptions();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        String opponent = player.equals("player1") ? "player2" : "player1";
        opponentScoreListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer score = snapshot.getValue(Integer.class);
                if (score != null) {
                    textViewOpponentScore.setText(String.valueOf(score));
                    animateScoreBar(scoreBarP2, score, NumOfQuestion * 100, barMaxHeight);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "分數監聽失敗: " + error.getMessage());
            }
        };

        opponentStatusListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String sStatus_opponent = snapshot.getValue(String.class);
                if (isFirst) {
                    isFirst = false;
                    return;
                }
                if("in_room".equals(sStatus_opponent)) {
                    Toast.makeText(context, "對手返回房間，放棄比賽", Toast.LENGTH_SHORT).show();
                }else if("out_game".equals(sStatus_opponent)){
                    Toast.makeText(context, "對手離開遊戲", Toast.LENGTH_SHORT).show();
                }else if("no_player".equals(sStatus_opponent)){
                    Toast.makeText(context, "對手離開房間", Toast.LENGTH_SHORT).show();
                }else if("in_game".equals(sStatus_opponent)){
                    Toast.makeText(context, "對手回到遊戲了", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        roomRef.child(opponent + "/score").addValueEventListener(opponentScoreListener);
        roomRef.child(opponent + "/status").addValueEventListener(opponentStatusListener);

        if (player.equals(host)) {
            roomRef.child("game/player_status").addValueEventListener(statusListener);
        }
        roomRef.child("game/current_question_index").addValueEventListener(questionIndexListener);
    }

    private void setOtherListener(){
        buttonWordRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, ActivityWordRecord.class)
                        .putExtra("answerID", mapQuestion.get("answerID"))
                        .putExtra("correct_record", correctRecord);
                context.startActivity(intent);
            }
        });
        if(!"中選英".equals(mode)) {
            textViewTitle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    speaker.speak(mapQuestion.get("title").get(curQuestion_Idx));

                }
            });
        }
    }

    private void updateOptions() {
        if (curQuestion_Idx >= NumOfQuestion) {
//            textViewTitle.setText("測驗完成！分數：" + score);

            for (Button option : buttonOptions) option.setEnabled(false);

            if(roomRef != null) cleanupListeners();
            if (speaker != null) speaker.shutdown();
            if(timerHelper != null) timerHelper.stop();

            buttonWordRecord.setVisibility(Button.VISIBLE);
            buttonWordRecord.setEnabled(true);
            return;
        }
        textViewProgress.setText("第 " + (curQuestion_Idx + 1) + " / " +  + NumOfQuestion + " 題");

        idxCorrect = Integer.parseInt(mapQuestion.get("answer").get(curQuestion_Idx));
        if("聽力練習".equals(mode)) {
            textViewTitle.setText("🔊");
        }else{
            textViewTitle.setText(mapQuestion.get("title").get(curQuestion_Idx));
        }

        for (int i = 0; i < 4; i++) {
            buttonOptions[i].setText(mapQuestion.get("option" + i).get(curQuestion_Idx));
            buttonOptions[i].setBackgroundResource(R.drawable.button_outline);
            buttonOptions[i].setEnabled(true);
        }
        if(!"中選英".equals(mode)) {
            speaker.speak(mapQuestion.get("title").get(curQuestion_Idx));
        }
        delayAllOption(100);
        if(timerHelper != null & time != 99) timerHelper.startCountdown(time);

    }

    private void disableAllOption() {
        for (Button buttonOption : buttonOptions) buttonOption.setEnabled(false);
    }

    private void ableAllOption() {
        for (Button buttonOption : buttonOptions) buttonOption.setEnabled(true);
    }

    private void delayAllOption(long ms){
        disableAllOption();
        handler.postDelayed(() -> {
            ableAllOption();
        }, ms);
    }

    public void cleanupListeners() {
        String opponent = player.equals("player1") ? "player2" : "player1";
        if (statusListener != null) roomRef.child("game/player_status").removeEventListener(statusListener);
        if (questionIndexListener != null) roomRef.child("game/current_question_index").removeEventListener(questionIndexListener);
        if(opponentScoreListener != null) roomRef.child(opponent + "/score").removeEventListener(opponentScoreListener);
        if(opponentStatusListener != null) roomRef.child(opponent + "/status").removeEventListener(opponentStatusListener);
    }

    public Map<String, ArrayList<String>> getQuestion() {
        return mapQuestion;
    }
}
