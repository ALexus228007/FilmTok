package com.example.filmtok;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class MainFragment extends Fragment {

    private ViewPager2 viewPager;
    private MovieAdapter adapter;
    private MainViewModel viewModel;
    private AppDatabase db;
    private TextView tvEmptyState;

    private boolean isLoading = false;
    private final int PAGE_SIZE = 10;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_main, container, false);

        // 1. Инициализация View
        viewPager = view.findViewById(R.id.viewPager);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);

        viewPager.setOrientation(ViewPager2.ORIENTATION_VERTICAL);
        // Увеличиваем лимит страниц в памяти, чтобы скролл был плавнее
        viewPager.setOffscreenPageLimit(3);

        db = AppDatabase.getInstance(requireContext());

        // ВАЖНО: берем ViewModel с привязкой к Activity (requireActivity),
        // чтобы данные сохранялись при переключении фрагментов
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        // 2. Наблюдаем за списком фильмов
        viewModel.getMoviesData().observe(getViewLifecycleOwner(), movies -> {
            if (movies != null && !movies.isEmpty()) {
                tvEmptyState.setVisibility(View.GONE);
                viewPager.setVisibility(View.VISIBLE);

                if (adapter == null) {
                    adapter = new MovieAdapter(movies, false); // false = полный экран
                    viewPager.setAdapter(adapter);

                    // ВОССТАНОВЛЕНИЕ ПОЗИЦИИ
                    // Если во ViewModel сохранена позиция больше 0, перемещаемся к ней
                    int savedPosition = viewModel.getCurrentPosition();
                    if (savedPosition > 0 && savedPosition < movies.size()) {
                        // false означает мгновенный переход без анимации прокрутки
                        viewPager.setCurrentItem(savedPosition, false);
                    }
                } else {
                    adapter.setMovies(movies);
                }
            } else if (movies != null && movies.isEmpty() && !isLoading) {
                tvEmptyState.setVisibility(View.VISIBLE);
                viewPager.setVisibility(View.GONE);
            }
        });

        // 3. Слушатель изменения страниц
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);

                // СОХРАНЕНИЕ ПОЗИЦИИ: записываем текущий индекс во ViewModel
                viewModel.setCurrentPosition(position);

                // Пагинация (подгрузка новых фильмов за 3 страницы до конца)
                List<Movie> currentList = viewModel.getMoviesData().getValue();
                if (currentList != null && !isLoading) {
                    if (position >= currentList.size() - 3) {
                        loadMovies();
                    }
                }
            }
        });

        // Если данных еще нет, запускаем первую загрузку
        if (viewModel.getMoviesData().getValue() == null || viewModel.getMoviesData().getValue().isEmpty()) {
            loadMovies();
        }

        return view;
    }

    private void loadMovies() {
        if (isLoading) return;
        isLoading = true;

        new Thread(() -> {
            FilterManager fm = new FilterManager(requireContext());

            // Собираем ID уже загруженных фильмов, чтобы не дублировать
            List<Integer> excludeIds = new ArrayList<>();
            List<Movie> currentMovies = viewModel.getMoviesData().getValue();
            if (currentMovies != null) {
                for (Movie m : currentMovies) excludeIds.add(m.tmdb_id);
            }
            if (excludeIds.isEmpty()) excludeIds.add(-1);

            // Получаем фильтры жанров
            Set<String> genreIdsSet = fm.getGenreIds();
            List<Integer> genreIds = new ArrayList<>();
            for (String s : genreIdsSet) genreIds.add(Integer.parseInt(s));

            // Получаем фильтры актеров
            Set<String> actorIdsSet = fm.getSelectedActorIds();
            List<Integer> actorIds = new ArrayList<>();
            for (String s : actorIdsSet) actorIds.add(Integer.parseInt(s));

            // Запрос к БД с учетом фильтров и пагинации
            List<Movie> nextBatch = db.movieDao().getFilteredMoviesPaged(
                    genreIds, genreIds.isEmpty() ? 0 : 1,
                    actorIds, actorIds.isEmpty() ? 0 : 1,
                    fm.getMinRating(), fm.getMinYear(),
                    excludeIds, PAGE_SIZE
            );

            // Подгружаем детали для каждого фильма (жанры и актеры)
            if (nextBatch != null && !nextBatch.isEmpty()) {
                for (Movie movie : nextBatch) {
                    movie.genreNames = db.movieDao().getGenresForMovie(movie.tmdb_id);
                    movie.actors = db.movieDao().getActorsForMovie(movie.tmdb_id);
                }
            }

            // Обновляем UI в главном потоке
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (nextBatch != null && !nextBatch.isEmpty()) {
                        viewModel.addMovies(nextBatch);
                        tvEmptyState.setVisibility(View.GONE);
                        viewPager.setVisibility(View.VISIBLE);
                    } else {
                        List<Movie> currentData = viewModel.getMoviesData().getValue();
                        if (currentData == null || currentData.isEmpty()) {
                            tvEmptyState.setVisibility(View.VISIBLE);
                            viewPager.setVisibility(View.GONE);
                        }
                    }
                    isLoading = false;
                });
            }
        }).start();
    }
}