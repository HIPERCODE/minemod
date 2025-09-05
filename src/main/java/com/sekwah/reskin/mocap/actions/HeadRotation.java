package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public class HeadRotation implements ComparableAction {
    private final float headYaw;
    private final float bodyYaw;
    
    public HeadRotation(Entity entity) {
        this.headYaw = entity.getYHeadRot();
        this.bodyYaw = entity.getYRot();
    }
    
    public HeadRotation(RecordingFiles.Reader reader) {
        this.headYaw = reader.readFloat();
        this.bodyYaw = reader.readFloat();
    }
    
    @Override
    public boolean differs(ComparableAction action) {
        HeadRotation other = (HeadRotation) action;
        return headYaw != other.headYaw || bodyYaw != other.bodyYaw;
    }
    
    @Override
    public void write(RecordingFiles.Writer writer, @Nullable ComparableAction action) {
        if (action != null && !differs(action)) return;
        writer.addByte(Type.HEAD_ROTATION.id);
        writer.addFloat(headYaw);
        writer.addFloat(bodyYaw);
    }
    
    @Override
    public Result execute(PlayingContext ctx) {
        ctx.entity.setYHeadRot(headYaw);
        ctx.entity.setYRot(bodyYaw); // Используем setYRot() вместо yBodyRot
        return Result.OK;
    }
} 