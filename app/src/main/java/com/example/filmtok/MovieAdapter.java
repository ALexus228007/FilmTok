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
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<Movie> movies;
    private FavoriteManager favoriteManager;
    private final boolean isGridMode; // Режим отображения (true для Избранного)

    public MovieAdapter(List<Movie> movies, boolean isGridMode) {
        this.movies = movies;
        this.isGridMode = isGridMode;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Выбор макета: item_movie_favorite (скромный) или item_movie (полный экран)
        int layoutId = isGridMode ? R.layout.item_movie_favorite : R.layout.item_movie;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);

        favoriteManager = new FavoriteManager(parent.getContext());
        return new MovieViewHolder(view);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movies.get(position);
        Context context = holder.itemView.getContext();

        // 1. Общие данные (Название и Постер)
        holder.tvTitle.setText(movie.title);

        String posterPath = movie.poster_path;
        if (posterPath != null && !posterPath.startsWith("/")) posterPath = "/" + posterPath;
        String fullPosterUrl = "https://www.themoviedb.org/t/p/w780" + posterPath;

        Glide.with(context)
                .load(fullPosterUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.film_placeholder)
                .error(R.drawable.film_placeholder)
                .into(holder.ivPoster);

        // 2. Логика для ГЛАВНОГО ЭКРАНА (TikTok Mode)
        if (!isGridMode) {
            setupMainMode(holder, movie, context);
        }

        // 3. Общие кнопки для обоих режимов (Смотреть и В ролях)
        setupCommonButtons(holder, movie, context);
    }

    private void setupMainMode(MovieViewHolder holder, Movie movie, Context context) {
        // Дополнительная инфо
        if (holder.tvInfo != null) {
            // Используем формат из strings.xml
            holder.tvInfo.setText(context.getString(R.string.movie_info_format,
                    movie.year, movie.country, movie.rating));
        }

        // Жанры
        if (holder.tvGenres != null && movie.genreNames != null) {
            StringBuilder gb = new StringBuilder();
            int limit = Math.min(movie.genreNames.size(), 3);
            for (int i = 0; i < limit; i++) {
                gb.append(movie.genreNames.get(i).toUpperCase());
                if (i < limit - 1) gb.append(" • ");
            }
            holder.tvGenres.setText(gb.toString());
        }

        // Описание (раскрытие)
        if (holder.tvDescription != null) {
            holder.tvDescription.setText(movie.description);
            holder.tvDescription.setOnClickListener(v -> {
                if (holder.tvDescription.getMaxLines() == 1) holder.tvDescription.setMaxLines(20);
                else holder.tvDescription.setMaxLines(1);
            });
        }

        // Двойной тап для Лайка
        GestureDetector gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(@NonNull MotionEvent e) {
                favoriteManager.toggleFavorite(movie.tmdb_id);
                updateLikeStatus(holder.btnLike, movie.tmdb_id);
                return true;
            }
        });

        holder.ivPoster.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return true;
        });

        // Кнопка Лайка
        updateLikeStatus(holder.btnLike, movie.tmdb_id);
        if (holder.btnLike != null) {
            holder.btnLike.setOnClickListener(v -> {
                favoriteManager.toggleFavorite(movie.tmdb_id);
                updateLikeStatus(holder.btnLike, movie.tmdb_id);
            });
        }

        // Кнопка Глазика (Скрытие UI)
        if (holder.btnEye != null) {
            holder.btnEye.setOnTouchListener((v, event) -> {
                if (holder.uiGroup == null) return false;
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        holder.uiGroup.setVisibility(View.INVISIBLE);
                        v.setAlpha(0.3f);
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        holder.uiGroup.setVisibility(View.VISIBLE);
                        v.setAlpha(1.0f);
                        return true;
                }
                return false;
            });
        }
    }

    private void setupCommonButtons(MovieViewHolder holder, Movie movie, Context context) {
        // Кнопка "В РОЛЯХ"
        if (holder.btnCast != null) {
            holder.btnCast.setOnClickListener(v -> {
                if (movie.actors != null && !movie.actors.isEmpty() && context instanceof AppCompatActivity) {
                    CastBottomSheetFragment bottomSheet = new CastBottomSheetFragment(movie.actors);
                    bottomSheet.show(((AppCompatActivity) context).getSupportFragmentManager(), "cast_sheet");
                }
            });
        }

        // Кнопка "Смотреть онлайн"
        if (holder.btnSearch != null) {
            holder.btnSearch.setOnClickListener(v -> {
                String query = movie.title + " " + movie.year + " смотреть онлайн";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + query));
                context.startActivity(intent);
            });
        }
    }

    private void updateLikeStatus(ImageButton btn, int movieId) {
        if (btn == null) return;
        btn.setImageResource(R.drawable.heart);
        if (favoriteManager.isFavorite(movieId)) {
            btn.setColorFilter(Color.parseColor("#FF5252"), android.graphics.PorterDuff.Mode.SRC_IN);
        } else {
            btn.setColorFilter(Color.WHITE, android.graphics.PorterDuff.Mode.SRC_IN);
        }
    }

    public void setMovies(List<Movie> newMovies) {
        this.movies = newMovies;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return movies != null ? movies.size() : 0;
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        TextView tvTitle, tvInfo, tvGenres, tvDescription;
        Button btnSearch, btnCast;
        ImageButton btnLike, btnEye;
        View uiGroup;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            btnSearch = itemView.findViewById(R.id.btnSearch);
            btnCast = itemView.findViewById(R.id.btnCast);

            // Эти поля могут быть null в режиме сетки (Favorite)
            tvInfo = itemView.findViewById(R.id.tvInfo);
            tvGenres = itemView.findViewById(R.id.tvGenres);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            btnLike = itemView.findViewById(R.id.btnLike);
            btnEye = itemView.findViewById(R.id.btnEye);
            uiGroup = itemView.findViewById(R.id.uiGroup);
        }
    }
}