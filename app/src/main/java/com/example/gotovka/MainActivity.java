package com.example.gotovka;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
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
    private String currentFilter = "all";

    private Button btnAll, btnBreakfast, btnLunch, btnDinner;
    private Button btnEn, btnFr, btnRu;

    private static final String PREF_NAME = "settings";
    private static final String PREF_LANGUAGE = "app_language";

    @Override
    protected void attachBaseContext(Context base) {
        Context context = updateBaseContextLocale(base);
        super.attachBaseContext(context);
    }

    private Context updateBaseContextLocale(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String lang = prefs.getString(PREF_LANGUAGE, null);

        if (lang == null) {
            lang = Locale.getDefault().getLanguage();
            if (!"en".equals(lang) && !"fr".equals(lang) && !"ru".equals(lang)) {
                lang = "en";
            }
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

        initRecipes();
        initViews();
        setupFilters();
        setupLanguageButtons();

        adapter = new RecipeAdapter(this, filteredRecipes, this::openDetail);
        recyclerView.setAdapter(adapter);
        filterRecipes("all");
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
        recreate(); // перезапустит с новым языком
    }

    private void filterRecipes(String filter) {
        currentFilter = filter;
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
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra("title_res", recipe.getTitleResId());
        intent.putExtra("content_res", recipe.getContentResId());
        startActivity(intent);
    }
}