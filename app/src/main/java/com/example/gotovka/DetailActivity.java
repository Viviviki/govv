package com.example.gotovka;

import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private TextView tvTitle, tvContent;
    private VideoView videoView;
    private TextToSpeech tts;
    private LinearLayout layoutTimer3;

    // Объекты таймеров
    private RecipeTimer timer1, timer2, timer3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        tvTitle = findViewById(R.id.tv_recipe_title);
        tvContent = findViewById(R.id.tv_recipe_content);
        videoView = findViewById(R.id.video_view);
        layoutTimer3 = findViewById(R.id.layout_timer_3);

        int titleRes = getIntent().getIntExtra("title_res", 0);
        int contentRes = getIntent().getIntExtra("content_res", 0);
        if (titleRes != 0) tvTitle.setText(titleRes);
        if (contentRes != 0) tvContent.setText(contentRes);

        tts = new TextToSpeech(this, this);

        // Инициализация таймеров
        // Т1: 25 мин, звук 1
        timer1 = new RecipeTimer(findViewById(R.id.tv_timer_1), 1500000L, R.raw.timer_done1);
        bindButtons(timer1, R.id.btn_start_1, R.id.btn_pause_1, R.id.btn_reset_1, -1);

        // Т2: 5 мин, звук 2 + кнопка Изменить
        timer2 = new RecipeTimer(findViewById(R.id.tv_timer_2), 300000L, R.raw.timer_done2);
        bindButtons(timer2, R.id.btn_start_2, R.id.btn_pause_2, R.id.btn_reset_2, R.id.btn_edit_2);

        // Т3: 10 мин, звук 1
        timer3 = new RecipeTimer(findViewById(R.id.tv_timer_3), 600000L, R.raw.timer_done1);
        bindButtons(timer3, R.id.btn_start_3, R.id.btn_pause_3, R.id.btn_reset_3, -1);

        // Логика отображения контента
        boolean isDinner = (contentRes == R.string.r3_content);
        if (isDinner) {
            layoutTimer3.setVisibility(View.VISIBLE); // 3-й таймер только в ужине
            setupVideo();
        } else {
            videoView.setVisibility(View.GONE);
        }

        findViewById(R.id.btn_listen).setOnClickListener(v -> speakRecipe());
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void bindButtons(RecipeTimer timer, int s, int p, int r, int e) {
        findViewById(s).setOnClickListener(v -> timer.start());
        findViewById(p).setOnClickListener(v -> timer.pause());
        findViewById(r).setOnClickListener(v -> timer.reset());
        if (e != -1) findViewById(e).setOnClickListener(v -> showEditDialog(timer));
    }

    private void setupVideo() {
        try {
            Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.recipe_video);
            videoView.setVideoURI(uri);
            MediaController mc = new MediaController(this);
            videoView.setMediaController(mc);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showEditDialog(RecipeTimer timer) {
        EditText input = new EditText(this);
        input.setHint("Минуты");
        new AlertDialog.Builder(this)
                .setTitle("Изменить время")
                .setView(input)
                .setPositiveButton("ОК", (d, w) -> {
                    try {
                        long ms = Long.parseLong(input.getText().toString()) * 60000;
                        timer.setNewTime(ms);
                    } catch (Exception e) { Toast.makeText(this, "Ошибка"


                            , Toast.LENGTH_SHORT).show(); }
                }).show();
    }

    @Override public void onInit(int s) { if (s == TextToSpeech.SUCCESS) tts.setLanguage(Locale.getDefault()); }

    private void speakRecipe() {
        String text = tvTitle.getText().toString() + ". " + tvContent.getText().toString();
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "uid");
    }

    @Override
    protected void onDestroy() {
        if (timer1 != null) timer1.pause();
        if (timer2 != null) timer2.pause();
        if (timer3 != null) timer3.pause();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }

    // Класс-помощник для таймера
    private class RecipeTimer {
        private TextView view;
        private CountDownTimer cdt;
        private long currentMs, initialMs;
        private int sound;
        private boolean isRunning = false;

        public RecipeTimer(TextView v, long ms, int s) {
            this.view = v; this.initialMs = ms; this.currentMs = ms; this.sound = s;
            updateUI();
        }

        public void start() {
            if (isRunning) return; // Защита от двойного запуска
            isRunning = true;
            cdt = new CountDownTimer(currentMs, 1000) {
                @Override public void onTick(long ms) { currentMs = ms; updateUI(); }
                @Override public void onFinish() {
                    isRunning = false;
                    MediaPlayer.create(DetailActivity.this, sound).start();
                }
            }.start();
        }

        public void pause() { if (cdt != null) cdt.cancel(); isRunning = false; }

        public void reset() { pause(); currentMs = initialMs; updateUI(); }

        public void setNewTime(long ms) { pause(); initialMs = ms; currentMs = ms; updateUI(); }

        private void updateUI() {
            int m = (int) (currentMs / 60000);
            int s = (int) (currentMs % 60000 / 1000);
            view.setText(String.format(Locale.getDefault(), "%02d:%02d", m, s));
            view.setTextColor(currentMs < 60000 ? Color.RED : Color.BLACK); // Красный если < 1 мин
        }
    }
}