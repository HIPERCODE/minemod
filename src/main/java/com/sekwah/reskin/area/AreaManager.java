package com.sekwah.reskin.area;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.*;

public class AreaManager {
    
    private static AreaManager instance;
    private final Map<Integer, Area> areas = new HashMap<>();
    private final Map<UUID, AreaSelection> playerSelections = new HashMap<>();
    private int nextAreaId = 1;
    
    public static AreaManager getInstance() {
        if (instance == null) {
            instance = new AreaManager();
        }
        return instance;
    }
    
    public Area createArea(BlockPos pos1, BlockPos pos2, ServerLevel level) {
        Area area = new Area(nextAreaId++, pos1, pos2, level);
        areas.put(area.getId(), area);
        return area;
    }
    
    public Area getArea(int id) {
        return areas.get(id);
    }
    
    public List<Integer> getAreaIds() {
        return new ArrayList<>(areas.keySet());
    }
    
    public void removeArea(int id) {
        areas.remove(id);
    }
    
    public void removeAllAreas() {
        areas.clear();
        nextAreaId = 1;
    }
    
    public int getAreaCount() {
        return areas.size();
    }
    
    public AreaSelection getPlayerSelection(UUID playerId) {
        return playerSelections.get(playerId);
    }
    
    public void setPlayerSelection(UUID playerId, AreaSelection selection) {
        playerSelections.put(playerId, selection);
    }
    
    public void clearPlayerSelection(UUID playerId) {
        playerSelections.remove(playerId);
    }
    
    public static class Area {
        private final int id;
        private BlockPos minPos;
        private BlockPos maxPos;
        private final ServerLevel level;
        
        public Area(int id, BlockPos pos1, BlockPos pos2, ServerLevel level) {
            this.id = id;
            this.level = level;
            
            this.minPos = new BlockPos(
                Math.min(pos1.getX(), pos2.getX()),
                Math.min(pos1.getY(), pos2.getY()),
                Math.min(pos1.getZ(), pos2.getZ())
            );
            this.maxPos = new BlockPos(
                Math.max(pos1.getX(), pos2.getX()),
                Math.max(pos1.getY(), pos2.getY()),
                Math.max(pos1.getZ(), pos2.getZ())
            );
        }
        
        public int getId() {
            return id;
        }
        
        public BlockPos getMinPos() {
            return minPos;
        }
        
        public BlockPos getMaxPos() {
            return maxPos;
        }
        
        public ServerLevel getLevel() {
            return level;
        }
        
        public void updateBounds(BlockPos newMinPos, BlockPos newMaxPos) {
            this.minPos = newMinPos;
            this.maxPos = newMaxPos;
        }
        
        public int getWidth() {
            return maxPos.getX() - minPos.getX() + 1;
        }
        
        public int getHeight() {
            return maxPos.getY() - minPos.getY() + 1;
        }
        
        public int getLength() {
            return maxPos.getZ() - minPos.getZ() + 1;
        }
        
        public int getVolume() {
            return getWidth() * getHeight() * getLength();
        }
        
        public Map<BlockPos, BlockState> getAllBlocks() {
            Map<BlockPos, BlockState> blocks = new HashMap<>();
            for (int x = minPos.getX(); x <= maxPos.getX(); x++) {
                for (int y = minPos.getY(); y <= maxPos.getY(); y++) {
                    for (int z = minPos.getZ(); z <= maxPos.getZ(); z++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        BlockState state = level.getBlockState(pos);
                        if (!state.isAir()) {
                            blocks.put(pos, state);
                        }
                    }
                }
            }
            return blocks;
        }
        
        public List<Entity> getAllEntities() {
            AABB bounds = new AABB(minPos, maxPos.offset(1, 1, 1));
            return level.getEntities(null, bounds);
        }
    }
    
    public static class AreaSelection {
        private BlockPos firstPos;
        private BlockPos secondPos;
        
        public AreaSelection() {}
        
        public BlockPos getFirstPos() {
            return firstPos;
        }
        
        public void setFirstPos(BlockPos pos) {
            this.firstPos = pos;
        }
        
        public BlockPos getSecondPos() {
            return secondPos;
        }
        
        public void setSecondPos(BlockPos pos) {
            this.secondPos = pos;
        }
        
        public boolean hasFirstPos() {
            return firstPos != null;
        }
        
        public boolean hasSecondPos() {
            return secondPos != null;
        }
        
        public boolean isComplete() {
            return firstPos != null && secondPos != null;
        }
    }
}