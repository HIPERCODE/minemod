package com.sekwah.reskin.network.protocol;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import com.sekwah.reskin.core.EntityClone;
import java.util.function.Supplier;

public class SetFarmerChestPacket {
    private final int cloneId;
    private final BlockPos chestPos;

    public SetFarmerChestPacket(int cloneId, BlockPos chestPos) {
        this.cloneId = cloneId;
        this.chestPos = chestPos;
    }

    public static void encode(SetFarmerChestPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.cloneId);
        buf.writeBlockPos(packet.chestPos);
    }

    public static SetFarmerChestPacket decode(FriendlyByteBuf buf) {
        return new SetFarmerChestPacket(buf.readInt(), buf.readBlockPos());
    }

    public static void handle(SetFarmerChestPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;
            Entity entity = player.level().getEntity(packet.cloneId);
            if (entity instanceof EntityClone clone) {
                clone.setFarmerChestPos(packet.chestPos);
                com.sekwah.reskin.ReSkin.LOGGER.info("[FARMER] Сервер: Сундук установлен у клона {} (id={}): {}", clone.getCustomName(), clone.getId(), packet.chestPos);
            }
        });
        ctx.get().setPacketHandled(true);
    }
} 