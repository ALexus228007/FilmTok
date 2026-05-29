package com.example.filmtok;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(
        tableName = "movie_genres",
        primaryKeys = {"movie_id", "genre_id"},
        foreignKeys = {
                @ForeignKey(
                        entity = Movie.class,
                        parentColumns = "tmdb_id",
                        childColumns = "movie_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Genre.class,
                        parentColumns = "id",
                        childColumns = "genre_id",
                        onDelete = ForeignKey.CASCADE
                )
        }
)
public class MovieGenre {
    @NonNull
    public Integer movie_id;

    @NonNull
    public Integer genre_id;
}