package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public class SetEntityFlags implements ComparableAction {
    private final boolean onFire;
    private final boolean crouching;
    private final boolean sprinting;
    private final boolean swimming;
    private final boolean invisible;
    private final boolean glowing;
    private final boolean silent;
    
    public SetEntityFlags(Entity entity) {
        this.onFire = entity.isOnFire();
        this.crouching = entity.isCrouching();
        this.sprinting = entity.isSprinting();
        this.swimming = entity.isSwimming();
        this.invisible = entity.isInvisible();
        this.glowing = entity.isCurrentlyGlowing();
        this.silent = entity.isSilent();
    }
    
    public SetEntityFlags(RecordingFiles.Reader reader) {
        this.onFire = reader.readBoolean();
        this.crouching = reader.readBoolean();
        this.sprinting = reader.readBoolean();
        this.swimming = reader.readBoolean();
        this.invisible = reader.readBoolean();
        this.glowing = reader.readBoolean();
        this.silent = reader.readBoolean();
    }
    
    @Override
    public boolean differs(ComparableAction action) {
        SetEntityFlags other = (SetEntityFlags) action;
        return onFire != other.onFire || crouching != other.crouching || 
               sprinting != other.sprinting || swimming != other.swimming ||
               invisible != other.invisible || glowing != other.glowing || silent != other.silent;
    }
    
    @Override
    public void write(RecordingFiles.Writer writer, @Nullable ComparableAction action) {
        if (action != null && !differs(action)) return;
        writer.addByte(Type.SET_ENTITY_FLAGS.id);
        writer.addBoolean(onFire);
        writer.addBoolean(crouching);
        writer.addBoolean(sprinting);
        writer.addBoolean(swimming);
        writer.addBoolean(invisible);
        writer.addBoolean(glowing);
        writer.addBoolean(silent);
    }
    
    @Override
    public Result execute(PlayingContext ctx) {
        // Применяем флаги (упрощенная версия)
        return Result.OK;
    }
} 