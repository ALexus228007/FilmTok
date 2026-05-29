package com.example.filmtok;

import androidx.room.Dao;
import androidx.room.Query;
import java.util.List;

@Dao
public interface MovieDao {

    // 1. Получение всех жанров для фильтров (в алфавитном порядке)
    @Query("SELECT * FROM genres ORDER BY name ASC")
    List<Genre> getAllGenres();

    // 2. Получение конкретного фильма по ID (для экрана Избранное)
    @Query("SELECT * FROM movies WHERE tmdb_id = :id LIMIT 1")
    Movie getMovieById(int id);

    // 3. ГЛАВНЫЙ ЗАПРОС ЛЕНТЫ (TikTok-style: Случайный порядок)
    // Мы считаем score, чтобы подходящие под фильтры фильмы были выше,
    // но внутри этих групп используем RANDOM() для разнообразия.
    @Query("SELECT *, " +
            "( (CASE WHEN :hasGenres = 1 AND tmdb_id IN (SELECT movie_id FROM movie_genres WHERE genre_id IN (:genreIds)) THEN 1 ELSE 0 END) + " +
            "  (CASE WHEN :hasActors = 1 AND tmdb_id IN (SELECT movie_id FROM movie_actors WHERE actor_id IN (:actorIds)) THEN 2 ELSE 0 END) ) AS score " +
            "FROM movies " +
            "WHERE rating >= :minRating " +
            "AND year >= :minYear " +
            "AND tmdb_id NOT IN (:excludeIds) " + // ИСКЛЮЧАЕМ УЖЕ ПОКАЗАННЫЕ
            "AND (" +
            "  (:hasGenres = 0 AND :hasActors = 0) OR " +
            "  (:hasGenres = 1 AND tmdb_id IN (SELECT movie_id FROM movie_genres WHERE genre_id IN (:genreIds))) OR " +
            "  (:hasActors = 1 AND tmdb_id IN (SELECT movie_id FROM movie_actors WHERE actor_id IN (:actorIds)))" +
            ") " +
            "ORDER BY score DESC, RANDOM() " +
            "LIMIT :limit") // ЗАГРУЖАЕМ ТОЛЬКО ПАЧКУ
    List<Movie> getFilteredMoviesPaged(
            List<Integer> genreIds, int hasGenres,
            List<Integer> actorIds, int hasActors,
            float minRating, int minYear,
            List<Integer> excludeIds, int limit);

    // 4. Получение названий жанров для карточки фильма
    @Query("SELECT name FROM genres " +
            "INNER JOIN movie_genres ON genres.id = movie_genres.genre_id " +
            "WHERE movie_genres.movie_id = :movieId")
    List<String> getGenresForMovie(int movieId);

    // 5. Получение списка актеров для конкретного фильма (для BottomSheet)
    @Query("SELECT * FROM actors " +
            "INNER JOIN movie_actors ON actors.tmdb_id = movie_actors.actor_id " +
            "WHERE movie_actors.movie_id = :movieId " +
            "ORDER BY movie_actors.ordering ASC")
    List<Actor> getActorsForMovie(int movieId);

    // 6. БЫСТРЫЙ ПОИСК АКТЕРОВ (для экрана фильтров)
    // Ограничено 5 результатами для чистоты интерфейса
    @Query("SELECT * FROM actors WHERE LOWER(name) LIKE LOWER(:query) LIMIT 5")
    List<Actor> searchActors(String query);

    // 7. ПОЛУЧЕНИЕ АКТЕРОВ ПО ID (для экрана Любимые актеры)
    @Query("SELECT * FROM actors WHERE tmdb_id IN (:ids)")
    List<Actor> getActorsByIds(List<Integer> ids);

    // 8. Получение фильмов, в которых играл конкретный актер
    @Query("SELECT movies.* FROM movies " +
            "INNER JOIN movie_actors ON movies.tmdb_id = movie_actors.movie_id " +
            "WHERE movie_actors.actor_id = :actorId " +
            "ORDER BY movies.year DESC")
    List<Movie> getMoviesByActor(int actorId);
}