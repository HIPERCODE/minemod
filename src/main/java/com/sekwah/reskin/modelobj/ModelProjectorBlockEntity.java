package com.sekwah.reskin.modelobj;

import com.sekwah.reskin.client.model.ClientModelCache;
import com.sekwah.reskin.network.PacketHandler;
import com.sekwah.reskin.network.protocol.C2SRequestModelPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ModelProjectorBlockEntity extends BlockEntity {

    private String model = "";
    private float scale = 1f;

    public ModelProjectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MODEL_PROJECTOR_BE.get(), pos, state);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.model = tag.getString("model");
        this.scale = tag.getFloat("scale");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putString("model", model);
        tag.putFloat("scale", scale);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
    }

    public String getModel() { return model; }
    public float getScale() { return scale; }

    @OnlyIn(Dist.CLIENT)
    public static void clientTick(Level level, BlockPos pos, BlockState state, ModelProjectorBlockEntity be) {
        if (!level.isClientSide) return;
        if (be.model != null && !be.model.isEmpty() && ClientModelCache.get(be.model) == null) {
            PacketHandler.INSTANCE.sendToServer(new C2SRequestModelPacket(be.model));
        }
    }
}

