package com.example.filmtok;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private AppSettingsManager settingsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 1. Инициализируем менеджер настроек
        settingsManager = new AppSettingsManager(this);

        // 2. Применяем тему (Темная/Светлая)
        if (settingsManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        // 3. Применяем язык (RU/EN)
        String langCode = settingsManager.isEnglishLanguage() ? "en" : "ru";
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langCode));

        super.onCreate(savedInstanceState);

        // 4. Устанавливаем макет
        setContentView(R.layout.activity_main);

        // 5. Инициализируем системное скрытие кнопок навигации
        hideSystemUI();

        bottomNav = findViewById(R.id.bottom_navigation);

        // 6. Обработка нажатий в нижнем меню
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_settings) {
                selectedFragment = new SettingsFragment();
            } else if (id == R.id.nav_favorites) {
                selectedFragment = new FavoriteFragment();
            } else if (id == R.id.nav_main) {
                selectedFragment = new MainFragment();
            } else if (id == R.id.nav_filters) {
                selectedFragment = new FilterFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });

        // 7. При первом запуске открываем фильтры
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_filters);
        }
    }

    /**
     * Метод для скрытия системных кнопок навигации (Иммерсивный режим)
     */
    private void hideSystemUI() {
        // Оставляем TRUE, чтобы BottomNavigationView не перекрывался кнопками системы
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());

        // Скрываем только системные кнопки навигации (назад, домой, меню)
        controller.hide(WindowInsetsCompat.Type.navigationBars());

        // Кнопки появляются при свайпе и исчезают сами
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }

    /**
     * Перескрывать системные кнопки при возврате в приложение
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUI();
        }
    }

    /**
     * Метод для перехода на главный фрагмент (вызывается из FilterFragment)
     */
    public void navigateToMain() {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_main);
        }
    }
}