package com.example.filmtok;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.List;

@Entity(tableName = "movies")
public class Movie {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "tmdb_id")
    public Integer tmdb_id; // Используем Integer вместо int, чтобы соответствовать Found: notNull=false

    public String title;
    public String original_title;
    public Integer year;
    public String country;
    public String age_rating;
    public String description;
    public String poster_path;
    public Double rating;
    public Integer duration;
    @Ignore
    public List<String> genreNames;
    @Ignore
    public List<Actor> actors;
}