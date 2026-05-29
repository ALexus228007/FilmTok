package com.example.filmtok;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Filter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsFragment extends Fragment {

    private AppSettingsManager settingsManager;
    private final String[] languages = {"Русский", "English"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);
        settingsManager = new AppSettingsManager(requireContext());

        // 1. Настройка выпадающего списка языков с отключенной фильтрацией
        NoFilterAdapter<String> adapter = new NoFilterAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, languages);

        AutoCompleteTextView autoComplete = view.findViewById(R.id.autoCompleteLanguage);
        autoComplete.setAdapter(adapter);

        // Устанавливаем текущий язык (false отключает фильтрацию при первом показе)
        String currentLang = settingsManager.isEnglishLanguage() ? languages[1] : languages[0];
        autoComplete.setText(currentLang, false);

        autoComplete.setOnItemClickListener((parent, v, position, id) -> {
            // Находим выбранную строку, чтобы не зависеть от позиции после фильтрации
            String selected = (String) parent.getItemAtPosition(position);
            boolean isEn = selected.equals("English");

            if (isEn != settingsManager.isEnglishLanguage()) {
                settingsManager.setEnglishLanguage(isEn);
                String langCode = isEn ? "en" : "ru";
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langCode));
            }
        });

        // 2. Настройка темы
        SwitchMaterial switchTheme = view.findViewById(R.id.switchTheme);
        switchTheme.setChecked(settingsManager.isDarkMode());

        switchTheme.setOnClickListener(v -> {
            boolean isChecked = switchTheme.isChecked();
            settingsManager.setDarkMode(isChecked);

            // Убираем фокус, чтобы меню не открывалось при пересоздании активности
            autoComplete.clearFocus();

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // 3. Очистка избранного
        view.findViewById(R.id.btnClearFavorites).setOnClickListener(v -> {
            requireContext().getSharedPreferences("Favorites", 0).edit().clear().apply();
            requireContext().getSharedPreferences("FavoriteActors", 0).edit().clear().apply();
            Toast.makeText(getContext(), R.string.favorites_cleared, Toast.LENGTH_SHORT).show();
        });

        return view;
    }

    /**
     * Специальный адаптер, который игнорирует фильтрацию.
     * Это решает проблему "остается только один элемент в списке".
     */
    private static class NoFilterAdapter<T> extends ArrayAdapter<T> {
        private final T[] items;

        public NoFilterAdapter(Context context, int resource, T[] objects) {
            super(context, resource, objects);
            this.items = objects;
        }

        @NonNull
        @Override
        public Filter getFilter() {
            return new Filter() {
                @Override
                protected FilterResults performFiltering(CharSequence constraint) {
                    FilterResults results = new FilterResults();
                    results.values = items;
                    results.count = items.length;
                    return results;
                }

                @Override
                protected void publishResults(CharSequence constraint, FilterResults results) {
                    notifyDataSetChanged();
                }
            };
        }
    }
}