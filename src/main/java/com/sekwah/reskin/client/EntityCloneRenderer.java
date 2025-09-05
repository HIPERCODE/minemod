package com.sekwah.reskin.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import com.sekwah.reskin.core.EntityClone;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import com.sekwah.reskin.capabilities.SkinCapabilityHandler;
import com.sekwah.reskin.client.ClientSkinManager;
import net.minecraft.resources.ResourceLocation;
import com.sekwah.reskin.ReSkin;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;

@OnlyIn(Dist.CLIENT)
public class EntityCloneRenderer extends LivingEntityRenderer<EntityClone, HumanoidModel<EntityClone>> {
    public EntityCloneRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(EntityClone entity) {
        return entity.getCapability(SkinCapabilityHandler.SKIN_DATA, null)
            .map(skinCap -> {
                String url = skinCap.getSkinUrl();
                if (url != null && !url.isEmpty()) {
                    ResourceLocation skinLoc = ClientSkinManager.getOrDownloadSkin(url);
                    return skinLoc != null ? skinLoc : ClientSkinManager.getMissingResourceLocation();
                }
                return ClientSkinManager.getMissingResourceLocation();
            })
            .orElseGet(ClientSkinManager::getMissingResourceLocation);
    }
} 