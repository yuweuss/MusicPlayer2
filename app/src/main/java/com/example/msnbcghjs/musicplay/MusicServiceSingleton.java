package com.example.msnbcghjs.musicplay;

public class MusicServiceSingleton {
    private static MusicService.MusicControl musicControl;

    public static void setMusicControl(MusicService.MusicControl control) {
        musicControl = control;
    }

    public static MusicService.MusicControl getMusicControl() {
        return musicControl;
    }
}
