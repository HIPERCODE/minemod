package com.sekwah.reskin.network.protocol;

import com.sekwah.reskin.core.EntityClone;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class UpdateFarmerJobPacket {

    private final int cloneId;
    private final int harvestRadius;
    private final boolean shouldDeposit;
    private final boolean shouldReplant;

    public UpdateFarmerJobPacket(int cloneId, int harvestRadius, boolean shouldDeposit, boolean shouldReplant) {
        this.cloneId = cloneId;
        this.harvestRadius = harvestRadius;
        this.shouldDeposit = shouldDeposit;
        this.shouldReplant = shouldReplant;
    }

    public static void encode(UpdateFarmerJobPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.cloneId);
        buf.writeInt(packet.harvestRadius);
        buf.writeBoolean(packet.shouldDeposit);
        buf.writeBoolean(packet.shouldReplant);
    }

    public static UpdateFarmerJobPacket decode(FriendlyByteBuf buf) {
        return new UpdateFarmerJobPacket(buf.readInt(), buf.readInt(), buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(UpdateFarmerJobPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            Entity entity = player.level().getEntity(packet.cloneId);
            if (entity instanceof EntityClone clone) {
                clone.getBossUUID().ifPresent(bossUUID -> {
                    if (player.getUUID().equals(bossUUID)) {
                        clone.setFarmer_HarvestRadius(packet.harvestRadius);
                        clone.setFarmer_ShouldDeposit(packet.shouldDeposit);
                        clone.setFarmer_ShouldReplant(packet.shouldReplant);
                    }
                });
            }
        });
        ctx.get().setPacketHandled(true);
    }
} 