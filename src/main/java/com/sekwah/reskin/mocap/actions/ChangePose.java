package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import org.jetbrains.annotations.Nullable;

public class ChangePose implements ComparableAction {
    private final Pose pose;
    
    public ChangePose(Entity entity) {
        this.pose = entity.getPose();
    }
    
    public ChangePose(RecordingFiles.Reader reader) {
        int ordinal = reader.readInt();
        this.pose = ordinal < Pose.values().length ? Pose.values()[ordinal] : Pose.STANDING;
    }
    
    @Override
    public boolean differs(ComparableAction action) {
        ChangePose other = (ChangePose) action;
        return pose != other.pose;
    }
    
    @Override
    public void write(RecordingFiles.Writer writer, @Nullable ComparableAction action) {
        if (action != null && !differs(action)) return;
        writer.addByte(Type.CHANGE_POSE.id);
        writer.addInt(pose.ordinal());
    }
    
    @Override
    public Result execute(PlayingContext ctx) {
        ctx.entity.setPose(pose);
        return Result.OK;
    }
} 