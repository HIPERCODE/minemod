package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;

public class BreakBlockProgress implements Action {
    public BreakBlockProgress(RecordingFiles.Reader reader) {}
    public Result execute(PlayingContext ctx) { return Result.OK; }
} 