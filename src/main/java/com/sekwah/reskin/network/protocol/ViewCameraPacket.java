package com.sekwah.reskin.network.protocol;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class ViewCameraPacket {
    private final UUID targetUUID;
    private final boolean enableView;
    private final Vec3 position;
    private final float yaw;
    private final float pitch;

    public ViewCameraPacket(UUID targetUUID, boolean enableView, Vec3 position, float yaw, float pitch) {
        this.targetUUID = targetUUID;
        this.enableView = enableView;
        this.position = position;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public ViewCameraPacket(FriendlyByteBuf buf) {
        this.targetUUID = buf.readUUID();
        this.enableView = buf.readBoolean();
        this.position = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.yaw = buf.readFloat();
        this.pitch = buf.readFloat();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(targetUUID);
        buf.writeBoolean(enableView);
        buf.writeDouble(position.x);
        buf.writeDouble(position.y);
        buf.writeDouble(position.z);
        buf.writeFloat(yaw);
        buf.writeFloat(pitch);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // Обработка на клиенте
            com.sekwah.reskin.client.event.ViewCameraHandler.handleViewCamera(this);
        });
        ctx.get().setPacketHandled(true);
    }

    public UUID getTargetUUID() {
        return targetUUID;
    }

    public boolean isEnableView() {
        return enableView;
    }

    public Vec3 getPosition() {
        return position;
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }
} 