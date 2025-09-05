package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;

public class NextTick implements Action
{
	public NextTick() {}

	public NextTick(RecordingFiles.Reader ignored) {}

	public void write(RecordingFiles.Writer writer)
	{
		writer.addByte(Type.NEXT_TICK.id);
	}

	@Override public Result execute(PlayingContext ctx)
	{
		return Result.NEXT_TICK;
	}
} 