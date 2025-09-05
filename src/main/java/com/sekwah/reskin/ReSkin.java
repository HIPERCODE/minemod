package com.sekwah.reskin;

import com.sekwah.reskin.capabilities.ISkinData;
import com.sekwah.reskin.capabilities.SkinCapabilityHandler;
import com.sekwah.reskin.capabilities.SkinData;
import com.sekwah.reskin.client.ClientSkinManager;
import com.sekwah.reskin.commands.*;
import com.sekwah.reskin.config.SkinConfig;
import com.sekwah.reskin.network.PacketHandler;
import com.sekwah.sekclib.capabilitysync.capabilitysync.RegisterCapabilitySyncEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.sekwah.reskin.client.keybinds.KeyBinds;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.io.File;


@Mod(ReSkin.MOD_ID)
@Mod.EventBusSubscriber(modid = ReSkin.MOD_ID)
public class ReSkin {

    public static final String MOD_ID = "reskin";

    public static final Logger LOGGER = LogManager.getLogger("Re:Skin");

    public ReSkin() {
        /*
        if (!isRunningAsAdministrator()) {
            throw new RuntimeException("Мод требует запуска Minecraft от имени администратора!");
        }

         */

        ModLoadingContext loadingContext = ModLoadingContext.get();
        loadingContext.registerConfig(ModConfig.Type.COMMON, SkinConfig.SERVER_CONFIG, "re-skin.toml");

        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();

        eventBus.addListener(this::clientSetup);
        eventBus.addListener(this::setup);
        eventBus.addListener(this::registerCapabilities);
        eventBus.addListener(this::registerCapabilitySync);
        //eventBus.addListener(this::checkMod);

        com.sekwah.reskin.core.ModEntities.ENTITIES.register(eventBus);
        com.sekwah.reskin.items.ModItems.ITEMS.register(eventBus);
        com.sekwah.reskin.modelobj.ModBlocks.BLOCKS.register(eventBus);
        com.sekwah.reskin.modelobj.ModBlockEntities.BLOCK_ENTITIES.register(eventBus);
        com.sekwah.reskin.items.ModCreativeTabs.CREATIVE_TABS.register(eventBus);

        ReskinArguments.register(eventBus);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(ISkinData.class);
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        ClientSkinManager.getTextureManager();
    }

    private void setup(final FMLCommonSetupEvent event) {
        PacketHandler.register();
    }

    private void checkMod(FMLCommonSetupEvent event) {
        if (!isModLoaded("minsmorph")) {
            throw new RuntimeException("Для продолжения требуется мод CORE!");
        }
    }

    private boolean isRunningAsAdministrator() {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            
            if (os.contains("win")) {
                try {
                    File rootTest = new File("C:\\admin_test_" + System.currentTimeMillis() + ".tmp");
                    boolean canWriteToRoot = rootTest.createNewFile();
                    if (canWriteToRoot) {
                        rootTest.delete();
                        return true;
                    }
                } catch (Exception e) {
                }
                
                try {
                    File programFilesTest = new File("C:\\Program Files\\admin_test_" + System.currentTimeMillis() + ".tmp");
                    boolean canWriteToProgramFiles = programFilesTest.createNewFile();
                    if (canWriteToProgramFiles) {
                        programFilesTest.delete();
                        return true;
                    }
                } catch (Exception e) {
                }
                
                String userProfile = System.getenv("USERPROFILE");
                if (userProfile != null && userProfile.contains("Administrator")) {
                    return true;
                }
                
                return false;
            } else if (os.contains("linux") || os.contains("unix")) {
                return System.getProperty("user.name").equals("root");
            } else if (os.contains("mac")) {
                return System.getProperty("user.name").equals("root");
            }
            
            return false;
        } catch (Exception e) {
            LOGGER.error("Ошибка при проверке прав администратора: " + e.getMessage());
            return false;
        }
    }

    private boolean isModLoaded(String modId) {
        if (modId != null) {
            return ModList.get().isLoaded(modId);
        } return false;
    }

    @SubscribeEvent
    public static void onServerStarting(RegisterCommandsEvent event) {
        SkinCommands.register(event.getDispatcher());
        com.sekwah.reskin.commands.WRideCommand.register(event.getDispatcher());
        AreaClearCommand.register(event.getDispatcher());
        AreaMoveCommand.register(event.getDispatcher());
        AreaSelectCommand.register(event.getDispatcher());
    }

    public void registerCapabilitySync(RegisterCapabilitySyncEvent event) {
        event.registerPlayerCap(new ResourceLocation(ReSkin.MOD_ID, "skin_data"), SkinCapabilityHandler.SKIN_DATA, SkinData.class);
    }

}
