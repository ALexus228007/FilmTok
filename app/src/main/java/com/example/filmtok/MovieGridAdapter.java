package com.example.filmtok;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.util.List;

public class MovieGridAdapter extends RecyclerView.Adapter<MovieGridAdapter.MovieGridViewHolder> {

    private List<Movie> movies;
    private FavoriteManager favoriteManager;

    public MovieGridAdapter(List<Movie> movies) {
        this.movies = movies;
    }

    @NonNull
    @Override
    public MovieGridViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie_grid, parent, false);

        // Гарантируем правильное отображение в сетке
        view.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        favoriteManager = new FavoriteManager(parent.getContext());
        return new MovieGridViewHolder(view);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onBindViewHolder(@NonNull MovieGridViewHolder holder, int position) {
        Movie movie = movies.get(position);
        Context context = holder.itemView.getContext();

        // 1. Установка названия
        holder.tvTitle.setText(movie.title);

        // 2. Загрузка постера
        String posterPath = movie.poster_path;
        if (posterPath != null && !posterPath.startsWith("/")) posterPath = "/" + posterPath;
        String fullPosterUrl = "https://www.themoviedb.org/t/p/w342" + posterPath;

        Glide.with(context)
                .load(fullPosterUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.film_placeholder)
                .error(R.drawable.film_placeholder)
                .into(holder.ivPoster);

        // 3. Состояние лайка
        updateHeartStatus(holder, movie.tmdb_id);

        // 4. Детектор жестов
        GestureDetector gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(@NonNull MotionEvent e) {
                // ДВОЙНОЙ ТАП -> ЛАЙК
                favoriteManager.toggleFavorite(movie.tmdb_id);
                updateHeartStatus(holder, movie.tmdb_id);
                return true;
            }

            @Override
            public boolean onSingleTapConfirmed(@NonNull MotionEvent e) {
                // ОДИНАРНЫЙ ТАП -> СМОТРЕТЬ ОНЛАЙН
                String query = movie.title + " " + (movie.year != null ? movie.year : "") + " смотреть онлайн";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + query));
                context.startActivity(intent);
                return true;
            }
        });

        // Вешаем детектор на всю карточку
        holder.itemView.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return true;
        });

        // 5. Клик по самой иконке сердечка (опционально для удобства)
        holder.ivFavorite.setOnClickListener(v -> {
            favoriteManager.toggleFavorite(movie.tmdb_id);
            updateHeartStatus(holder, movie.tmdb_id);
        });
    }

    /**
     * Метод обновления визуального состояния сердечка
     */
    private void updateHeartStatus(MovieGridViewHolder holder, int movieId) {
        holder.ivFavorite.setImageResource(R.drawable.heart);

        if (favoriteManager.isFavorite(movieId)) {
            // Лайкнут: Ярко-красный
            holder.ivFavorite.setColorFilter(Color.parseColor("#FF5252"), android.graphics.PorterDuff.Mode.SRC_IN);
            holder.ivFavorite.setAlpha(1.0f);
        } else {
            // Не лайкнут: Белый полупрозрачный
            holder.ivFavorite.setColorFilter(Color.WHITE, android.graphics.PorterDuff.Mode.SRC_IN);
            holder.ivFavorite.setAlpha(0.6f);
        }
    }

    @Override
    public int getItemCount() {
        return movies != null ? movies.size() : 0;
    }

    static class MovieGridViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster, ivFavorite;
        TextView tvTitle;

        public MovieGridViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivGridPoster);
            ivFavorite = itemView.findViewById(R.id.ivGridFavorite);
            tvTitle = itemView.findViewById(R.id.tvGridTitle);
        }
    }
}