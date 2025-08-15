package com.example.englishapp;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.widget.TextViewCompat;
import androidx.gridlayout.widget.GridLayout;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CardGame {
    private final GridLayout gridLayout;
    private final LayoutInflater inflater;
    private TextView textViewTurn, textViewOpponentScore;
    private final TextView textViewScore;
    private final Map<String, ArrayList<String>> mapQuestion;
    private final int numOfQuestions;
    private int score = 0, time;
    private List<Card> cardList;
    private Card firstCard = null, secondCard = null;
    private final Handler handler = new Handler();
    private DatabaseReference roomRef;
    private String sPlayer, sHost;
    private String turn;
    private ValueEventListener cardStatusListener, playerStatusListener, opponentScoreListener,  opponentStatusListener;
    private int idxFirstCard = -1, idxSecondCard = -1;
    private boolean isCorrect = false;
    private final Context context;
    private boolean isFirst = true;
    private final Button buttonWordRecord;
    private TimerHelper timerHelper;


    public CardGame(
            Context context,
            int numOfQuestions,
            GridLayout gridLayout,
            TextView textViewScore,
            Button buttonWordRecord,
            Map<String, ArrayList<String>> mapQuestion,
            TimerHelper timerHelper,
            int time
    ) {
        this.context = context;
        this.numOfQuestions = numOfQuestions;
        this.gridLayout = gridLayout;
        this.textViewScore = textViewScore;
        this.buttonWordRecord = buttonWordRecord;
        this.mapQuestion = mapQuestion;
        this.inflater = LayoutInflater.from(context);
        this.timerHelper = timerHelper;
        this.time = time;
    }

    public CardGame(
            Context context,
            int numOfQuestions,
            GridLayout gridLayout,
            TextView textViewScore,
            TextView textViewOpponentScore,
            TextView textViewTurn,
            Button buttonWordRecord,
            Map<String, ArrayList<String>> mapQuestion,
            String sPlayer,
            String sHost,
            DatabaseReference roomRef,
            TimerHelper timerHelper,
            int time
    ) {
        this(
                context,
                numOfQuestions,
                gridLayout,
                textViewScore,
                buttonWordRecord,
                mapQuestion,
                timerHelper,
                time
        );
        this.textViewOpponentScore = textViewOpponentScore;
        this.textViewTurn = textViewTurn;
        this.sPlayer = sPlayer;
        this.sHost = sHost;
        this.roomRef = roomRef;
    }

    private class Card {
        public String word, matched_word, language;
        public boolean isMatched = false;
        public TextView textViewFront;
        public LinearLayout cardFront;
        public LinearLayout cardBack;

        public Card(
                String word,
                String matched_word,
                String language,
                LinearLayout cardFront,
                LinearLayout cardBack,
                TextView textViewFront) {
            this.word = word;
            this.matched_word = matched_word;
            this.language = language;
            this.cardFront = cardFront;
            this.cardBack = cardBack;
            this.textViewFront = textViewFront;
        }
    }

    public static Map<String, ArrayList<String>> createQuestion(int numOfQuestions, MySQLiteOpenHelper myDB, Map<String, String> filters) {
        Map<String, ArrayList<String>> mapQuestion = new HashMap<>();
        for (String column : new String[]{"word", "matched_word", "language", "answerID"}) {
            mapQuestion.put(column, new ArrayList<>());
        }

        Map<String, ArrayList<String>> mapData = myDB.getRandomData(filters, numOfQuestions);
        if(mapData == null) return null;

        ArrayList<String> word = new ArrayList<>();
        ArrayList<String> matched_word = new ArrayList<>();
        ArrayList<String> language = new ArrayList<>();

        for (int i = 0; i < numOfQuestions; i++) {
            word.add(mapData.get("english_word").get(i));
            matched_word.add(mapData.get("chinese_text").get(i));
            language.add("EN");

            word.add(mapData.get("chinese_text").get(i));
            matched_word.add(mapData.get("english_word").get(i));
            language.add("ZH");
        }

        for(int i = 0; i < numOfQuestions; i++) mapQuestion.get("answerID").add(mapData.get("_id").get(i));

        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < numOfQuestions * 2; i++) indices.add(i);
        Collections.shuffle(indices);

        for (int i : indices) {
            mapQuestion.get("word").add(word.get(i));
            mapQuestion.get("matched_word").add(matched_word.get(i));
            mapQuestion.get("language").add(language.get(i));
        }
        return mapQuestion;
    }

    public void run(){
        if(timerHelper != null && time != 99) timerHelper.startCountdown(time);
        setGame();
        setButtonListener();
        if(sPlayer != null && sHost != null && roomRef  != null) setRealtimeListeners();
    }

    private int dpToPx(int dp) {
        return (int) (dp * Resources.getSystem().getDisplayMetrics().density);
    }
    private void setGame() {

        int screenWidth = Resources.getSystem().getDisplayMetrics().widthPixels;

        int padding = dpToPx(16 * 2); // GridLayout 左右 padding 共 32dp
        int marginPerCard = dpToPx(8); // 每張左右 margin 各8dp
        int totalMargins = marginPerCard * 2 * 3; // 3 張卡牌總 margin

        int cardWidth = (screenWidth - padding - totalMargins) / 3;
        int cardHeight = dpToPx(85); // 固定高度
        cardList = new ArrayList<>();

        for (int i = 0; i < numOfQuestions * 2; i++) {
            View card = inflater.inflate(R.layout.card_item, gridLayout, false);


            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = cardWidth;
            params.height = cardHeight;
            params.setMargins(marginPerCard, marginPerCard, marginPerCard, marginPerCard);

            card.setLayoutParams(params);

            TextView textViewFront = card.findViewById(R.id.textViewFront);
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                    textViewFront,
                    14,
                    21,
                    1,
                    TypedValue.COMPLEX_UNIT_SP
            );
            Card currCard = new Card(
                    mapQuestion.get("word").get(i),
                    mapQuestion.get("matched_word").get(i),
                    mapQuestion.get("language").get(i),
                    card.findViewById(R.id.cardFront),
                    card.findViewById(R.id.cardBack),
                    textViewFront
            );
            cardList.add(currCard);
            currCard.cardFront.setVisibility(View.GONE);
            currCard.cardBack.setVisibility(View.VISIBLE);
            currCard.textViewFront.setText(mapQuestion.get("matched_word").get(i));

            card.setTag(i);
            card.setOnClickListener(v -> onCardClicked((Integer) v.getTag(), currCard));
            gridLayout.addView(card);
        }
        if(timerHelper != null && sPlayer != null) {
            timerHelper.setOnCountdownFinishListener(() -> {
                // 倒數結束後要做的事
                new Handler(Looper.getMainLooper()).post(() -> {
                    timerHelper.stop();
                    disableAllCards();
                    roomRef.child("game/player_status/" + ("player1".equals(sPlayer) ? "p1" : "p2") + "_status").setValue("ready");
                });
            });
        }else if(timerHelper != null ){
            timerHelper.setOnCountdownFinishListener(() -> {
                disableAllCards();
                // 倒數結束後要做的事
                new Handler(Looper.getMainLooper()).post(() -> {
                    timerHelper.stop();
                    handler.postDelayed(() -> {
                        firstCard = null;
                        secondCard = null;
                        ableAllCards();

                        timerHelper.startCountdown(time);
                    }, 1000);
                });
            });
        }

        if(roomRef != null) updateTurnUI(sHost);

        buttonWordRecord.setVisibility(Button.INVISIBLE);
        buttonWordRecord.setEnabled(false);
    }

    private void onCardClicked(int index, Card clickedCard) {
        if (clickedCard.isMatched || clickedCard.cardFront.getVisibility() == View.VISIBLE) return;

        if (roomRef != null) { // multiplayer mode
            if (firstCard == null) {
                roomRef.child("game/card_status/1st_card_idx").setValue(index);
                delayAllCard(500);
            }
            else {
                roomRef.child("game/card_status/2st_card_idx").setValue(index);
            }

            return;
        }

        flipCard(clickedCard.cardFront, clickedCard.cardBack);

        if (firstCard == null) {
            firstCard = clickedCard;
        } else {
            if(timerHelper!=null) timerHelper.stop();
            secondCard = clickedCard;
            disableAllCards();

            handler.postDelayed(() -> {
                checkMatch(firstCard, secondCard);
                firstCard = null;
                secondCard = null;
                ableAllCards();
            }, 1000);
        }
    }

    private void setRealtimeListeners() {
        cardStatusListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                idxFirstCard = snapshot.child("1st_card_idx").getValue(Integer.class);
                idxSecondCard = snapshot.child("2st_card_idx").getValue(Integer.class);

                if (idxFirstCard != -1) {
                    firstCard = cardList.get(idxFirstCard);
                    flipCard(firstCard.cardFront, firstCard.cardBack);
                }

                if (idxFirstCard != -1 && idxSecondCard != -1) {
                    secondCard = cardList.get(idxSecondCard);
                    flipCard(secondCard.cardFront, secondCard.cardBack);

                    disableAllCards();
                    timerHelper.stop();

                    final Card tempFirstCard = firstCard;
                    final Card tempSecondCard = secondCard;
                    handler.postDelayed(() -> {
                        checkMatch(tempFirstCard, tempSecondCard);
                        firstCard = null;
                        secondCard = null;
                        if (sPlayer.equals(turn)) {
                            roomRef.child("game/card_status/1st_card_idx").setValue(-1);
                            roomRef.child("game/card_status/2st_card_idx").setValue(-1);
                        }
                        roomRef.child("game/player_status/" + ("player1".equals(sPlayer) ? "p1" : "p2") + "_status").setValue("ready");

                    }, 1000);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        playerStatusListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String p1Status = snapshot.child("p1_status").getValue(String.class);
                String p2Status = snapshot.child("p2_status").getValue(String.class);
                if("ready".equals(p1Status) && "ready".equals(p2Status)){

                    if(isCorrect) {
                        Log.d("963", "true");
                        updateTurnUI(turn);

                    }
                    else {
                        Log.d("963", "false");
                        updateTurnUI(turn.equals("player1") ? "player2" : "player1");
                    }
//                    makeAllCardBack();
                    if(sPlayer.equals(sHost)) {
                        roomRef.child("game/player_status/p1_status").setValue("running");
                        roomRef.child("game/player_status/p2_status").setValue("running");
                    }
                    delayAllCard(500);
                    if(time != 99) timerHelper.startCountdown(time);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        String opponent = sPlayer.equals("player1") ? "player2" : "player1";
        opponentScoreListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer score = snapshot.getValue(Integer.class);
                if(score != null) textViewOpponentScore.setText("對手分數: " + score);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        opponentStatusListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(isFirst){
                    isFirst = false;
                    return;
                }
                String sStatus_opponent = snapshot.getValue(String.class);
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

        roomRef.child("game/card_status").addValueEventListener(cardStatusListener);
        roomRef.child("game/player_status").addValueEventListener(playerStatusListener);
    }

    private void setButtonListener(){
        buttonWordRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArrayList<String> record = new ArrayList<>();
                for(int i = 0; i < numOfQuestions; i++) record.add("1");
                Intent intent = new Intent(context, ActivityWordRecord.class)
                        .putExtra("answerID", mapQuestion.get("answerID"))
                        .putExtra("correct_record", record);
                context.startActivity(intent);
            }
        });
    }

    public void cleanupListeners() {
        String opponent = "player1".equals(sPlayer) ? "player2" : "player1";
        if (cardStatusListener != null) roomRef.child("game/card_status").removeEventListener(cardStatusListener);
        if (playerStatusListener != null) roomRef.child("game/player_status").removeEventListener(playerStatusListener);
        if(opponentScoreListener != null) roomRef.child(opponent + "/score").removeEventListener(opponentScoreListener);
        if(opponentStatusListener != null) roomRef.child(opponent + "/status").removeEventListener(opponentStatusListener);
    }


    private void checkMatch(final Card tempFirstCard, final Card tempSecondCard) {
        Log.d("Card", tempFirstCard.word);
        Log.d("Card", tempSecondCard.word);
        if (tempFirstCard.matched_word.equals(tempSecondCard.word)) {
            tempFirstCard.isMatched = true;
            tempSecondCard.isMatched = true;
            isCorrect = true;

            MediaPlayer mediaPlayer = MediaPlayer.create(context, R.raw.correct);
            mediaPlayer.start();

            if (sPlayer == null || sPlayer.equals(turn)) {
                textViewScore.setText("分數: " + ++score);
                if(roomRef != null) roomRef.child(sPlayer + "/score").setValue(score);
            }
            if(isEnding()) {
                disableAllCards();
                if(roomRef != null) cleanupListeners();
                if(timerHelper != null) timerHelper.stop();

                buttonWordRecord.setVisibility(Button.VISIBLE);
                buttonWordRecord.setEnabled(true);
            }
        }else{


            isCorrect = false;
            flipCard(tempFirstCard.cardBack, tempFirstCard.cardFront);
            flipCard(tempSecondCard.cardBack, tempSecondCard.cardFront);
        }
    }

    private void delayAllCard(long ms){
        boolean enabled = gridLayout.getChildAt(0).isEnabled();

        disableAllCards();
        handler.postDelayed(() -> {
            if(enabled) ableAllCards();
        }, ms);
    }

    private void disableAllCards() {
        for (int i = 0; i < cardList.size(); i++) gridLayout.getChildAt(i).setEnabled(false);
    }

    private void ableAllCards() {
        for (int i = 0; i < cardList.size(); i++) gridLayout.getChildAt(i).setEnabled(true);
    }

    private Boolean isEnding(){
        for(Card card : cardList) {
            if(!card.isMatched) return false;
        }
        return true;
    }

    private void makeAllCardBack(){
        for(Card card : cardList){
            if(card.isMatched && card.cardFront.getVisibility() == View.VISIBLE) continue;
            flipCard(card.cardBack, card.cardFront);
        }
    }

    private void updateTurnUI(String turnPlayer) {
        turn = turnPlayer;

        textViewTurn.setText("回合: " + (turn.equals(sPlayer) ? "你的回合" : "對手回合"));
        boolean isMyTurn = sPlayer.equals(turn);
        for (int i = 0; i < cardList.size(); i++) {
            gridLayout.getChildAt(i).setEnabled(isMyTurn);
        }
    }

    private void flipCard(View front, View back) {
        AnimatorSet flipOut = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.flip_out);
        AnimatorSet flipIn = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.flip_in);

        flipOut.setTarget(back);
        flipIn.setTarget(front);

        flipOut.start();
        flipIn.start();

        back.setVisibility(View.GONE);
        front.setVisibility(View.VISIBLE);
    }
}
