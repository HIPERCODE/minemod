package com.sekwah.reskin.client.gui.screens;

import com.sekwah.reskin.core.EntityClone;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CloneJobScreen extends Screen {

    protected final EntityClone clone;

    public CloneJobScreen(EntityClone clone, Component title) {
        super(title);
        this.clone = clone;
    }
} 