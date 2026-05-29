package com.example.filmtok;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class FavoriteActorManager {
    private static final String PREF_NAME = "FavoriteActors";
    private SharedPreferences prefs;

    public FavoriteActorManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void toggleFavorite(int actorId) {
        Set<String> favs = new HashSet<>(prefs.getStringSet("actor_ids", new HashSet<>()));
        String id = String.valueOf(actorId);
        if (favs.contains(id)) favs.remove(id);
        else favs.add(id);
        prefs.edit().putStringSet("actor_ids", favs).apply();
    }

    public boolean isFavorite(int actorId) {
        return prefs.getStringSet("actor_ids", new HashSet<>()).contains(String.valueOf(actorId));
    }

    public Set<String> getFavoriteIds() {
        return prefs.getStringSet("actor_ids", new HashSet<>());
    }
}