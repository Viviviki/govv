package com.example.gotovka;

import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.VideoView;
import android.widget.MediaController;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private TextToSpeech tts;
    private Button btnSpeak, btnBack;
    private VideoView videoView;
    private TextView tvTitle, tvContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        int titleRes = getIntent().getIntExtra("title_res", 0);
        int contentRes = getIntent().getIntExtra("content_res", 0);

        tvTitle = findViewById(R.id.tv_detail_title);
        tvContent = findViewById(R.id.tv_detail_content);
        btnBack = findViewById(R.id.btn_back);
        btnSpeak = findViewById(R.id.btn_speak);
        videoView = findViewById(R.id.video_view);

        if (titleRes != 0) tvTitle.setText(getString(titleRes));
        if (contentRes != 0) tvContent.setText(getString(contentRes));

        // Инициализация Text-to-Speech
        tts = new TextToSpeech(this, this);

        btnSpeak.setOnClickListener(v -> speakRecipe());
        btnBack.setOnClickListener(v -> finish());

        setupVideo(contentRes);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            Locale currentLocale = getResources().getConfiguration().getLocales().get(0);
            int result = tts.setLanguage(currentLocale);

            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.US); // fallback
            }
        }
    }

    private void speakRecipe() {
        String textToSpeak = tvTitle.getText().toString() + ". " + tvContent.getText().toString();
        tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "recipeUtterance");
    }

    // ←←← ЭТОТ МЕТОД ДОЛЖЕН БЫТЬ ОДИН ←←←
    private void setupVideo(int contentRes) {
        boolean isDinner = (contentRes == R.string.r3_content);

        if (isDinner && videoView != null) {
            try {
                // Важно для того, чтобы видео не ломало другие звуки
                videoView.setAudioFocusRequest(AudioManager.AUDIOFOCUS_NONE);

                Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.recipe_video);
                videoView.setVideoURI(videoUri);

                MediaController mediaController = new MediaController(this);
                mediaController.setAnchorView(videoView);
                videoView.setMediaController(mediaController);

                // videoView.start();   // раскомментируй только если хочешь автозапуск

            } catch (Exception e) {
                videoView.setVisibility(View.GONE);
            }
        } else {
            if (videoView != null) {
                videoView.setVisibility(View.GONE);
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (videoView != null) {
            videoView.stopPlayback();
        }
        super.onDestroy();
    }
}