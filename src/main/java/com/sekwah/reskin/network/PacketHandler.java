package com.sekwah.reskin.network;

import com.sekwah.reskin.ReSkin;
import com.sekwah.reskin.network.protocol.ClientOpenJobGuiPacket;
import com.sekwah.reskin.network.protocol.S2CModelBytesPacket;
import com.sekwah.reskin.network.protocol.C2SRequestModelPacket;
import com.sekwah.reskin.network.protocol.OpenJobGuiPacket;
import com.sekwah.reskin.network.protocol.UpdateFarmerJobPacket;
import com.sekwah.reskin.network.protocol.UpdateMinerJobPacket;
import com.sekwah.reskin.network.protocol.SetFarmerChestPacket;
import com.sekwah.reskin.network.protocol.SetMinerChestPacket;
import com.sekwah.reskin.network.protocol.SetJobActivePacket;
import com.sekwah.reskin.network.protocol.ViewCameraPacket;
import com.sekwah.reskin.network.protocol.GhostModePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import com.sekwah.reskin.network.s2c.ClientClearSkinCache;

public class PacketHandler {
    private static final String PROTOCOL_VERSION = "2";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ReSkin.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    /**
     * @deprecated use {@link #INSTANCE}
     */
    @Deprecated(forRemoval = true)
    public static final SimpleChannel SKIN_CHANNEL = INSTANCE;

    public static void register() {
        int id = 0;
        INSTANCE.registerMessage(id++, OpenJobGuiPacket.class, OpenJobGuiPacket::encode, OpenJobGuiPacket::decode, OpenJobGuiPacket::handle);
        INSTANCE.registerMessage(id++, UpdateFarmerJobPacket.class, UpdateFarmerJobPacket::encode, UpdateFarmerJobPacket::decode, UpdateFarmerJobPacket::handle);
        INSTANCE.registerMessage(id++, UpdateMinerJobPacket.class, UpdateMinerJobPacket::encode, UpdateMinerJobPacket::decode, UpdateMinerJobPacket::handle);
        INSTANCE.registerMessage(id++, ClientOpenJobGuiPacket.class, ClientOpenJobGuiPacket::encode, ClientOpenJobGuiPacket::decode, ClientOpenJobGuiPacket::handle);
        INSTANCE.registerMessage(id++, SetFarmerChestPacket.class, SetFarmerChestPacket::encode, SetFarmerChestPacket::decode, SetFarmerChestPacket::handle);
        INSTANCE.registerMessage(id++, SetMinerChestPacket.class, SetMinerChestPacket::encode, SetMinerChestPacket::decode, SetMinerChestPacket::handle);
        INSTANCE.registerMessage(id++, SetJobActivePacket.class, SetJobActivePacket::encode, SetJobActivePacket::decode, SetJobActivePacket::handle);
        INSTANCE.registerMessage(id++, ViewCameraPacket.class, ViewCameraPacket::encode, ViewCameraPacket::new, ViewCameraPacket::handle);
        INSTANCE.registerMessage(id++, GhostModePacket.class, GhostModePacket::encode, GhostModePacket::new, GhostModePacket::handle);

        INSTANCE.registerMessage(id++, ClientClearSkinCache.class, ClientClearSkinCache::encode, ClientClearSkinCache::decode, ClientClearSkinCache.Handler::handle);

        INSTANCE.registerMessage(id++, S2CModelBytesPacket.class, S2CModelBytesPacket::encode, S2CModelBytesPacket::decode, S2CModelBytesPacket::handle);
        INSTANCE.registerMessage(id++, C2SRequestModelPacket.class, C2SRequestModelPacket::encode, C2SRequestModelPacket::decode, C2SRequestModelPacket::handle);
    }

    public static void sendToPlayer(Object obj, ServerPlayer player) {
        INSTANCE.sendTo(obj, player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
    }
}
