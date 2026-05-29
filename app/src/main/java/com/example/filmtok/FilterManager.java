package com.example.filmtok;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class FilterManager {
    private static final String PREF_NAME = "FilmTokFilters";
    private SharedPreferences prefs;

    public FilterManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveFilters(Set<String> genreIds, Set<String> actorIds, float minRating, int minYear) {
        prefs.edit()
                .putStringSet("genre_ids", genreIds)
                .putStringSet("selected_actor_ids", actorIds) // Сохраняем выбранных актеров
                .putFloat("min_rating", minRating)
                .putInt("min_year", minYear)
                .apply();
    }

    public Set<String> getGenreIds() {
        return prefs.getStringSet("genre_ids", new HashSet<>());
    }

    public Set<String> getSelectedActorIds() {
        return prefs.getStringSet("selected_actor_ids", new HashSet<>());
    }

    public float getMinRating() { return prefs.getFloat("min_rating", 0.0f); }
    public int getMinYear() { return prefs.getInt("min_year", 2000); }

    public void clearFilters() {
        prefs.edit().clear().apply();
    }
}