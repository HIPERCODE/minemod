package com.sekwah.reskin.client.event;

import com.sekwah.reskin.client.keybinds.KeyBinds;
import com.sekwah.reskin.core.EntityClone;
import com.sekwah.reskin.network.PacketHandler;
import com.sekwah.reskin.network.protocol.OpenJobGuiPacket;
import com.sekwah.reskin.network.protocol.SetFarmerChestPacket;
import com.sekwah.reskin.network.protocol.SetMinerChestPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class InputEvents {

    private static int waitingCloneId = -1;

    public static void setWaitingForChest(int cloneId) {
        waitingCloneId = cloneId;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            while (KeyBinds.INTERACT_KEY.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.hitResult instanceof EntityHitResult entityHitResult) {
                    Entity target = entityHitResult.getEntity();
                    if (target instanceof EntityClone) {
                        PacketHandler.INSTANCE.sendToServer(new OpenJobGuiPacket(target.getId()));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onClickBlock(InputEvent.InteractionKeyMappingTriggered event) {
        if (waitingCloneId != -1 && event.isUseItem()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.hitResult instanceof BlockHitResult bhr && mc.level != null) {
                BlockPos pos = bhr.getBlockPos();
                
                if (mc.level.getBlockState(pos).is(Blocks.CHEST) || 
                    mc.level.getBlockState(pos).is(Blocks.TRAPPED_CHEST) ||
                    mc.level.getBlockState(pos).getBlock().getDescriptionId().contains("chest")) {
                    
                    Entity entity = mc.level.getEntity(waitingCloneId);
                    if (entity instanceof EntityClone clone) {
                        if (clone.getJob() == EntityClone.CloneJob.FARMER) {
                            PacketHandler.INSTANCE.sendToServer(new SetFarmerChestPacket(waitingCloneId, pos));
                            mc.player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§aСундук выбран! Теперь можно включить складирование."));
                            net.minecraft.client.Minecraft.getInstance().setScreen(new com.sekwah.reskin.client.gui.screens.FarmerJobScreen(clone));
                        } else if (clone.getJob() == EntityClone.CloneJob.MINER) {
                            PacketHandler.INSTANCE.sendToServer(new SetMinerChestPacket(waitingCloneId, pos));
                            mc.player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§aСундук выбран! Теперь можно включить складирование."));
                            net.minecraft.client.Minecraft.getInstance().setScreen(new com.sekwah.reskin.client.gui.screens.MinerJobScreen(clone));
                        }
                    }
                    waitingCloneId = -1;
                    event.setCanceled(true);
                }
            }
        }
    }
    
    @SubscribeEvent
    public static void onPlayerInteract(PlayerInteractEvent.RightClickBlock event) {
        if (waitingCloneId != -1) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                if (event.getLevel().getBlockState(event.getPos()).is(Blocks.CHEST) || 
                    event.getLevel().getBlockState(event.getPos()).is(Blocks.TRAPPED_CHEST) ||
                    event.getLevel().getBlockState(event.getPos()).getBlock().getDescriptionId().contains("chest")) {
                    
                    Entity entity = event.getLevel().getEntity(waitingCloneId);
                    if (entity instanceof EntityClone clone) {
                        if (clone.getJob() == EntityClone.CloneJob.FARMER) {
                            PacketHandler.INSTANCE.sendToServer(new SetFarmerChestPacket(waitingCloneId, event.getPos()));
                            mc.player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§aСундук выбран! Теперь можно включить складирование."));
                            net.minecraft.client.Minecraft.getInstance().setScreen(new com.sekwah.reskin.client.gui.screens.FarmerJobScreen(clone));
                        } else if (clone.getJob() == EntityClone.CloneJob.MINER) {
                            PacketHandler.INSTANCE.sendToServer(new SetMinerChestPacket(waitingCloneId, event.getPos()));
                            mc.player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§aСундук выбран! Теперь можно включить складирование."));
                            net.minecraft.client.Minecraft.getInstance().setScreen(new com.sekwah.reskin.client.gui.screens.MinerJobScreen(clone));
                        }
                        waitingCloneId = -1;
                        event.setCanceled(true);
                    }
                }
            }
        }
    }
} 