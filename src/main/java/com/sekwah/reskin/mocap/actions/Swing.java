package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public class Swing implements ComparableAction {
    private final boolean isMainHand;
    
    public Swing(Entity entity) {
        this.isMainHand = true; // Упрощенная версия
    }
    
    public Swing(RecordingFiles.Reader reader) {
        this.isMainHand = reader.readBoolean();
    }
    
    @Override
    public boolean differs(ComparableAction action) {
        Swing other = (Swing) action;
        return isMainHand != other.isMainHand;
    }
    
    @Override
    public void write(RecordingFiles.Writer writer, @Nullable ComparableAction action) {
        if (action != null && !differs(action)) return;
        writer.addByte(Type.SWING.id);
        writer.addBoolean(isMainHand);
    }
    
    @Override
    public Result execute(PlayingContext ctx) {
        if (ctx.entity instanceof LivingEntity living) {
            living.swing(living.getUsedItemHand());
        }
        return Result.OK;
    }
} 