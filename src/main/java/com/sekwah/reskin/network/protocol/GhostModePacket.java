package com.sekwah.reskin.network.protocol;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class GhostModePacket {
    private final UUID targetUUID;
    private final boolean enableGhostMode;

    public GhostModePacket(UUID targetUUID, boolean enableGhostMode) {
        this.targetUUID = targetUUID;
        this.enableGhostMode = enableGhostMode;
    }

    public GhostModePacket(FriendlyByteBuf buf) {
        this.targetUUID = buf.readUUID();
        this.enableGhostMode = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(targetUUID);
        buf.writeBoolean(enableGhostMode);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // Обработка на клиенте
            com.sekwah.reskin.client.event.GhostModeHandler.handleGhostMode(this);
        });
        ctx.get().setPacketHandled(true);
    }

    public UUID getTargetUUID() {
        return targetUUID;
    }

    public boolean isEnableGhostMode() {
        return enableGhostMode;
    }
} 