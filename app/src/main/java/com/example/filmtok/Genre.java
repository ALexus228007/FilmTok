package com.example.filmtok;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "genres")
public class Genre {
    @PrimaryKey
    @NonNull
    // Важно: Integer (объект) вместо int (примитив) позволяет полю быть null в глазах Room
    public Integer id;

    public String name;
}