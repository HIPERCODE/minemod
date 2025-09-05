package com.sekwah.reskin.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class KrioCubeEntity extends Entity {
    
    private int age = 0;
    private int maxAge = 100; // Максимальное время жизни в тиках
    private float rotationX = 0;
    private float rotationY = 0;
    private float rotationZ = 0;
    private Player owner;
    
    public KrioCubeEntity(Level level, Player thrower) {
        super(ModEntities.KRIO_CUBE.get(), level);
        this.owner = thrower;
    }
    
    public KrioCubeEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }
    
    @Override
    protected void defineSynchedData() {
        // Не нужно синхронизировать данные для этой сущности
    }
    
    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        // Чтение данных из NBT
    }
    
    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        // Сохранение данных в NBT
    }
    
    public Player getOwner() {
        return owner;
    }
    
    @Override
    public void tick() {
        super.tick();
        
        // Вращение (и на клиенте, и на сервере)
        this.rotationX += 15.0f;
        this.rotationY += 12.0f;
        this.rotationZ += 18.0f;
        
        if (this.level().isClientSide) {
            return;
        }
        
        // Серверная логика
        this.age++;
        
        // Применяем гравитацию
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(motion.x, motion.y - 0.03, motion.z);
        
        // Применяем сопротивление воздуха
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.98, 0.98, 0.98));
        
        // Обновляем позицию на основе движения
        this.setPos(this.getX() + this.getDeltaMovement().x, 
                   this.getY() + this.getDeltaMovement().y, 
                   this.getZ() + this.getDeltaMovement().z);
        
        // Проверяем столкновения
        this.checkCollisions();
        
        // Удаляем если слишком старый
        if (this.age >= maxAge) {
            this.discard();
        }
    }
    
    private void checkCollisions() {
        // Проверяем столкновения с блоками
        Vec3 start = new Vec3(this.getX(), this.getY(), this.getZ());
        Vec3 end = new Vec3(this.getX() + this.getDeltaMovement().x, 
                           this.getY() + this.getDeltaMovement().y, 
                           this.getZ() + this.getDeltaMovement().z);
        
        ClipContext clipContext = new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this);
        HitResult hitResult = this.level().clip(clipContext);
        
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            this.handleBlockCollision((BlockHitResult) hitResult);
        }
        
        // Проверяем столкновения с сущностями
        AABB boundingBox = this.getBoundingBox().expandTowards(this.getDeltaMovement());
        for (Entity entity : this.level().getEntities(this, boundingBox)) {
            if (entity instanceof LivingEntity && entity != this.getOwner()) {
                this.handleEntityCollision(entity);
                break;
            }
        }
    }
    
    private void handleBlockCollision(BlockHitResult hitResult) {
        // При столкновении с блоком удаляем сущность
        this.discard();
    }
    
    private void handleEntityCollision(Entity target) {
        if (target instanceof LivingEntity) {
            LivingEntity livingTarget = (LivingEntity) target;
            
            // Создаём капсулу вокруг сущности
            this.createCapsule(livingTarget);
            
            // Удаляем КриоКуб
            this.discard();
        }
    }
    
    private void createCapsule(LivingEntity entity) {
        // Получаем размеры сущности
        AABB boundingBox = entity.getBoundingBox();
        double width = boundingBox.getXsize();
        double height = boundingBox.getYsize();
        
        // Определяем размеры капсулы (минимум 3x3x4 для высоты)
        int capsuleWidth = Math.max(3, (int) Math.ceil(width) + 2);
        int capsuleHeight = Math.max(4, (int) Math.ceil(height) + 3); // Увеличиваем минимальную высоту
        int capsuleDepth = Math.max(3, (int) Math.ceil(width) + 2);
        
        // Центр капсулы
        BlockPos center = entity.blockPosition();
        
        // Создаём капсулу
        for (int x = -capsuleWidth/2; x <= capsuleWidth/2; x++) {
            for (int y = 0; y <= capsuleHeight; y++) {
                for (int z = -capsuleDepth/2; z <= capsuleDepth/2; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    
                    // Проверяем, что блок не занят сущностью
                    if (!entity.getBoundingBox().intersects(new AABB(pos))) {
                        // Определяем тип блока
                        if (isWall(x, y, z, capsuleWidth, capsuleHeight, capsuleDepth)) {
                            // Стены, пол и потолок из железных блоков
                            this.level().setBlock(pos, Blocks.IRON_BLOCK.defaultBlockState(), 3);
                        } else if (isWindow(x, y, z, capsuleWidth, capsuleHeight, capsuleDepth)) {
                            // Окна из голубого стекла
                            this.level().setBlock(pos, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), 3);
                        }
                        // Внутреннее пространство оставляем пустым
                    }
                }
            }
        }
        
        // Создаём пол из железных блоков под капсулой
        for (int x = -capsuleWidth/2; x <= capsuleWidth/2; x++) {
            for (int z = -capsuleDepth/2; z <= capsuleDepth/2; z++) {
                BlockPos floorPos = center.offset(x, -1, z);
                this.level().setBlock(floorPos, Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
        }
        
        // Телепортируем сущность в центр капсулы
        entity.teleportTo(center.getX() + 0.5, center.getY() + 1, center.getZ() + 0.5);
    }
    
    private boolean isWall(int x, int y, int z, int width, int height, int depth) {
        // Стены, пол и потолок - это только внешние границы капсулы
        boolean isOuterWall = x == -width/2 || x == width/2 || 
                             y == 0 || y == height || 
                             z == -depth/2 || z == depth/2;
        
        // Если это внешняя стена, но не окно, то это железный блок
        return isOuterWall && !isWindow(x, y, z, width, height, depth);
    }
    
    private boolean isWindow(int x, int y, int z, int width, int height, int depth) {
        // Окна - это определённые позиции только на вертикальных стенах (не на полу и потолке)
        if (y > 0 && y < height && y >= height/2 - 1 && y <= height/2 + 1) {
            // Окна на боковых стенах (спереди и сзади) - делаем шире
            if ((x == -width/2 || x == width/2) && (z >= -1 && z <= 1)) {
                return true;
            }
            // Окна на боковых стенах (слева и справа) - делаем шире
            if ((z == -depth/2 || z == depth/2) && (x >= -1 && x <= 1)) {
                return true;
            }
        }
        return false;
    }
    
    public float getRotationX() {
        return rotationX;
    }
    
    public float getRotationY() {
        return rotationY;
    }
    
    public float getRotationZ() {
        return rotationZ;
    }
} 