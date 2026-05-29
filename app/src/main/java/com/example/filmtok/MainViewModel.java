package com.example.filmtok;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import java.util.List;

public class MainViewModel extends ViewModel {
    private MutableLiveData<List<Movie>> moviesData = new MutableLiveData<>(new ArrayList<>());

    // НОВОЕ: Хранение текущей позиции
    private int currentPosition = 0;

    public MutableLiveData<List<Movie>> getMoviesData() {
        return moviesData;
    }

    public void addMovies(List<Movie> newMovies) {
        List<Movie> currentList = moviesData.getValue();
        if (currentList == null) currentList = new ArrayList<>();

        List<Movie> updatedList = new ArrayList<>(currentList);
        updatedList.addAll(newMovies);
        moviesData.setValue(updatedList);
    }

    public void clearMovies() {
        moviesData.setValue(new ArrayList<>());
        currentPosition = 0; // Сбрасываем при сбросе фильтров
    }

    // НОВОЕ: Геттер и сеттер для позиции
    public int getCurrentPosition() {
        return currentPosition;
    }

    public void setCurrentPosition(int position) {
        this.currentPosition = position;
    }
}