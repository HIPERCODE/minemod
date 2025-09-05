package com.sekwah.reskin.network.protocol;

import com.sekwah.reskin.client.gui.screens.FarmerJobScreen;
import com.sekwah.reskin.client.gui.screens.MinerJobScreen;
import com.sekwah.reskin.core.EntityClone;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;

public class ClientOpenJobGuiPacket {

    private final int cloneId;

    public ClientOpenJobGuiPacket(int cloneId) {
        this.cloneId = cloneId;
    }

    public static void encode(ClientOpenJobGuiPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.cloneId);
    }

    public static ClientOpenJobGuiPacket decode(FriendlyByteBuf buf) {
        return new ClientOpenJobGuiPacket(buf.readInt());
    }

    public static void handle(ClientOpenJobGuiPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                Minecraft mc = Minecraft.getInstance();
                if(mc.player == null) return;

                Entity entity = mc.level.getEntity(packet.cloneId);
                if (entity instanceof EntityClone clone) {
                     switch (clone.getJob()) {
                         case FARMER -> FarmerJobScreen.open(clone);
                         case MINER -> MinerJobScreen.open(clone);
                         // TODO: Add other jobs here
                     }
                }
            });
        });
        ctx.get().setPacketHandled(true);
    }
} 