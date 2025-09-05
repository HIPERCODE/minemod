package com.sekwah.reskin.items;

import com.sekwah.reskin.ReSkin;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ReSkin.MOD_ID);
    
    public static final RegistryObject<Item> KRIO_CUBE = ITEMS.register(
            "kriocube",
            () -> new KrioCubeItem(new Item.Properties())
    );
    
    public static final RegistryObject<Item> SELECTION_WAND = ITEMS.register(
            "selection_wand",
            () -> new SelectionWandItem(new Item.Properties())
    );
} 