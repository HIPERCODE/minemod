package com.sekwah.reskin.core;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.sekwah.reskin.ReSkin;
import com.sekwah.reskin.client.EntityCloneRenderer;
import com.sekwah.reskin.client.KrioCubeRenderer;

@Mod.EventBusSubscriber(modid = ReSkin.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientModEvents {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            EntityRenderers.register(ModEntities.CLONE.get(), EntityCloneRenderer::new);
            EntityRenderers.register(ModEntities.KRIO_CUBE.get(), KrioCubeRenderer::new);
        });
    }
} 