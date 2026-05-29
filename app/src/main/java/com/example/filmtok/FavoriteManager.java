package com.example.filmtok;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class FavoriteManager {
    private static final String PREF_NAME = "Favorites";
    private SharedPreferences prefs;

    public FavoriteManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void toggleFavorite(int movieId) {
        Set<String> favs = new HashSet<>(prefs.getStringSet("ids", new HashSet<>()));
        String id = String.valueOf(movieId);
        if (favs.contains(id)) favs.remove(id);
        else favs.add(id);
        prefs.edit().putStringSet("ids", favs).apply();
    }

    public boolean isFavorite(int movieId) {
        return prefs.getStringSet("ids", new HashSet<>()).contains(String.valueOf(movieId));
    }

    public Set<String> getFavoriteIds() {
        return prefs.getStringSet("ids", new HashSet<>());
    }
}