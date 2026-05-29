package com.example.filmtok;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.util.List;

public class ActorAdapter extends RecyclerView.Adapter<ActorAdapter.ActorViewHolder> {

    private List<Actor> actors;
    private FavoriteActorManager favoriteActorManager;

    public ActorAdapter(List<Actor> actors) {
        this.actors = actors;
    }

    @NonNull
    @Override
    public ActorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_actor, parent, false);
        view.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        favoriteActorManager = new FavoriteActorManager(parent.getContext());
        return new ActorViewHolder(view);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onBindViewHolder(@NonNull ActorViewHolder holder, int position) {
        Actor actor = actors.get(position);

        holder.tvName.setText(actor.name);

        String photoUrl = "https://www.themoviedb.org/t/p/w185" + actor.photo_path;
        Glide.with(holder.itemView.getContext())
                .load(photoUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.actor_placeholder)
                .error(R.drawable.actor_placeholder)
                .into(holder.ivPhoto);

        updateHeartStatus(holder, actor.tmdb_id);

        // Детектор жестов: двойной тап = лайк, одинарный = фильмы актера
        GestureDetector gestureDetector = new GestureDetector(holder.itemView.getContext(),
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDoubleTap(@NonNull MotionEvent e) {
                        favoriteActorManager.toggleFavorite(actor.tmdb_id);
                        updateHeartStatus(holder, actor.tmdb_id);
                        return true;
                    }

                    @Override
                    public boolean onSingleTapConfirmed(@NonNull MotionEvent e) {
                        Context context = holder.itemView.getContext();
                        // ИСПОЛЬЗУЕМ НАШ НОВЫЙ МЕТОД РАСПАКОВКИ КОНТЕКСТА
                        AppCompatActivity activity = getActivityFromContext(context);

                        if (activity != null) {
                            new Thread(() -> {
                                AppDatabase db = AppDatabase.getInstance(activity);
                                List<Movie> movies = db.movieDao().getMoviesByActor(actor.tmdb_id);

                                activity.runOnUiThread(() -> {
                                    if (movies != null && !movies.isEmpty()) {
                                        MoviesBottomSheetFragment sheet = new MoviesBottomSheetFragment(movies, actor.name);
                                        sheet.show(activity.getSupportFragmentManager(), "movies_sheet");
                                    } else {
                                        Toast.makeText(activity, "Фильмы не найдены", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }).start();
                        }
                        return true;
                    }
                });

        holder.itemView.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return true;
        });

        holder.ivFavorite.setOnClickListener(v -> {
            favoriteActorManager.toggleFavorite(actor.tmdb_id);
            updateHeartStatus(holder, actor.tmdb_id);
        });
    }

    private void updateHeartStatus(ActorViewHolder holder, int actorId) {
        Context context = holder.itemView.getContext();
        holder.ivFavorite.setImageResource(R.drawable.heart);
        if (favoriteActorManager.isFavorite(actorId)) {
            holder.ivFavorite.setColorFilter(androidx.core.content.ContextCompat.getColor(context, R.color.accent_color), android.graphics.PorterDuff.Mode.SRC_IN);
            holder.ivFavorite.setAlpha(1.0f);
        } else {
            holder.ivFavorite.setColorFilter(androidx.core.content.ContextCompat.getColor(context, R.color.text_primary), android.graphics.PorterDuff.Mode.SRC_IN);
            holder.ivFavorite.setAlpha(0.6f);
        }
    }

    /**
     * СПЕЦИАЛЬНЫЙ МЕТОД ДЛЯ BOTTOM SHEET
     * Извлекает базовую AppCompatActivity, даже если список находится внутри всплывающего окна (Dialog/BottomSheet)
     */
    private AppCompatActivity getActivityFromContext(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof AppCompatActivity) {
                return (AppCompatActivity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    @Override
    public int getItemCount() {
        return actors != null ? actors.size() : 0;
    }

    static class ActorViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto, ivFavorite;
        TextView tvName;

        public ActorViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivActorPhoto);
            ivFavorite = itemView.findViewById(R.id.ivActorFavorite);
            tvName = itemView.findViewById(R.id.tvActorName);
        }
    }
}