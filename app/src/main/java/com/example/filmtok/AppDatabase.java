package com.example.filmtok;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// Указываем все 5 таблиц, которые мы описали ранее
@Database(entities = {
        Movie.class,
        Genre.class,
        Actor.class,
        MovieGenre.class,
        MovieActor.class
}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    // Подключаем наш интерфейс запросов
    public abstract MovieDao movieDao();

    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "movies.db")
                    // ВАЖНО: Указываем Room взять готовый файл из assets
                    .createFromAsset("movies.db")
                    // Если ты изменишь структуру БД (версию), Room удалит старую и создаст новую
                    .fallbackToDestructiveMigration()
                    // Пока разрешаем запросы в основном потоке для тестирования.
                    // В будущем перенесем в фоновый поток.
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}