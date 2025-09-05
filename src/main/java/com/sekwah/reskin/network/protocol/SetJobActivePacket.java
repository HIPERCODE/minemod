package com.sekwah.reskin.network.protocol;

import com.sekwah.reskin.core.EntityClone;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class SetJobActivePacket {
    private final int cloneId;
    private final boolean active;

    public SetJobActivePacket(int cloneId, boolean active) {
        this.cloneId = cloneId;
        this.active = active;
    }

    public static void encode(SetJobActivePacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.cloneId);
        buf.writeBoolean(packet.active);
    }

    public static SetJobActivePacket decode(FriendlyByteBuf buf) {
        return new SetJobActivePacket(buf.readInt(), buf.readBoolean());
    }

    public static void handle(SetJobActivePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;
            Entity entity = player.level().getEntity(packet.cloneId);
            if (entity instanceof EntityClone clone) {
                clone.setJobActive(packet.active);
            }
        });
        ctx.get().setPacketHandled(true);
    }
} 