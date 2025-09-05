package com.sekwah.reskin.client.keybinds;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBinds {
    public static final String KEY_CATEGORY_RESKIN = "key.categories.reskin";
    public static final String KEY_INTERACT = "key.reskin.interact";

    public static final KeyMapping INTERACT_KEY = new KeyMapping(
            KEY_INTERACT,
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_P,
            KEY_CATEGORY_RESKIN);

    public static void register() {
        // This is handled by FML now through the RegisterKeyMappingsEvent
    }
} 