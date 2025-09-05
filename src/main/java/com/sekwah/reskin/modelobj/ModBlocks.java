package com.sekwah.reskin.modelobj;

import com.sekwah.reskin.ReSkin;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ReSkin.MOD_ID);

    public static final RegistryObject<Block> MODEL_PROJECTOR = BLOCKS.register(
            "model_projector",
            () -> new ModelProjectorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.5F).noOcclusion())
    );
}

