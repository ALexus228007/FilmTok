package com.example.filmtok;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.Slider;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FilterFragment extends Fragment {

    private ChipGroup chipGroupGenres, chipGroupSelectedActors;
    private EditText etActorSearch;
    private RecyclerView rvActorSearchResults;
    private Slider sliderRating, sliderYear;
    private TextView tvRatingLabel, tvYearLabel;

    private FilterManager filterManager;
    private FavoriteActorManager favoriteActorManager;
    private AppDatabase db;
    private MainViewModel viewModel;

    private Set<String> selectedActorIds = new HashSet<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_filters, container, false);

        // Инициализация менеджеров
        db = AppDatabase.getInstance(requireContext());
        filterManager = new FilterManager(requireContext());
        favoriteActorManager = new FavoriteActorManager(requireContext());
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        // Привязка View
        etActorSearch = view.findViewById(R.id.etActorSearch);
        chipGroupSelectedActors = view.findViewById(R.id.chipGroupSelectedActors);
        rvActorSearchResults = view.findViewById(R.id.rvActorSearchResults);
        chipGroupGenres = view.findViewById(R.id.chipGroupGenres);
        sliderRating = view.findViewById(R.id.sliderRating);
        sliderYear = view.findViewById(R.id.sliderYear);
        tvRatingLabel = view.findViewById(R.id.tvRatingLabel);
        tvYearLabel = view.findViewById(R.id.tvYearLabel);

        Button btnApply = view.findViewById(R.id.btnApplyFilters);
        Button btnReset = view.findViewById(R.id.btnResetFilters);

        setupSliders();
        setupActorSearch();
        restoreSavedFilters();

        btnApply.setOnClickListener(v -> applyAndNavigate());
        btnReset.setOnClickListener(v -> resetFilters());

        return view;
    }

    private void setupSliders() {
        sliderRating.addOnChangeListener((slider, value, fromUser) ->
                tvRatingLabel.setText(getString(R.string.min_rating_label, value)));

        sliderYear.addOnChangeListener((slider, value, fromUser) ->
                tvYearLabel.setText(getString(R.string.min_year_label, (int)value)));
    }

    private void setupActorSearch() {
        rvActorSearchResults.setLayoutManager(new LinearLayoutManager(getContext()));
        etActorSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.length() >= 2) performActorSearch(query);
                else rvActorSearchResults.setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void performActorSearch(String query) {
        new Thread(() -> {
            List<Actor> results = db.movieDao().searchActors("%" + query + "%");
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (results != null && !results.isEmpty()) {
                        rvActorSearchResults.setVisibility(View.VISIBLE);
                        rvActorSearchResults.setAdapter(new ActorSearchAdapter(results, actor -> {
                            addActorToFilter(actor);
                            etActorSearch.setText("");
                            rvActorSearchResults.setVisibility(View.GONE);
                        }));
                    } else {
                        rvActorSearchResults.setVisibility(View.GONE);
                    }
                });
            }
        }).start();
    }

    private void addActorToFilter(Actor actor) {
        String idStr = String.valueOf(actor.tmdb_id);
        if (selectedActorIds.contains(idStr)) return;
        selectedActorIds.add(idStr);

        Chip chip = new Chip(getContext());
        chip.setText(actor.name);
        chip.setCloseIconVisible(true);
        chip.setTextColor(Color.WHITE);
        chip.setChipBackgroundColor(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(getContext(), R.color.chip_unselected)));
        chip.setTextColor(androidx.core.content.ContextCompat.getColor(getContext(), R.color.text_primary));

        // 1. Клик по крестику (УДАЛЕНИЕ ИЗ ФИЛЬТРА)
        chip.setOnCloseIconClickListener(v -> {
            selectedActorIds.remove(idStr);
            chipGroupSelectedActors.removeView(chip);
        });

        // 2. Клик по самому чипу/имени (ОТКРЫТИЕ ФИЛЬМОВ АКТОРА)
        chip.setOnClickListener(v -> {
            new Thread(() -> {
                List<Movie> movies = db.movieDao().getMoviesByActor(actor.tmdb_id);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (movies != null && !movies.isEmpty()) {
                            // Показываем ту же самую шторку с фильмами
                            MoviesBottomSheetFragment sheet = new MoviesBottomSheetFragment(movies, actor.name);
                            sheet.show(((androidx.appcompat.app.AppCompatActivity) getActivity()).getSupportFragmentManager(), "movies_sheet_filter");
                        } else {
                            android.widget.Toast.makeText(getContext(), "Фильмы не найдены", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }).start();
        });

        chipGroupSelectedActors.addView(chip);
    }

    private void loadGenresFromDb(Set<String> savedGenres) {
        new Thread(() -> {
            List<Genre> genres = db.movieDao().getAllGenres();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    chipGroupGenres.removeAllViews();
                    for (Genre genre : genres) {
                        Chip chip = new Chip(getContext());
                        chip.setText(genre.name);
                        chip.setCheckable(true);
                        chip.setTag(genre.id);

                        // Контрастные цвета: Красный если выбран, Темно-серый если нет
                        int[][] states = new int[][]{ new int[]{android.R.attr.state_checked}, new int[]{-android.R.attr.state_checked} };
                        int[] colors = new int[]{ Color.parseColor("#FF5252"), Color.parseColor("#333333") };
                        chip.setChipBackgroundColor(new ColorStateList(states, colors));
                        chip.setTextColor(Color.WHITE);

                        if (savedGenres.contains(String.valueOf(genre.id))) chip.setChecked(true);
                        chipGroupGenres.addView(chip);
                    }
                });
            }
        }).start();
    }

    private void restoreSavedFilters() {
        float savedRating = filterManager.getMinRating();
        int savedYear = filterManager.getMinYear();

        sliderRating.setValue(savedRating);
        sliderYear.setValue((float) savedYear);

        // ПРИНУДИТЕЛЬНО обновляем текст при открытии окна, чтобы значения сразу отобразились корректно
        tvRatingLabel.setText("Минимальный рейтинг: " + String.format(java.util.Locale.US, "%.1f", savedRating));
        tvYearLabel.setText("Минимальный год: " + savedYear);

        Set<String> savedActorIds = filterManager.getSelectedActorIds();
        if (!savedActorIds.isEmpty()) {
            new Thread(() -> {
                List<Integer> ids = new ArrayList<>();
                for (String s : savedActorIds) ids.add(Integer.parseInt(s));
                List<Actor> actors = db.movieDao().getActorsByIds(ids);
                if (getActivity() != null) getActivity().runOnUiThread(() -> {
                    for (Actor a : actors) addActorToFilter(a);
                });
            }).start();
        }
        loadGenresFromDb(filterManager.getGenreIds());
    }

    private void applyAndNavigate() {
        Set<String> selectedGenres = new HashSet<>();
        for (int i = 0; i < chipGroupGenres.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupGenres.getChildAt(i);
            if (chip.isChecked()) selectedGenres.add(chip.getTag().toString());
        }
        filterManager.saveFilters(selectedGenres, selectedActorIds, sliderRating.getValue(), (int) sliderYear.getValue());
        viewModel.clearMovies();
        if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).navigateToMain();
    }

    private void resetFilters() {
        filterManager.clearFilters();
        selectedActorIds.clear();
        chipGroupSelectedActors.removeAllViews();
        restoreSavedFilters();
        viewModel.clearMovies();
    }

    // Адаптер поиска с кнопкой лайка
    private class ActorSearchAdapter extends RecyclerView.Adapter<ActorSearchAdapter.VH> {
        List<Actor> list;
        OnActorClickListener listener;

        ActorSearchAdapter(List<Actor> list, OnActorClickListener listener) {
            this.list = list;
            this.listener = listener;
        }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            RelativeLayout layout = new RelativeLayout(p.getContext());
            layout.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
            layout.setPadding(40, 25, 40, 25);

            TextView tv = new TextView(p.getContext());
            tv.setId(View.generateViewId());
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(16);
            RelativeLayout.LayoutParams tvParams = new RelativeLayout.LayoutParams(-1, -2);
            tvParams.addRule(RelativeLayout.CENTER_VERTICAL);
            tvParams.addRule(RelativeLayout.START_OF, 999); // Отступ до звезды
            tv.setLayoutParams(tvParams);

            ImageView iv = new ImageView(p.getContext());
            iv.setId(999);
            RelativeLayout.LayoutParams ivParams = new RelativeLayout.LayoutParams(70, 70);
            ivParams.addRule(RelativeLayout.ALIGN_PARENT_END);
            ivParams.addRule(RelativeLayout.CENTER_VERTICAL);
            iv.setLayoutParams(ivParams);

            layout.addView(tv);
            layout.addView(iv);
            return new VH(layout, tv, iv);
        }

        @Override public void onBindViewHolder(@NonNull VH h, int p) {
            Actor a = list.get(p);
            h.tv.setText(a.name);
            updateStar(h.iv, a.tmdb_id);

            h.tv.setOnClickListener(v -> listener.onClick(a));
            h.iv.setOnClickListener(v -> {
                favoriteActorManager.toggleFavorite(a.tmdb_id);
                updateStar(h.iv, a.tmdb_id);
            });
        }

        private void updateStar(ImageView iv, int id) {
            // Устанавливаем иконку сердечка из ваших файлов
            iv.setImageResource(R.drawable.heart);

            if (favoriteActorManager.isFavorite(id)) {
                // Если актер в избранном: красный цвет, полная яркость
                iv.setColorFilter(Color.parseColor("#FF5252"), android.graphics.PorterDuff.Mode.SRC_IN);
                iv.setAlpha(1.0f);
            } else {
                // Если не в избранном: белый цвет, полупрозрачный (чтобы не отвлекал)
                iv.setColorFilter(Color.WHITE, android.graphics.PorterDuff.Mode.SRC_IN);
                iv.setAlpha(0.5f);
            }
        }

        @Override public int getItemCount() { return list.size(); }
        class VH extends RecyclerView.ViewHolder {
            TextView tv; ImageView iv;
            VH(View v, TextView tv, ImageView iv) { super(v); this.tv = tv; this.iv = iv; }
        }
    }
    interface OnActorClickListener { void onClick(Actor actor); }
}