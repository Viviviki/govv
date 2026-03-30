package com.example.gotovka;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private final List<Recipe> allRecipes = new ArrayList<>();
    private final List<Recipe> filteredRecipes = new ArrayList<>();

    private Button btnAll, btnBreakfast, btnLunch, btnDinner;
    private Button btnEn, btnFr, btnRu;

    private MediaPlayer startupPlayer;

    private static final String PREF_NAME = "settings";
    private static final String PREF_LANGUAGE = "app_language";

    // Этот флаг сохраняется даже после recreate()
    private static boolean isAppJustLaunched = true;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(updateBaseContextLocale(base));
    }

    private Context updateBaseContextLocale(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String lang = prefs.getString(PREF_LANGUAGE, null);

        if (lang == null) {
            lang = Locale.getDefault().getLanguage();
            if (!"en".equals(lang) && !"fr".equals(lang) && !"ru".equals(lang)) lang = "en";
        }

        Locale locale = new Locale(lang);
        Locale.setDefault(locale);

        Configuration config = context.getResources().getConfiguration();
        config.setLocale(locale);
        return context.createConfigurationContext(config);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Звук запуска играет ТОЛЬКО при первом запуске приложения
        // При смене языка (recreate) звук НЕ играет
        if (isAppJustLaunched) {
            playStartupSound();
            isAppJustLaunched = false;
        }

        initRecipes();
        initViews();
        setupFilters();
        setupLanguageButtons();

        adapter = new RecipeAdapter(this, filteredRecipes, this::openDetail);
        recyclerView.setAdapter(adapter);
        filterRecipes("all");
    }

    private void playStartupSound() {
        try {
            if (startupPlayer != null) {
                startupPlayer.release();
            }
            startupPlayer = MediaPlayer.create(this, R.raw.startup_sound);
            if (startupPlayer != null) {
                startupPlayer.setVolume(0.6f, 0.6f);
                startupPlayer.start();
                startupPlayer.setOnCompletionListener(mp -> {
                    if (mp != null) mp.release();
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void playTransitionSound() {
        try {
            MediaPlayer mp = MediaPlayer.create(this, R.raw.open_sound);
            if (mp != null) {
                mp.setVolume(0.7f, 0.7f);
                mp.start();
                mp.setOnCompletionListener(MediaPlayer::release);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initRecipes() {
        allRecipes.add(new Recipe(R.string.r1_title, R.string.r1_content, "breakfast"));
        allRecipes.add(new Recipe(R.string.r2_title, R.string.r2_content, "lunch"));
        allRecipes.add(new Recipe(R.string.r3_title, R.string.r3_content, "dinner"));
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recycler_recipes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnAll = findViewById(R.id.btn_all);
        btnBreakfast = findViewById(R.id.btn_breakfast);
        btnLunch = findViewById(R.id.btn_lunch);
        btnDinner = findViewById(R.id.btn_dinner);

        btnEn = findViewById(R.id.btn_lang_en);
        btnFr = findViewById(R.id.btn_lang_fr);
        btnRu = findViewById(R.id.btn_lang_ru);
    }

    private void setupFilters() {
        btnAll.setOnClickListener(v -> filterRecipes("all"));
        btnBreakfast.setOnClickListener(v -> filterRecipes("breakfast"));
        btnLunch.setOnClickListener(v -> filterRecipes("lunch"));
        btnDinner.setOnClickListener(v -> filterRecipes("dinner"));
    }

    private void setupLanguageButtons() {
        btnEn.setOnClickListener(v -> changeLanguage("en"));
        btnFr.setOnClickListener(v -> changeLanguage("fr"));
        btnRu.setOnClickListener(v -> changeLanguage("ru"));
    }

    private void changeLanguage(String lang) {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        prefs.edit().putString(PREF_LANGUAGE, lang).apply();
        recreate();   // при recreate звук запуска не сыграет
    }

    private void filterRecipes(String filter) {
        filteredRecipes.clear();
        if ("all".equals(filter)) {
            filteredRecipes.addAll(allRecipes);
        } else {
            for (Recipe r : allRecipes) {
                if (r.getCategory().equals(filter)) {
                    filteredRecipes.add(r);
                }
            }
        }
        adapter.updateList(filteredRecipes);
    }

    private void openDetail(Recipe recipe) {
        playTransitionSound();   // звук только при открытии рецепта

        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra("title_res", recipe.getTitleResId());
        intent.putExtra("content_res", recipe.getContentResId());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        if (startupPlayer != null) {
            startupPlayer.release();
            startupPlayer = null;
        }
        super.onDestroy();
    }
}