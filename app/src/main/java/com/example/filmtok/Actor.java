package com.example.filmtok;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "actors")
public class Actor {
    @PrimaryKey
    @NonNull
    // Используем Integer вместо int, чтобы соответствовать схеме в .db файле
    public Integer tmdb_id;

    public String name;
    public String photo_path;
}