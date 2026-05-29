package com.example.filmtok;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import java.util.List;

public class CastBottomSheetFragment extends BottomSheetDialogFragment {

    private List<Actor> actorList;

    public CastBottomSheetFragment(List<Actor> actors) {
        this.actorList = actors;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_cast, container, false);
        RecyclerView rv = view.findViewById(R.id.rvCast);
        rv.setAdapter(new ActorAdapter(actorList));
        return view;
    }

    // Тема для темного фона BottomSheet (опционально)
    @Override
    public int getTheme() {
        return R.style.CustomBottomSheetDialog;
    }
}