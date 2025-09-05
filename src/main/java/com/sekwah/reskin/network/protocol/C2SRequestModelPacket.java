package com.sekwah.reskin.network.protocol;

import com.sekwah.reskin.modelobj.ModelObjManager;
import com.sekwah.reskin.network.PacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

public class C2SRequestModelPacket {
    private final String name;

    public C2SRequestModelPacket(String name) {
        this.name = name;
    }

    public static void encode(C2SRequestModelPacket pkt, FriendlyByteBuf buf) {
        buf.writeUtf(pkt.name);
    }

    public static C2SRequestModelPacket decode(FriendlyByteBuf buf) {
        return new C2SRequestModelPacket(buf.readUtf());
    }

    public static void handle(C2SRequestModelPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sp = ctx.get().getSender();
        if (sp == null) {
            ctx.get().setPacketHandled(true);
            return;
        }
        ctx.get().enqueueWork(() -> {
            Path p = ModelObjManager.OBJ_DIR.resolve(pkt.name + ".obj");
            if (Files.isRegularFile(p)) {
                try {
                    byte[] bytes = Files.readAllBytes(p);
                    PacketHandler.sendToPlayer(new S2CModelBytesPacket(pkt.name, bytes), sp);
                } catch (IOException ignored) {}
            }
        });
        ctx.get().setPacketHandled(true);
    }
}

