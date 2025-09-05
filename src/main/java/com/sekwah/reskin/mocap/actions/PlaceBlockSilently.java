package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;

public class PlaceBlockSilently implements Action {
    public PlaceBlockSilently(RecordingFiles.Reader reader) {}
    public Result execute(PlayingContext ctx) { return Result.OK; }
} 