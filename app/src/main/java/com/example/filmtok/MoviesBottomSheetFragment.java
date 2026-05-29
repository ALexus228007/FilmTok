package com.example.filmtok;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import java.util.List;

public class MoviesBottomSheetFragment extends BottomSheetDialogFragment {

    private List<Movie> movieList;
    private String actorName;

    public MoviesBottomSheetFragment(List<Movie> movies, String actorName) {
        this.movieList = movies;
        this.actorName = actorName;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_movies, container, false);

        TextView tvTitle = view.findViewById(R.id.tvMoviesActorName);
        // Используем getString с аргументом
        tvTitle.setText(getString(R.string.movies_by_actor, actorName));

        RecyclerView rv = view.findViewById(R.id.rvMoviesGrid);
        rv.setAdapter(new MovieGridAdapter(movieList));

        return view;
    }

    @Override
    public int getTheme() {
        return R.style.CustomBottomSheetDialog;
    }
}