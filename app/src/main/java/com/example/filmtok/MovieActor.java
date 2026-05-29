package com.example.filmtok;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(
        tableName = "movie_actors",
        primaryKeys = {"movie_id", "actor_id"},
        foreignKeys = {
                @ForeignKey(
                        entity = Movie.class,
                        parentColumns = "tmdb_id",
                        childColumns = "movie_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Actor.class,
                        parentColumns = "tmdb_id", // Убедись, что в Actor.java первичный ключ называется именно tmdb_id
                        childColumns = "actor_id",
                        onDelete = ForeignKey.CASCADE
                )
        }
)
public class MovieActor {
    @NonNull
    public Integer movie_id;

    @NonNull
    public Integer actor_id;

    // Добавляем эти поля, так как они есть в твоем sqlite файле
    public String character_name;

    public Integer ordering;
}