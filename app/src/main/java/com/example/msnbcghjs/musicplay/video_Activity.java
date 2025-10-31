package com.example.msnbcghjs.musicplay;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class video_Activity extends AppCompatActivity {

    private PlayerView playerView;
    private ExoPlayer player;
    private ImageView ivPlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 全屏沉浸模式
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        setContentView(R.layout.activity_video);

        playerView = findViewById(R.id.player_view);
        ivPlay = findViewById(R.id.bt_play);

        // 创建 ExoPlayer
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        // 获取视频序号，默认 1
        String position = getIntent().getStringExtra("position");
        if (position == null) position = "1";

        // 本地视频路径
        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/raw/video" + position);
        MediaItem mediaItem = MediaItem.fromUri(videoUri);
        player.setMediaItem(mediaItem);
        player.prepare();

        // 点击播放/暂停
        ivPlay.setOnClickListener(v -> togglePlayPause());

        // 播放状态监听
        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_ENDED) {
                    ivPlay.setImageResource(android.R.drawable.ic_media_play);
                    ivPlay.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void togglePlayPause() {
        if (player.isPlaying()) {
            player.pause();
            ivPlay.setImageResource(android.R.drawable.ic_media_play);
            ivPlay.setVisibility(View.VISIBLE);
        } else {
            player.play();
            ivPlay.setImageResource(android.R.drawable.ic_media_pause);
            ivPlay.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
