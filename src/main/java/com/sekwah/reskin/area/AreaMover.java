package com.sekwah.reskin.area;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

@Mod.EventBusSubscriber
public class AreaMover {
    
    private static final List<AreaMover> activeMovers = new ArrayList<>();
    private static final int TICKS_PER_STEP = 5; // 0.25 seconds
    
    private final AreaManager.Area area;
    private final int totalSteps;
    private final boolean movingUp;
    private final ServerLevel level;
    
    // Store EVERYTHING at the start
    private final Map<BlockPos, BlockState> originalBlocks;
    private final List<Entity> originalEntities;
    private final Map<Entity, BlockPos> entityStartPositions;
    
    private int currentStep;
    private boolean isMoving;
    
    public AreaMover(AreaManager.Area area, int blocks, boolean up) {
        this.area = area;
        this.totalSteps = blocks;
        this.movingUp = up;
        this.level = area.getLevel();
        this.currentStep = 0;
        this.isMoving = false;
        
        // Capture EVERYTHING at start
        this.originalBlocks = area.getAllBlocks();
        this.originalEntities = area.getAllEntities();
        this.entityStartPositions = new HashMap<>();
        
        // Save entity starting positions
        for (Entity entity : originalEntities) {
            entityStartPositions.put(entity, entity.blockPosition());
        }
        
        System.out.println("AreaMover created: " + originalBlocks.size() + " blocks, " + originalEntities.size() + " entities");
    }
    
    public void startMoving() {
        if (!isMoving) {
            isMoving = true;
            activeMovers.add(this);
            System.out.println("Starting area " + area.getId() + " movement: " + totalSteps + " blocks " + (movingUp ? "up" : "down"));
        }
    }
    
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Iterator<AreaMover> iterator = activeMovers.iterator();
            while (iterator.hasNext()) {
                AreaMover mover = iterator.next();
                if (mover.tick()) {
                    iterator.remove();
                }
            }
        }
    }
    
    private boolean tick() {
        if (!isMoving) {
            return true;
        }
        
        // Move every TICKS_PER_STEP
        if (currentStep % TICKS_PER_STEP == 0) {
            performMoveStep();
        }
        
        currentStep++;
        
        if (currentStep >= totalSteps * TICKS_PER_STEP) {
            finishMoving();
            return true;
        }
        
        return false;
    }
    
    private void performMoveStep() {
        int stepNumber = currentStep / TICKS_PER_STEP + 1; // 1-based step number
        int yOffset = movingUp ? stepNumber : -stepNumber;
        
        System.out.println("Step " + stepNumber + "/" + totalSteps + " - moving by Y offset: " + yOffset);
        
        // 1. PLACE BLOCKS at new positions FIRST
        placeBlocksAtOffset(yOffset);
        
        // 2. MOVE ENTITIES to new positions IMMEDIATELY
        moveEntitiesToOffset(yOffset);
        
        // 3. CLEAR OLD POSITIONS LAST (including original positions on first step)
        if (stepNumber == 1) {
            clearOldPositions(0); // Clear original positions after moving
        } else {
            clearOldPositions(yOffset - (movingUp ? 1 : -1));
        }
    }
    
    private void clearOldPositions(int yOffset) {
        for (BlockPos originalPos : originalBlocks.keySet()) {
            BlockPos oldPos = originalPos.offset(0, yOffset, 0);
            level.setBlock(oldPos, Blocks.AIR.defaultBlockState(), 3);
        }
    }
    
    private void placeBlocksAtOffset(int yOffset) {
        for (Map.Entry<BlockPos, BlockState> entry : originalBlocks.entrySet()) {
            BlockPos originalPos = entry.getKey();
            BlockState state = entry.getValue();
            
            BlockPos newPos = originalPos.offset(0, yOffset, 0);
            level.setBlockAndUpdate(newPos, state);
        }
    }
    
            private void moveEntitiesToOffset(int yOffset) {
        for (Entity entity : originalEntities) {
            if (entity.isAlive() && !entity.isRemoved()) {
                BlockPos startPos = entityStartPositions.get(entity);
                if (startPos != null) {
                    BlockPos newPos = startPos.offset(0, yOffset, 0);
                    
                    double newX = newPos.getX() + 0.5;
                    double newY = newPos.getY() + 1.0;
                    double newZ = newPos.getZ() + 0.5;
                    
                    // FORCE move entity with ALL possible methods
                    entity.setPos(newX, newY, newZ);
                    entity.teleportTo(newX, newY, newZ);
                    entity.setDeltaMovement(0, 0, 0);
                    entity.fallDistance = 0;
                    
                    // For players, force teleport through connection
                    if (entity instanceof net.minecraft.server.level.ServerPlayer player) {
                        player.connection.teleport(newX, newY, newZ, player.getYRot(), player.getXRot());
                        // Force update player position
                        player.setPos(newX, newY, newZ);
                    }
                    
                    // Force entity to stay on the block
                    entity.setOnGround(true);
                    entity.setNoGravity(true);
                    
                    System.out.println("FORCED entity " + entity.getType().getDescriptionId() + " to " + newPos);
                }
            }
        }
    }
    
    private void finishMoving() {
        isMoving = false;
        
        // Restore gravity for all entities
        for (Entity entity : originalEntities) {
            if (entity.isAlive() && !entity.isRemoved()) {
                entity.setNoGravity(false);
                entity.setOnGround(true);
            }
        }
        
        // Update area bounds
        int finalOffset = movingUp ? totalSteps : -totalSteps;
        BlockPos newMinPos = area.getMinPos().offset(0, finalOffset, 0);
        BlockPos newMaxPos = area.getMaxPos().offset(0, finalOffset, 0);
        area.updateBounds(newMinPos, newMaxPos);
        
        System.out.println("Completed area " + area.getId() + " movement. New bounds: " + newMinPos + " to " + newMaxPos);
    }
    
    public boolean isMoving() {
        return isMoving;
    }
    
    public int getProgress() {
        return (currentStep * 100) / (totalSteps * TICKS_PER_STEP);
    }
}