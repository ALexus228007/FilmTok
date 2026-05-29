package com.example.filmtok;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButtonToggleGroup;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FavoriteFragment extends Fragment {
    private RecyclerView recyclerView;
    private AppDatabase db;
    private boolean isMoviesMode = true; // По умолчанию показываем фильмы

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);

        recyclerView = view.findViewById(R.id.rvFavorites);
        db = AppDatabase.getInstance(requireContext());

        // Находим нашу подсказку
        TextView tvFavoritesHint = view.findViewById(R.id.tvFavoritesHint);

        MaterialButtonToggleGroup toggleGroup = view.findViewById(R.id.toggleGroup);

        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnShowMovies) {
                    isMoviesMode = true;
                    tvFavoritesHint.setVisibility(View.GONE); // Скрываем для фильмов
                    loadFavorites();
                } else if (checkedId == R.id.btnShowActors) {
                    isMoviesMode = false;
                    tvFavoritesHint.setVisibility(View.VISIBLE); // Показываем для актеров
                    loadFavorites();
                }
            }
        });

        loadFavorites();
        return view;
    }

    private void loadFavorites() {
        new Thread(() -> {
            if (isMoviesMode) {
                // 1. Загрузка фильмов
                FavoriteManager manager = new FavoriteManager(requireContext());
                Set<String> ids = manager.getFavoriteIds();
                List<Movie> favorites = new ArrayList<>();

                for (String id : ids) {
                    Movie m = db.movieDao().getMovieById(Integer.parseInt(id));
                    if (m != null) {
                        // ВАЖНО: Подгружаем детали, иначе "В ролях" не откроется
                        m.genreNames = db.movieDao().getGenresForMovie(m.tmdb_id);
                        m.actors = db.movieDao().getActorsForMovie(m.tmdb_id);
                        favorites.add(m);
                    }
                }
                updateUI(favorites, null);

            } else {
                // 2. Загрузка актеров
                FavoriteActorManager actorManager = new FavoriteActorManager(requireContext());
                Set<String> ids = actorManager.getFavoriteIds();
                List<Integer> intIds = new ArrayList<>();
                for (String id : ids) intIds.add(Integer.parseInt(id));

                List<Actor> actors = db.movieDao().getActorsByIds(intIds);
                updateUI(null, actors);
            }
        }).start();
    }

    private void updateUI(List<Movie> movies, List<Actor> actors) {
        if (getActivity() == null) return;
        getActivity().runOnUiThread(() -> {
            if (isMoviesMode) {
                recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
                recyclerView.setAdapter(new MovieAdapter(movies, true)); // true = скромная сетка
            } else {
                // Для актеров сделаем 3 колонки, так как карточки уже
                recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
                recyclerView.setAdapter(new ActorAdapter(actors));
            }
        });
    }
}