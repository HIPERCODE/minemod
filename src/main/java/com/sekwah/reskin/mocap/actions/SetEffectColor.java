package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public class SetEffectColor implements ComparableAction {
    public SetEffectColor(Entity entity) {}
    public SetEffectColor(RecordingFiles.Reader reader) {}
    public boolean differs(ComparableAction action) { return false; }
    public void write(RecordingFiles.Writer writer, @Nullable ComparableAction action) {}
    public Result execute(PlayingContext ctx) { return Result.OK; }
} 