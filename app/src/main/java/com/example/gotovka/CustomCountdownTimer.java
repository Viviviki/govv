package com.example.gotovka;

import android.media.MediaPlayer;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.TextView;
import java.util.Locale;

public class CustomCountdownTimer {

    private final TextView tvTimer;
    private final Button btnStart, btnPause, btnReset;
    private final long initialTimeInMillis;
    private CountDownTimer countDownTimer;
    private long timeLeftInMillis;
    private boolean isRunning = false;
    private final MediaPlayer finishSound;

    public CustomCountdownTimer(TextView tvTimer, Button btnStart, Button btnPause, Button btnReset,
                                long initialTimeInMillis, MediaPlayer finishSound) {
        this.tvTimer = tvTimer;
        this.btnStart = btnStart;
        this.btnPause = btnPause;
        this.btnReset = btnReset;
        this.initialTimeInMillis = initialTimeInMillis;
        this.timeLeftInMillis = initialTimeInMillis;
        this.finishSound = finishSound;

        updateTimerText();
        setupButtons();
    }

    private void setupButtons() {
        btnStart.setOnClickListener(v -> start());
        btnPause.setOnClickListener(v -> pause());
        btnReset.setOnClickListener(v -> reset());
    }

    public void start() {
        if (isRunning || timeLeftInMillis <= 0) return;

        isRunning = true;
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerText();

                if (timeLeftInMillis < 60000) {
                    tvTimer.setTextColor(0xFFE53935); // красный
                } else {
                    tvTimer.setTextColor(0xFF000000); // чёрный
                }
            }

            @Override
            public void onFinish() {
                tvTimer.setText("00:00");
                isRunning = false;
                if (finishSound != null) {
                    finishSound.start();
                }
            }
        }.start();
    }

    public void pause() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isRunning = false;
    }

    public void reset() {
        pause();
        timeLeftInMillis = initialTimeInMillis;
        updateTimerText();
        tvTimer.setTextColor(0xFF000000);
    }

    private void updateTimerText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String time = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimer.setText(time);
    }

    public void setNewTime(long newTimeInMillis) {
        pause();
        timeLeftInMillis = newTimeInMillis;
        updateTimerText();
    }
}