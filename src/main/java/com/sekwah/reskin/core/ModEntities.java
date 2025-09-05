package com.sekwah.reskin.core;

import com.sekwah.reskin.ReSkin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = ReSkin.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ReSkin.MOD_ID);

    public static final RegistryObject<EntityType<EntityClone>> CLONE = ENTITIES.register(
            "clone",
            () -> EntityType.Builder.<EntityClone>of(
                    EntityClone::new,
                    MobCategory.MISC)
                    .sized(0.6F, 1.8F)
                    .build("clone")
    );

    public static final RegistryObject<EntityType<KrioCubeEntity>> KRIO_CUBE = ENTITIES.register(
            "krio_cube",
            () -> EntityType.Builder.<KrioCubeEntity>of(
                    KrioCubeEntity::new,
                    MobCategory.MISC)
                    .sized(0.3F, 0.3F)
                    .build("krio_cube")
    );

    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(CLONE.get(), com.sekwah.reskin.core.EntityClone.createAttributes().build());
    }
} 