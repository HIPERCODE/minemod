package com.sekwah.reskin.modelobj;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.event.server.ServerStartedEvent;
import com.sekwah.reskin.ReSkin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Mod.EventBusSubscriber(modid = ReSkin.MOD_ID)
public class ModelObjManager {

    public static final Path OBJ_DIR = FMLPaths.GAMEDIR.get().resolve("fileobj");

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        try {
            Files.createDirectories(OBJ_DIR);
            ReSkin.LOGGER.info("Ensured OBJ directory exists: {}", OBJ_DIR);
        } catch (IOException e) {
            ReSkin.LOGGER.error("Failed to create OBJ directory {}", OBJ_DIR, e);
        }
    }
}

