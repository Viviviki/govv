package com.example.gotovka;

public class Recipe {
    private final int titleResId;
    private final int contentResId;
    private final String category; // breakfast, lunch, dinner

    public Recipe(int titleResId, int contentResId, String category) {
        this.titleResId = titleResId;
        this.contentResId = contentResId;
        this.category = category;
    }

    public int getTitleResId() { return titleResId; }
    public int getContentResId() { return contentResId; }
    public String getCategory() { return category; }
}