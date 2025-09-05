package com.sekwah.reskin.items;

import com.sekwah.reskin.ReSkin;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ReSkin.MOD_ID);

    public static final RegistryObject<CreativeModeTab> RESKIN_TAB = CREATIVE_TABS.register("reskin_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.reskin"))
                    .icon(() -> new ItemStack(ModItems.KRIO_CUBE.get()))
                                               .displayItems((parameters, output) -> {
                               output.accept(ModItems.KRIO_CUBE.get());
                               output.accept(ModItems.SELECTION_WAND.get());
                               output.accept(ModItems.MODEL_PROJECTOR.get());
                           })
                    .build()
    );
} 