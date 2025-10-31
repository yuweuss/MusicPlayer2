package com.example.msnbcghjs.musicplay;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import android.animation.ObjectAnimator;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.lang.ref.WeakReference;

public class Music_Activity extends AppCompatActivity implements View.OnClickListener {

    private SeekBar sb;
    private TextView tv_progress, tv_total, name_song;
    private ObjectAnimator animator;
    private MusicService.MusicControl musicControl;
    private boolean isUnbind = false;
    private MyServiceConn conn;
    private Intent intent1, intent2;

    private ImageButton btnPlayPause, btnPrev, btnNext;
    private ImageView ivMusic;
    private int position = 0;

    private final int[] songCovers = {
            R.drawable.music0, R.drawable.music1, R.drawable.music2,
            R.drawable.music3, R.drawable.music4, R.drawable.music5,
            R.drawable.music6, R.drawable.music7, R.drawable.music8,
            R.drawable.music9
    };

    private final String[] songNames = {
            "邓紫棋——光年之外","蔡健雅——红色高跟鞋",
            "Taylor Swift——Love Story","ZERO-1","ZIO",
            "DECADE","迷失幻境 - IN-K&王忻辰",
            "扑空 - 南栖&将门","晴天 - 周杰伦","忘川彼岸 - 零一九零贰"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music);

        intent1 = getIntent();
        position = Integer.parseInt(intent1.getStringExtra("position"));

        init();
    }

    private void init() {
        tv_progress = findViewById(R.id.tv_progress);
        tv_total = findViewById(R.id.tv_total);
        sb = findViewById(R.id.sb);
        name_song = findViewById(R.id.song_name);
        ivMusic = findViewById(R.id.iv_music);

        btnPlayPause = findViewById(R.id.btn_play_pause);
        btnPrev = findViewById(R.id.btn_prev);
        btnNext = findViewById(R.id.btn_next);

        findViewById(R.id.btn_exit).setOnClickListener(this);
        btnPlayPause.setOnClickListener(this);
        btnPrev.setOnClickListener(this);
        btnNext.setOnClickListener(this);

        updateSongInfo();

        // 绑定服务
        intent2 = new Intent(this, MusicService.class);
        conn = new MyServiceConn();
        bindService(intent2, conn, BIND_AUTO_CREATE);

        animator = ObjectAnimator.ofFloat(ivMusic, "rotation", 0f, 360f);
        animator.setDuration(10000);
        animator.setInterpolator(new LinearInterpolator());
        animator.setRepeatCount(ObjectAnimator.INFINITE);

        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @RequiresApi(api = Build.VERSION_CODES.KITKAT)
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && musicControl != null) {
                    musicControl.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void updateSongInfo() {
        name_song.setText(songNames[position]);
        ivMusic.setImageResource(songCovers[position]);
    }

    private final MyHandler handler = new MyHandler(this);

    private static class MyHandler extends Handler {
        private final WeakReference<Music_Activity> activityRef;
        MyHandler(Music_Activity activity) { activityRef = new WeakReference<>(activity); }

        @Override
        public void handleMessage(Message msg) {
            Music_Activity activity = activityRef.get();
            if (activity != null) {
                Bundle bundle = msg.getData();
                int duration = bundle.getInt("duration");
                int currentPosition = bundle.getInt("currentPosition");
                int songIndex = bundle.getInt("songIndex");

                activity.sb.setMax(duration);
                activity.sb.setProgress(currentPosition);
                activity.tv_total.setText(activity.formatTime(duration));
                activity.tv_progress.setText(activity.formatTime(currentPosition));

                // 同步歌曲索引，更新封面和名字
                if (activity.position != songIndex) {
                    activity.position = songIndex;
                    activity.updateSongInfo();
                }

                // 更新播放/暂停按钮状态
                if (activity.musicControl != null) {
                    if (activity.musicControl.isPlaying()) {
                        activity.btnPlayPause.setImageResource(R.drawable.ic_pause_modern);
                        if (!activity.animator.isStarted()) activity.animator.start();
                        else if (activity.animator.isPaused()) activity.animator.resume();
                    } else {
                        activity.btnPlayPause.setImageResource(R.drawable.ic_play_modern);
                        if (activity.animator.isStarted() && !activity.animator.isPaused())
                            activity.animator.pause();
                    }
                }
            }
        }
    }

    private String formatTime(int ms) {
        int minute = ms / 1000 / 60;
        int second = ms / 1000 % 60;
        return String.format("%02d:%02d", minute, second);
    }

    class MyServiceConn implements ServiceConnection {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            musicControl = (MusicService.MusicControl) service;
            musicControl.setHandler(handler);
            MusicServiceSingleton.setMusicControl(musicControl);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) { }
    }

    private void unbindServiceIfNeeded() {
        if (!isUnbind) {
            if (musicControl != null) musicControl.pausePlay();
            unbindService(conn);
            isUnbind = true;
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btn_play_pause) togglePlayPause();
        else if (id == R.id.btn_prev) playPrevSong();
        else if (id == R.id.btn_next) playNextSong();
        else if (id == R.id.btn_exit) {
            unbindServiceIfNeeded();
            finish();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private void playPrevSong() {
        if (musicControl != null) musicControl.playPrevSong();
    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private void playNextSong() {
        if (musicControl != null) musicControl.playNextSong();
    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private void togglePlayPause() {
        if (musicControl == null) return;

        if (musicControl.isPlaying()) musicControl.pausePlay();
        else {
            if (!musicControl.isInitialized()) musicControl.play(position);
            else musicControl.continuePlay();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (musicControl != null) {
            musicControl.release();
        }
        if (!isUnbind) {
            unbindService(conn);
            isUnbind = true;
        }
    }}

