package com.example.msnbcghjs.musicplay;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * SongAdapter - 支持点击回调与点击放大动画（自动回弹）
 */
public class SongAdapter extends RecyclerView.Adapter<SongAdapter.ViewHolder> {

    private final List<String> songs;
    private OnSongClickListener listener;

    public SongAdapter(List<String> list) {
        songs = list;
    }

    // 外部可以设置点击监听（用于触发播放等操作）
    public void setOnSongClickListener(OnSongClickListener l) {
        this.listener = l;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_song_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String name = songs.get(position);
        holder.songName.setText(name);

        // 绑定点击事件：放大 -> 回弹，同时通过回调告诉外部哪个位置被点了
        holder.itemView.setOnClickListener(v -> {
            v.animate()
                    .scaleX(1.05f)
                    .scaleY(1.05f)
                    .setDuration(120)
                    .withEndAction(() -> v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(120)
                            .start())
                    .start();

            if (listener != null) {
                listener.onSongClick(position, name);
            }
        });
    }

    @Override
    public int getItemCount() {
        return songs == null ? 0 : songs.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView songName;
        ViewHolder(View itemView) {
            super(itemView);
            songName = itemView.findViewById(R.id.tv_song_name);
        }
    }

    // 点击回调接口
    public interface OnSongClickListener {
        void onSongClick(int position, String title);
    }
}
