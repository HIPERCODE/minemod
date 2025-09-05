package com.sekwah.reskin.network.protocol;

import com.sekwah.reskin.core.EntityClone;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import com.sekwah.reskin.network.PacketHandler;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class OpenJobGuiPacket {

    private final int cloneId;

    public OpenJobGuiPacket(int cloneId) {
        this.cloneId = cloneId;
    }

    public static void encode(OpenJobGuiPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.cloneId);
    }

    public static OpenJobGuiPacket decode(FriendlyByteBuf buf) {
        return new OpenJobGuiPacket(buf.readInt());
    }

    public static void handle(OpenJobGuiPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            Entity entity = player.level().getEntity(packet.cloneId);
            if (entity instanceof EntityClone clone) {
                clone.getBossUUID().ifPresent(bossUUID -> {
                    if (player.getUUID().equals(bossUUID)) {
                        PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new ClientOpenJobGuiPacket(clone.getId()));
                    }
                });
            }
        });
        ctx.get().setPacketHandled(true);
    }
} 