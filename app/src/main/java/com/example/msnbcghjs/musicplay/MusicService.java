package com.example.msnbcghjs.musicplay;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Bundle;

import androidx.core.app.NotificationCompat;

import java.util.Timer;
import java.util.TimerTask;

public class MusicService extends Service {

    private MediaPlayer player;
    private Timer timer;
    private boolean isInitialized = false;
    private final int NOTIFICATION_ID = 1;
    private final String CHANNEL_ID = "music_channel";

    private int songIndex = 0;
    private String[] songNames = {
            "邓紫棋——光年之外","蔡健雅——红色高跟鞋",
            "Taylor Swift——Love Story","ZERO-1","ZIO",
            "DECADE","迷失幻境 - IN-K&王忻辰",
            "扑空 - 南栖&将门","晴天 - 周杰伦","忘川彼岸 - 零一九零贰"
    };

    private MusicControl musicControl;

    @Override
    public IBinder onBind(Intent intent) {
        return musicControl;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        player = new MediaPlayer();
        musicControl = new MusicControl();
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    "Music Playback", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Music player controls");
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private Notification buildNotification() {
        Intent intent = new Intent(this, Music_Activity.class);
        intent.putExtra("position", String.valueOf(songIndex));
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent playIntent = new Intent(this, MusicService.class);
        playIntent.setAction("ACTION_PLAY_PAUSE");
        PendingIntent playPending = PendingIntent.getService(this, 0, playIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent nextIntent = new Intent(this, MusicService.class);
        nextIntent.setAction("ACTION_NEXT");
        PendingIntent nextPending = PendingIntent.getService(this, 1, nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent prevIntent = new Intent(this, MusicService.class);
        prevIntent.setAction("ACTION_PREV");
        PendingIntent prevPending = PendingIntent.getService(this, 2, prevIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(songNames[songIndex])
                .setContentText(player != null && player.isPlaying() ? "正在播放" : "已暂停")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(pendingIntent)
                .addAction(android.R.drawable.ic_media_previous, "上一首", prevPending)
                .addAction(player != null && player.isPlaying() ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play,
                        player != null && player.isPlaying() ? "暂停" : "播放", playPending)
                .addAction(android.R.drawable.ic_media_next, "下一首", nextPending)
                .setOngoing(player != null && player.isPlaying())
                .build();
    }

    private void startForegroundNotification() {
        startForeground(NOTIFICATION_ID, buildNotification());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            if (musicControl != null) {
                switch (action) {
                    case "ACTION_PLAY_PAUSE":
                        if (musicControl.isPlaying()) musicControl.pausePlay();
                        else musicControl.continuePlay();
                        startForegroundNotification();
                        break;
                    case "ACTION_NEXT":
                        musicControl.playNextSong();
                        startForegroundNotification();
                        break;
                    case "ACTION_PREV":
                        musicControl.playPrevSong();
                        startForegroundNotification();
                        break;
                }
            }
        }
        return START_STICKY;
    }

    public class MusicControl extends Binder {
        private Handler handler;

        public void setHandler(Handler h) { handler = h; }

        public void play(final int i) {
            songIndex = i;

            try {
                if (player != null) {
                    if (player.isPlaying()) player.stop();
                    player.reset();
                } else player = new MediaPlayer();

                int resId = getResIdByPosition(i);
                player = MediaPlayer.create(MusicService.this, resId);
                if (player != null) {
                    isInitialized = true;
                    player.start();
                    startForegroundNotification();

                    player.setOnCompletionListener(mp -> playNextSong());

                    startTimer();
                }
            } catch (Exception e) { e.printStackTrace(); }
        }

        public void pausePlay() {
            if (player != null && player.isPlaying()) {
                player.pause();
                startForegroundNotification();
            }
        }

        public void continuePlay() {
            if (player != null) {
                player.start();
                startForegroundNotification();
            }
        }

        public void playNextSong() {
            songIndex = (songIndex + 1) % songNames.length;
            play(songIndex);
        }

        public void playPrevSong() {
            songIndex = (songIndex - 1 + songNames.length) % songNames.length;
            play(songIndex);
        }

        public boolean isPlaying() { return player != null && player.isPlaying(); }

        public boolean isInitialized() { return isInitialized; }

        public void seekTo(int progress) { if (player != null) player.seekTo(progress); }

        public void release() {
            if (timer != null) {
                timer.cancel();
                timer = null;
            }
            if (player != null) {
                if (player.isPlaying()) player.stop();
                player.release();
                player = null;
            }
            isInitialized = false;
            stopForeground(true);
            stopSelf();
        }

        private void startTimer() {
            if (timer != null) timer.cancel();  // 先取消之前的
            timer = new Timer();
            TimerTask task = new TimerTask() {
                @Override
                public void run() {
                    if (player == null || handler == null) return;

                    int duration = player.getDuration();
                    int currentPosition = player.getCurrentPosition();

                    Message msg = handler.obtainMessage();
                    Bundle bundle = new Bundle();
                    bundle.putInt("duration", duration);
                    bundle.putInt("currentPosition", currentPosition);
                    bundle.putInt("songIndex", songIndex);
                    msg.setData(bundle);
                    handler.sendMessage(msg);
                }
            };
            timer.schedule(task, 0, 500);
        }

        private int getResIdByPosition(int i) {
            switch (i) {
                case 0: return R.raw.music0;
                case 1: return R.raw.music1;
                case 2: return R.raw.music2;
                case 3: return R.raw.music3;
                case 4: return R.raw.music4;
                case 5: return R.raw.music5;
                case 6: return R.raw.music6;
                case 7: return R.raw.music7;
                case 8: return R.raw.music8;
                case 9: return R.raw.music9;
                default: return R.raw.music0;
            }
        }
    }
}
