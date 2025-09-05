package com.sekwah.reskin.items;

import com.sekwah.reskin.ReSkin;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraftforge.registries.RegistryObject;
import com.sekwah.reskin.modelobj.ModBlocks;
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

    public static final RegistryObject<Item> MODEL_PROJECTOR = ITEMS.register(
            "model_projector",
            () -> new BlockItem(ModBlocks.MODEL_PROJECTOR.get(), new Item.Properties())
    );
} 