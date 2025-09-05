package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.Nullable;

public class SetMainHand implements ComparableAction {
    private final boolean isRightHanded;
    
    public SetMainHand(Entity entity) {
        if (entity instanceof Player player) {
            this.isRightHanded = player.getMainArm() == HumanoidArm.RIGHT;
        } else {
            this.isRightHanded = true;
        }
    }
    
    public SetMainHand(RecordingFiles.Reader reader) {
        this.isRightHanded = reader.readBoolean();
    }
    
    @Override
    public boolean differs(ComparableAction action) {
        SetMainHand other = (SetMainHand) action;
        return isRightHanded != other.isRightHanded;
    }
    
    @Override
    public void write(RecordingFiles.Writer writer, @Nullable ComparableAction action) {
        if (action != null && !differs(action)) return;
        writer.addByte(Type.SET_MAIN_HAND.id);
        writer.addBoolean(isRightHanded);
    }
    
    @Override
    public Result execute(PlayingContext ctx) {
        return Result.OK;
    }
} 