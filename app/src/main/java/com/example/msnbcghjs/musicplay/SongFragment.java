package com.example.msnbcghjs.musicplay;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import java.util.Arrays;
import java.util.List;

public class SongFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_song, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.recycler_songs);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        SongAdapter adapter = new SongAdapter(getSampleSongs());
        recyclerView.setAdapter(adapter);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        return view;
    }

    private List<String> getSampleSongs() {
        return Arrays.asList(
                "Music0", "Music1", "Music2", "Music3", "Music4",
                "Music5", "Music6", "Music7", "Music8", "Music9"
        );
    }
}
