package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public class SetLivingEntityFlags implements ComparableAction {
    private final boolean usingItem;
    private final boolean usingMainHand;
    
    public SetLivingEntityFlags(Entity entity) {
        if (entity instanceof LivingEntity living) {
            this.usingItem = living.isUsingItem();
            this.usingMainHand = living.getUsedItemHand() != null;
        } else {
            this.usingItem = false;
            this.usingMainHand = false;
        }
    }
    
    public SetLivingEntityFlags(RecordingFiles.Reader reader) {
        this.usingItem = reader.readBoolean();
        this.usingMainHand = reader.readBoolean();
    }
    
    @Override
    public boolean differs(ComparableAction action) {
        SetLivingEntityFlags other = (SetLivingEntityFlags) action;
        return usingItem != other.usingItem || usingMainHand != other.usingMainHand;
    }
    
    @Override
    public void write(RecordingFiles.Writer writer, @Nullable ComparableAction action) {
        if (action != null && !differs(action)) return;
        writer.addByte(Type.SET_LIVING_ENTITY_FLAGS.id);
        writer.addBoolean(usingItem);
        writer.addBoolean(usingMainHand);
    }
    
    @Override
    public Result execute(PlayingContext ctx) {
        return Result.OK;
    }
} 