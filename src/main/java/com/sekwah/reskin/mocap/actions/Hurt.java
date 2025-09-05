package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;

public class Hurt implements Action {
    public Hurt(RecordingFiles.Reader reader) {}
    public Result execute(PlayingContext ctx) { return Result.OK; }
} 