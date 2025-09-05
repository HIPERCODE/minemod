package com.sekwah.reskin.modelobj;

import com.sekwah.reskin.ReSkin;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ReSkin.MOD_ID);

    public static final RegistryObject<BlockEntityType<ModelProjectorBlockEntity>> MODEL_PROJECTOR_BE = BLOCK_ENTITIES.register(
            "model_projector",
            () -> BlockEntityType.Builder.of(ModelProjectorBlockEntity::new, ModBlocks.MODEL_PROJECTOR.get()).build(null)
    );
}

