package com.example.englishapp;

import android.os.Handler;
import android.widget.TextView;

public class TimerHelper {
    private int sec = 0; // 經過的時間（秒）
    private boolean isRunning = false;
    private final Handler handler = new Handler();
    private final long intervalMs = 1000; // 每 0.1 秒更新一次

    private final TextView textViewTime;
    private String mode;
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isRunning) {
                textViewTime.setText(String.valueOf(sec));
                sec += "Timing".equals(mode) ? 1 : -1;

                if (sec < 0) {
                    stop();
                    if (countdownFinishListener != null) {
                        countdownFinishListener.onFinish();
                    }
                    return;
                }
                handler.postDelayed(this, intervalMs);

            }
        }
    };
    private OnCountdownFinishListener countdownFinishListener;

    public interface OnCountdownFinishListener {
        void onFinish();
    }
    public void setOnCountdownFinishListener(OnCountdownFinishListener listener) {
        this.countdownFinishListener = listener;
    }

    public TimerHelper(TextView textViewTime) {
        this.textViewTime = textViewTime;
    }

    // 開始計時
    public void startTiming() {
        if (!isRunning) {
            isRunning = true;
            mode = "Timing";
            handler.postDelayed(timerRunnable, intervalMs);
        }
    }

    public void startCountdown(int sec) {
        this.sec = sec;
        if (!isRunning) {
            isRunning = true;
            mode = "Countdown";
            handler.postDelayed(timerRunnable, intervalMs);
        }
    }

    // 停止計時
    public void stop() {
        isRunning = false;
        handler.removeCallbacks(timerRunnable);
    }

    // 重置時間
    public void reset() {
        stop();
        sec = 0;
    }

    // 取得目前秒數（小數點一位）
    public float getSec() {
        return sec;
    }



}
