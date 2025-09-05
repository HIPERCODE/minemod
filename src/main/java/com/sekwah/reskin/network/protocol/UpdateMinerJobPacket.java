package com.sekwah.reskin.network.protocol;

import com.sekwah.reskin.core.EntityClone;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class UpdateMinerJobPacket {

    private final int cloneId;
    private final boolean shouldDeposit;
    private final int searchRadius;
    private final ItemStack targetMineral;
    private final ItemStack minerPickaxe;

    public UpdateMinerJobPacket(int cloneId, boolean shouldDeposit, int searchRadius, ItemStack targetMineral, ItemStack minerPickaxe) {
        this.cloneId = cloneId;
        this.shouldDeposit = shouldDeposit;
        this.searchRadius = searchRadius;
        this.targetMineral = targetMineral;
        this.minerPickaxe = minerPickaxe;
    }

    public static void encode(UpdateMinerJobPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.cloneId);
        buf.writeBoolean(packet.shouldDeposit);
        buf.writeInt(packet.searchRadius);
        buf.writeItem(packet.targetMineral);
        buf.writeItem(packet.minerPickaxe);
    }

    public static UpdateMinerJobPacket decode(FriendlyByteBuf buf) {
        return new UpdateMinerJobPacket(buf.readInt(), buf.readBoolean(), buf.readInt(), buf.readItem(), buf.readItem());
    }

    public static void handle(UpdateMinerJobPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            Entity entity = player.level().getEntity(packet.cloneId);
            if (entity instanceof EntityClone clone) {
                clone.getBossUUID().ifPresent(bossUUID -> {
                    if (player.getUUID().equals(bossUUID)) {
                        clone.setMiner_ShouldDeposit(packet.shouldDeposit);
                        clone.setMiner_SearchRadius(packet.searchRadius);
                        clone.setMinerTargetMineral(packet.targetMineral);
                        clone.setMinerPickaxe(packet.minerPickaxe);
                    }
                });
            }
        });
        ctx.get().setPacketHandled(true);
    }
} 