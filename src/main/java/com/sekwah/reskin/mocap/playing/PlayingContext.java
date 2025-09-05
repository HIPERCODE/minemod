package com.sekwah.reskin.mocap.playing;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class PlayingContext {
    
    public final Entity entity;
    public final Entity mainEntity;
    private final Vec3 positionOffset;
    private double[] relativePosition = new double[3];
    
    public PlayingContext(Entity entity, Vec3 positionOffset) {
        this.entity = entity;
        this.mainEntity = entity;
        this.positionOffset = positionOffset;
    }
    
    public void shiftPosition(double deltaX, double deltaY, double deltaZ, float yaw, float pitch) {
        relativePosition[0] += deltaX;
        relativePosition[1] += deltaY;
        relativePosition[2] += deltaZ;
        
        double finalX = relativePosition[0] + positionOffset.x;
        double finalY = relativePosition[1] + positionOffset.y;
        double finalZ = relativePosition[2] + positionOffset.z;
        
        entity.moveTo(finalX, finalY, finalZ, yaw, pitch);
    }
    
    public void setRelativePosition(double[] startPos) {
        relativePosition[0] = startPos[0];
        relativePosition[1] = startPos[1];
        relativePosition[2] = startPos[2];
    }
    
    public void fluentMovement(Runnable callback) {
        if (callback != null) {
            callback.run();
        }
    }
} 