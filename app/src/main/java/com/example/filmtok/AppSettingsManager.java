package com.example.filmtok;

import android.content.Context;
import android.content.SharedPreferences;

public class AppSettingsManager {
    private static final String PREF_NAME = "AppSettings";
    private SharedPreferences prefs;

    public AppSettingsManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void setDarkMode(boolean isDark) {
        prefs.edit().putBoolean("dark_mode", isDark).apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean("dark_mode", true); // По умолчанию темная
    }

    public void setEnglishLanguage(boolean isEnglish) {
        prefs.edit().putBoolean("lang_en", isEnglish).apply();
    }

    public boolean isEnglishLanguage() {
        return prefs.getBoolean("lang_en", false); // По умолчанию русский
    }
}