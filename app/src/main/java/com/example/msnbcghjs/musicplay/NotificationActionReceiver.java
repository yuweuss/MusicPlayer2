package com.example.msnbcghjs.musicplay;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class NotificationActionReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        MusicService.MusicControl control = MusicServiceSingleton.getMusicControl();
        if (control == null) return;

        String action = intent.getAction();
        switch (action) {
            case "ACTION_PLAY_PAUSE":
                if (control.isPlaying()) control.pausePlay();
                else control.continuePlay();
                break;
            case "ACTION_NEXT":
                control.playNextSong();
                break;
            case "ACTION_PREV":
                control.playPrevSong();
                break;
        }
    }
}
