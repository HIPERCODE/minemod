package com.sekwah.reskin.network.protocol;

import com.sekwah.reskin.client.model.ClientModelCache;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CModelBytesPacket {
    private final String name;
    private final byte[] bytes;

    public S2CModelBytesPacket(String name, byte[] bytes) {
        this.name = name;
        this.bytes = bytes;
    }

    public static void encode(S2CModelBytesPacket pkt, FriendlyByteBuf buf) {
        buf.writeUtf(pkt.name);
        buf.writeVarInt(pkt.bytes.length);
        buf.writeByteArray(pkt.bytes);
    }

    public static S2CModelBytesPacket decode(FriendlyByteBuf buf) {
        String n = buf.readUtf();
        int len = buf.readVarInt();
        byte[] data = buf.readByteArray(len);
        return new S2CModelBytesPacket(n, data);
    }

    public static void handle(S2CModelBytesPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientModelCache.put(pkt.name, pkt.bytes));
        ctx.get().setPacketHandled(true);
    }
}

