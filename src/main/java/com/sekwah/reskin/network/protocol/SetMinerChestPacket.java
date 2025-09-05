package com.sekwah.reskin.network.protocol;

import com.sekwah.reskin.core.EntityClone;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class SetMinerChestPacket {
    private final int cloneId;
    private final BlockPos chestPos;

    public SetMinerChestPacket(int cloneId, BlockPos chestPos) {
        this.cloneId = cloneId;
        this.chestPos = chestPos;
    }

    public static void encode(SetMinerChestPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.cloneId);
        buf.writeBlockPos(packet.chestPos);
    }

    public static SetMinerChestPacket decode(FriendlyByteBuf buf) {
        return new SetMinerChestPacket(buf.readInt(), buf.readBlockPos());
    }

    public static void handle(SetMinerChestPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            Entity entity = player.level().getEntity(packet.cloneId);
            if (entity instanceof EntityClone clone) {
                clone.getBossUUID().ifPresent(bossUUID -> {
                    if (player.getUUID().equals(bossUUID)) {
                        clone.setMinerChestPos(packet.chestPos);
                    }
                });
            }
        });
        ctx.get().setPacketHandled(true);
    }
} 