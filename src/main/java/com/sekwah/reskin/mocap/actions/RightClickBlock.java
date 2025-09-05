package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;

public class RightClickBlock implements Action {
    public RightClickBlock(RecordingFiles.Reader reader) {}
    public Result execute(PlayingContext ctx) { return Result.OK; }
} 