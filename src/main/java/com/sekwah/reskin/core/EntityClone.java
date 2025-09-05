package com.sekwah.reskin.core;

import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import java.util.Collections;
import net.minecraft.world.entity.decoration.ArmorStand;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import java.util.function.Predicate;
import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Container;
import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import java.util.Comparator;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import java.util.UUID;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.ForgeMod;


public class EntityClone extends Mob {

    private static final EntityDataAccessor<Optional<UUID>> BOSS_UUID = SynchedEntityData.defineId(EntityClone.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> JOB_ID = SynchedEntityData.defineId(EntityClone.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> JOB_ACTIVE = SynchedEntityData.defineId(EntityClone.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<BlockPos>> FARMER_CHEST_POS = SynchedEntityData.defineId(EntityClone.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Optional<BlockPos>> MINER_CHEST_POS = SynchedEntityData.defineId(EntityClone.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<CompoundTag> MINER_PICKAXE = SynchedEntityData.defineId(EntityClone.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<CompoundTag> MINER_TARGET_MINERAL = SynchedEntityData.defineId(EntityClone.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Optional<BlockPos>> BED_POS = SynchedEntityData.defineId(EntityClone.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Boolean> IS_SLEEPING = SynchedEntityData.defineId(EntityClone.class, EntityDataSerializers.BOOLEAN);

    private int farmer_HarvestRadius = 50;
    private boolean farmer_ShouldDeposit = true;
    private boolean farmer_ShouldReplant = true;

    private int lumberjack_SearchRadius = 50;
    private boolean lumberjack_ShouldDeposit = true;

    private boolean miner_ShouldDeposit = true;
    private int miner_SearchRadius = 50;
    private ItemStack minerPickaxe = ItemStack.EMPTY;
    private ItemStack minerTargetMineral = ItemStack.EMPTY;
    private BlockPos minerChestPos = null;

    private int guard_PatrolRadius = 16;

    private int pathingFailures = 0;
    private BlockPos lastFailedTarget = null;
    private int pathTimeout = 0;

    private int waterStuckTicks = 0;
    private int depositTimer = 0;
    private BlockPos lastFarmBlock = null;
    private int idleTicks = 0;
    private BlockPos bedPos = null;
    private boolean isSleeping = false;

    public CloneJob prevJob = null;

    // Поля для записи движений (новая система Motion Capture)
    private boolean isMocapPlaying = false;

    public enum AggressionState {
        IDLE,
        ANGRY_OTHERS,
        ANGRY_ALL
    }

    public enum CloneJob {
        NONE,
        FARMER,
        LUMBERJACK,
        MINER,
        GUARD,
        BUILDER,
        FISHER
    }

    private enum FarmerState {
        IDLE,
        HARVESTING,
        PLANTING,
        DEPOSITING,
        WORKING,
        END_OF_DAY
    }

    private CloneJob pausedJob = null;
    private BlockPos jobTargetBlock = null;
    private BlockPos jobTargetContainer = null;
    private BlockPos farmerChestPos = null; // оставить для сервера и сохранения
    private FarmerState farmerState = FarmerState.IDLE;
    private final SimpleContainer inventory = new SimpleContainer(27);
    private static final Set<Item> CROP_ITEMS = Sets.newHashSet(Items.WHEAT, Items.WHEAT_SEEDS, Items.CARROT, Items.POTATO, Items.BEETROOT, Items.BEETROOT_SEEDS, Items.NETHER_WART);
    private static final Set<Item> LOG_ITEMS = Sets.newHashSet(Items.OAK_LOG, Items.SPRUCE_LOG, Items.BIRCH_LOG, Items.JUNGLE_LOG, Items.ACACIA_LOG, Items.DARK_OAK_LOG, Items.MANGROVE_LOG, Items.CHERRY_LOG, Items.OAK_SAPLING, Items.SPRUCE_SAPLING, Items.BIRCH_SAPLING, Items.JUNGLE_SAPLING, Items.ACACIA_SAPLING, Items.DARK_OAK_SAPLING, Items.MANGROVE_PROPAGULE, Items.CHERRY_SAPLING, Items.STICK);
    private static final Set<Item> MINERAL_ITEMS = Sets.newHashSet(
        Items.COBBLESTONE, Items.COAL, 
        Items.RAW_IRON, Items.IRON_INGOT,
        Items.RAW_COPPER, Items.COPPER_INGOT,
        Items.RAW_GOLD, Items.GOLD_INGOT,
        Items.DIAMOND, Items.EMERALD, Items.LAPIS_LAZULI, Items.REDSTONE, Items.DEEPSLATE
    );


    public CloneJob getJob() {
        return CloneJob.values()[this.entityData.get(JOB_ID)];
    }

    public void setJob(CloneJob job) {
        this.entityData.set(JOB_ID, job.ordinal());
        this.jobTargetBlock = null;
        this.jobTargetContainer = null;
        this.farmerState = job == CloneJob.FARMER ? FarmerState.HARVESTING : FarmerState.IDLE;
        this.pathingFailures = 0;
        this.lastFailedTarget = null;
        this.getNavigation().stop();
    }

    private String posture = "default";
    private ArmorStand sitSeat = null;
    private final Map<EquipmentSlot, ItemStack> equipment = new EnumMap<>(EquipmentSlot.class);
    private Vec3 targetPosition = null;
    private Float targetYaw = null;
    private Float targetPitch = null;
    private Float targetBodyYaw = null;
    private Float targetHeadYaw = null;
    private net.minecraft.world.entity.LivingEntity attackTarget = null;
    private boolean wasInAttackRange = false;
    private int attackCooldown = 0;
    private boolean lockRotation = false;
    private Float lockedYaw = null;
    private Float lockedPitch = null;
    private Float lockedBodyYaw = null;
    private Float lockedHeadYaw = null;
    private boolean isInvisibleForMobs = false;
    private AggressionState aggressionState = AggressionState.IDLE;
    public boolean isInvisibleForMobs() { return isInvisibleForMobs; }
    public void setInvisibleForMobs(boolean value) { this.isInvisibleForMobs = value; }

    @Override
    public boolean isPersistenceRequired() {
        return true;
    }

    public void setAggressionState(AggressionState state) {
        if (state != AggressionState.IDLE) {
            this.setJob(CloneJob.NONE);
        }
        this.aggressionState = state;
    }

    public EntityClone(EntityType<? extends Mob> p_21368_, Level p_21369_) {
        super(p_21368_, p_21369_);
        this.getNavigation().setCanFloat(true);
        this.farmer_ShouldDeposit = false;
        this.farmer_ShouldReplant = false;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(BOSS_UUID, Optional.empty());
        this.entityData.define(JOB_ID, CloneJob.NONE.ordinal());
        this.entityData.define(JOB_ACTIVE, false);
        this.entityData.define(FARMER_CHEST_POS, Optional.empty());
        this.entityData.define(MINER_CHEST_POS, Optional.empty());
        this.entityData.define(MINER_PICKAXE, new CompoundTag());
        this.entityData.define(MINER_TARGET_MINERAL, new CompoundTag());
        this.entityData.define(BED_POS, Optional.empty());
        this.entityData.define(IS_SLEEPING, false);
    }

    public boolean isJobActive() { return this.entityData.get(JOB_ACTIVE); }
    public void setJobActive(boolean active) {
        this.entityData.set(JOB_ACTIVE, active);
        
        if (!this.level().isClientSide) {
            if (this.getJob() == CloneJob.FARMER) {
                if (active) {
                    // Работа начинается - переводим в состояние WORKING
                    this.farmerState = FarmerState.WORKING;
                } else {
                    // Работа останавливается - если есть что доставлять и включена доставка, переводим в END_OF_DAY
                    if (this.farmer_ShouldDeposit && this.getFarmerChestPos() != null && hasDepositItems()) {
                        this.farmerState = FarmerState.END_OF_DAY;
                    } else {
                        this.farmerState = FarmerState.IDLE;
                    }
                }
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        if (this.getBossUUID().isPresent()) {
            pCompound.putUUID("BossUUID", this.getBossUUID().get());
        }
        pCompound.putInt("JobId", this.getJob().ordinal());
        pCompound.putBoolean("JobActive", this.isJobActive());
        // Save job settings
        pCompound.putInt("FarmerHarvestRadius", this.farmer_HarvestRadius);
        pCompound.putBoolean("FarmerShouldDeposit", this.farmer_ShouldDeposit);
        pCompound.putBoolean("FarmerShouldReplant", this.farmer_ShouldReplant);
        if (this.farmerChestPos != null) {
            pCompound.putLong("FarmerChestPos", this.farmerChestPos.asLong());
        }
        pCompound.putInt("LumberjackSearchRadius", this.lumberjack_SearchRadius);
        pCompound.putBoolean("LumberjackShouldDeposit", this.lumberjack_ShouldDeposit);
        pCompound.putBoolean("MinerShouldDeposit", this.miner_ShouldDeposit);
        pCompound.putInt("MinerSearchRadius", this.miner_SearchRadius);
        if (!this.minerPickaxe.isEmpty()) {
            pCompound.put("MinerPickaxe", this.minerPickaxe.save(new CompoundTag()));
        }
        if (!this.minerTargetMineral.isEmpty()) {
            pCompound.put("MinerTargetMineral", this.minerTargetMineral.save(new CompoundTag()));
        }
        if (this.minerChestPos != null) {
            pCompound.putLong("MinerChestPos", this.minerChestPos.asLong());
        }
        pCompound.putInt("GuardPatrolRadius", this.guard_PatrolRadius);
        pCompound.putString("FarmerState", this.farmerState.name());
        if (this.bedPos != null) {
            pCompound.putLong("BedPos", this.bedPos.asLong());
        }
        pCompound.putBoolean("IsSleeping", this.isSleeping);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.hasUUID("BossUUID")) {
            this.setBossUUID(Optional.of(pCompound.getUUID("BossUUID")));
        }
        if (pCompound.contains("JobId")) {
            this.setJob(CloneJob.values()[pCompound.getInt("JobId")]);
        }
        if (pCompound.contains("JobActive")) {
            this.setJobActive(pCompound.getBoolean("JobActive"));
        }
        this.farmer_HarvestRadius = pCompound.getInt("FarmerHarvestRadius");
        this.farmer_ShouldDeposit = pCompound.getBoolean("FarmerShouldDeposit");
        this.farmer_ShouldReplant = pCompound.getBoolean("FarmerShouldReplant");
        if (pCompound.contains("FarmerChestPos")) {
            this.farmerChestPos = BlockPos.of(pCompound.getLong("FarmerChestPos"));
            this.entityData.set(FARMER_CHEST_POS, Optional.ofNullable(this.farmerChestPos));
        } else {
            this.farmerChestPos = null;
            this.entityData.set(FARMER_CHEST_POS, Optional.empty());
        }
        this.lumberjack_SearchRadius = pCompound.getInt("LumberjackSearchRadius");
        this.lumberjack_ShouldDeposit = pCompound.getBoolean("LumberjackShouldDeposit");
        this.miner_ShouldDeposit = pCompound.getBoolean("MinerShouldDeposit");
        this.miner_SearchRadius = pCompound.getInt("MinerSearchRadius");
        if (pCompound.contains("MinerPickaxe")) {
            this.minerPickaxe = ItemStack.of(pCompound.getCompound("MinerPickaxe"));
        }
        if (pCompound.contains("MinerTargetMineral")) {
            this.minerTargetMineral = ItemStack.of(pCompound.getCompound("MinerTargetMineral"));
        }
        if (pCompound.contains("MinerChestPos")) {
            this.minerChestPos = BlockPos.of(pCompound.getLong("MinerChestPos"));
            this.entityData.set(MINER_CHEST_POS, Optional.ofNullable(this.minerChestPos));
        } else {
            this.minerChestPos = null;
            this.entityData.set(MINER_CHEST_POS, Optional.empty());
        }
        this.guard_PatrolRadius = pCompound.getInt("GuardPatrolRadius");
        if (pCompound.contains("FarmerState")) {
            try {
                this.farmerState = FarmerState.valueOf(pCompound.getString("FarmerState"));
            } catch (IllegalArgumentException e) {
                this.farmerState = FarmerState.IDLE;
            }
        }
        if (pCompound.contains("BedPos")) {
            this.bedPos = BlockPos.of(pCompound.getLong("BedPos"));
            this.entityData.set(BED_POS, Optional.ofNullable(this.bedPos));
        }
        if (pCompound.contains("IsSleeping")) {
            this.isSleeping = pCompound.getBoolean("IsSleeping");
            this.entityData.set(IS_SLEEPING, this.isSleeping);
        } else {
            this.isSleeping = false;
            this.entityData.set(IS_SLEEPING, false);
        }
    }

    public BlockPos getFarmerChestPos() {
        if (this.level().isClientSide) {
            Optional<BlockPos> synced = this.entityData.get(FARMER_CHEST_POS);
            return synced.orElse(null);
        } else {
            return this.farmerChestPos;
        }
    }
    public void setFarmerChestPos(BlockPos pos) {
        this.farmerChestPos = pos;
        this.entityData.set(FARMER_CHEST_POS, Optional.ofNullable(pos));
    }

    public void setPosture(String posture) {
        this.posture = posture;
        if (sitSeat != null && !this.isPassenger()) {
            sitSeat.remove(RemovalReason.DISCARDED);
            sitSeat = null;
        }
        switch (posture) {
            case "lay":
                this.setPose(Pose.SLEEPING);
                if (sitSeat != null) {
                    sitSeat.remove(RemovalReason.DISCARDED);
                    sitSeat = null;
                }
                break;
            case "sit":
                this.setPose(Pose.SITTING);
                if (sitSeat == null && !this.isPassenger() && !this.level().isClientSide) {
                    sitSeat = new ArmorStand(this.level(), this.getX(), this.getY() - 2.2, this.getZ());
                    sitSeat.setInvisible(true);
                    sitSeat.setNoGravity(true);
                    this.level().addFreshEntity(sitSeat);
                    this.startRiding(sitSeat, true);
                }
                break;
            default:
                this.setPose(Pose.STANDING);
                if (sitSeat != null) {
                    this.stopRiding();
                    sitSeat.remove(RemovalReason.DISCARDED);
                    sitSeat = null;
                }
                break;
        }
    }

    public String getPosture() {
        return posture;
    }

    public void setCloneName(String name) {
        this.setCustomName(Component.literal(name));
        this.setCustomNameVisible(true);
    }
    
    public String getCloneName() {
        Component customName = this.getCustomName();
        return customName != null ? customName.getString() : "";
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return java.util.Arrays.asList(
            equipment.getOrDefault(EquipmentSlot.HEAD, ItemStack.EMPTY),
            equipment.getOrDefault(EquipmentSlot.CHEST, ItemStack.EMPTY),
            equipment.getOrDefault(EquipmentSlot.LEGS, ItemStack.EMPTY),
            equipment.getOrDefault(EquipmentSlot.FEET, ItemStack.EMPTY)
        );
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return equipment.getOrDefault(slot, ItemStack.EMPTY);
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        // Для шахтёра, если устанавливаем предмет в главную руку, сохраняем его как кирку
        if (this.getJob() == CloneJob.MINER && slot == EquipmentSlot.MAINHAND && isPickaxe(stack.getItem())) {
            this.minerPickaxe = stack.copy();
        }
        equipment.put(slot, stack.copy());
    }

    @Override
    public net.minecraft.world.entity.HumanoidArm getMainArm() {
        return net.minecraft.world.entity.HumanoidArm.RIGHT;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isSleeping()) {
            return false; // Спящий клон не получает урон
        }
        if (isMocapPlaying()) {
            System.out.println("Клон " + this.getCloneName() + " получил урон " + amount + " от " + source.getMsgId() + " но игнорирует его");
            System.out.println("Источник урона: " + source.getDirectEntity() + " -> " + source.getEntity());
            return false; // Клон не получает урон во время воспроизведения записи
        }
        boolean result = super.hurt(source, amount);
        this.getNavigation().stop();
        return result;
    }

    @Override
    public boolean isPushable() {
        return !this.isSleeping() && super.isPushable();
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isSleeping() && super.canBeCollidedWith();
    }

    @Override
    public void tick() {
        super.tick();
        
        // Обновление воспроизведения записи движений теперь обрабатывается в Playing.onTick()
        
        // Если воспроизводится запись, пропускаем обычную логику ИИ
        if (isMocapPlaying()) {
            // Отключаем гравитацию во время воспроизведения
            this.setNoGravity(true);
            
            // Убеждаемся, что клон остается активным
            this.setInvisible(false);
            
            // Отключаем урон от падения
            this.fallDistance = 0.0f;
            
            // Дополнительная защита от урона
            this.setInvulnerable(true);
            
            // Восстанавливаем здоровье каждый тик
            if (this.getHealth() < this.getMaxHealth()) {
                this.setHealth(this.getMaxHealth());
            }
            
            // Проверяем что клон не мертв
            if (this.isDeadOrDying()) {
                System.out.println("КЛОН " + this.getCloneName() + " МЕРТВ! Восстанавливаем...");
                this.setHealth(this.getMaxHealth());
                // Не используем setRemoved, так как это может вызвать проблемы
            }
            
            // Дополнительная защита от падения
            if (this.getY() < this.level().getMinBuildHeight() + 5) {
                System.out.println("КЛОН " + this.getCloneName() + " ПАДАЕТ! Поднимаем...");
                this.moveTo(this.getX(), this.level().getMinBuildHeight() + 10, this.getZ(), this.getYRot(), this.getXRot());
                this.fallDistance = 0.0f;
            }
            
            // Добавляем отладочную информацию
            if (this.tickCount % 20 == 0) { // Каждую секунду
                System.out.println("Клон " + this.getCloneName() + " воспроизводит запись. Позиция: " + 
                    this.getX() + ", " + this.getY() + ", " + this.getZ() + " Здоровье: " + this.getHealth() + 
                    " Мертв: " + this.isDeadOrDying() + " Удален: " + this.isRemoved());
            }
            
            return;
        } else {
            // Включаем гравитацию обратно
            this.setNoGravity(false);
            this.setInvulnerable(false);
        }

        

        if (this.isSleeping() && this.getBedPos() != null) {

            if (!this.blockPosition().closerThan(this.getBedPos(), 2.0)) {

                BlockState bedState = this.level().getBlockState(this.getBedPos());
                double xPos = this.getBedPos().getX() + 0.5;
                double zPos = this.getBedPos().getZ() + 0.5;
                
                if (bedState.getBlock() instanceof BedBlock) {
                    net.minecraft.core.Direction bedDirection = bedState.getValue(BedBlock.FACING);
                    

                    switch (bedDirection) {
                        case NORTH -> {
                            xPos = this.getBedPos().getX() + 0.5;
                            zPos = this.getBedPos().getZ() + 0.5;
                        }
                        case SOUTH -> {
                            xPos = this.getBedPos().getX() + 0.5;
                            zPos = this.getBedPos().getZ() + 0.5;
                        }
                        case WEST -> {
                            xPos = this.getBedPos().getX() + 0.5;
                            zPos = this.getBedPos().getZ() + 0.5;
                        }
                        case EAST -> {
                            xPos = this.getBedPos().getX() + 0.5;
                            zPos = this.getBedPos().getZ() + 0.5;
                        }
                    }
                }
                
                this.getNavigation().moveTo(xPos, this.getBedPos().getY() + 0.5625, zPos, 0.5);
            } else if (this.getNavigation().isDone() || this.blockPosition().closerThan(this.getBedPos(), 1.0)) {
                this.getNavigation().stop();
                this.setPose(Pose.SLEEPING);
                

                BlockState bedState = this.level().getBlockState(this.getBedPos());
                double xPos = this.getBedPos().getX() + 0.5;
                double zPos = this.getBedPos().getZ() + 0.5;
                
                if (bedState.getBlock() instanceof BedBlock) {
                    net.minecraft.core.Direction bedDirection = bedState.getValue(BedBlock.FACING);
                    

                    switch (bedDirection) {
                        case NORTH -> {
                            xPos = this.getBedPos().getX() + 0.5;
                            zPos = this.getBedPos().getZ() + 0.5;
                        }
                        case SOUTH -> {
                            xPos = this.getBedPos().getX() + 0.5;
                            zPos = this.getBedPos().getZ() + 0.5;
                        }
                        case WEST -> {
                            xPos = this.getBedPos().getX() + 0.5;
                            zPos = this.getBedPos().getZ() + 0.5;
                        }
                        case EAST -> {
                            xPos = this.getBedPos().getX() + 0.5;
                            zPos = this.getBedPos().getZ() + 0.5;
                        }
                    }
                }
                
                this.setPos(xPos, this.getBedPos().getY() + 0.5625, zPos);
                this.setDeltaMovement(0, 0, 0);
                
                        if (!this.blockPosition().equals(this.getBedPos()) && !this.blockPosition().equals(this.getBedPos().above())) {
            this.setPos(this.getBedPos().getX() + 0.5, this.getBedPos().getY() + 0.5625, this.getBedPos().getZ() + 0.5);
        }
        
        if (bedState.getBlock() instanceof BedBlock && !bedState.getValue(BedBlock.OCCUPIED)) {
                    net.minecraft.core.Direction bedDirection = bedState.getValue(BedBlock.FACING);
                    float yaw = switch (bedDirection) {
                        case NORTH -> 0.0f;
                        case SOUTH -> 180.0f;
                        case WEST -> 90.0f;
                        case EAST -> 270.0f;
                        default -> 0.0f;
                    };
                    this.setYRot(yaw);
                    this.setYBodyRot(yaw);
                    this.setYHeadRot(yaw);
                } else {
                    this.setYRot(0);
                    this.setXRot(0);
                }
                // Блокируем все другие действия
                this.attackTarget = null;
                this.targetPosition = null;
                this.aggressionState = AggressionState.IDLE;
            }
            return;
        }
        

        if (!this.isSleeping()) {
            this.setPose(Pose.STANDING);
        }
        
        if (this.getJob() == CloneJob.FARMER) {
        }
        

        
                // Если у клона есть работа, работа не активна, и это не фермер в состоянии END_OF_DAY, то выходим
        if (this.getJob() != CloneJob.NONE && !this.isJobActive() && !(this.getJob() == CloneJob.FARMER && this.farmerState == FarmerState.END_OF_DAY)) {
            return;
        }

        // Если клон спит, не выполняем никакую другую логику
        if (this.isSleeping()) {
            return;
        }
        
        // Если клон сейчас идёт к цели или атакует — просто не выполнять AI, но не сбрасывать профессию
        if (this.attackTarget != null || this.targetPosition != null || this.aggressionState != AggressionState.IDLE) {
            // Только движение/атака, AI не выполняем
            // Профессию не сбрасываем!
        } else {
            switch (getJob()) {
                case FARMER -> tickFarmer();
                case LUMBERJACK -> tickLumberjack();
                case MINER -> tickMiner();
                case GUARD -> tickGuard();
                case BUILDER, FISHER, NONE -> {
                    // TODO: implement other jobs
                }
            }
        }

        if (attackCooldown > 0) attackCooldown--;
        if (attackTarget != null && attackTarget.isAlive()) {
            double dist = this.distanceTo(attackTarget);
            this.getNavigation().moveTo(attackTarget, 1.2);
            boolean inRange = dist < 2.5 && this.getSensing().hasLineOfSight(attackTarget);
            if (inRange && attackCooldown == 0) {
                this.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
                this.doHurtTarget(attackTarget);
                attackCooldown = 20;
            }
        } else {
            attackTarget = null;
            if (this.aggressionState != AggressionState.IDLE) {
                Predicate<LivingEntity> targetPredicate = (entity) ->
                    entity != this &&
                    entity.isAttackable() &&
                    entity.isAlive() &&
                    !(this.aggressionState == AggressionState.ANGRY_OTHERS && entity instanceof EntityClone);

                List<LivingEntity> potentialTargets = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(16.0D), targetPredicate);
                if (!potentialTargets.isEmpty()) {
                     LivingEntity nearest = this.level().getNearestEntity(potentialTargets, TargetingConditions.forCombat(), this, this.getX(), this.getEyeY(), this.getZ());
                     this.setTarget(nearest);
                }
            }
        }
        // Handle attack target movement
        if(this.attackTarget != null && this.aggressionState != AggressionState.IDLE) {
            this.getNavigation().moveTo(this.attackTarget, 1.2D);
        }
        // Если заблокирован поворот, возвращаем нужные углы каждый тик
        if (lockRotation) {
            if (lockedYaw != null) this.setYRot(lockedYaw);
            if (lockedPitch != null) this.setXRot(lockedPitch);
            if (lockedBodyYaw != null) this.setYBodyRot(lockedBodyYaw);
            if (lockedHeadYaw != null) this.setYHeadRot(lockedHeadYaw);
        }


        
        if (this.targetPosition != null && !this.isSleeping()) {
            this.getNavigation().stop();
            
            double dx = targetPosition.x - this.getX();
            double dz = targetPosition.z - this.getZ();
            double dy = targetPosition.y - this.getY();
            double distSq = dx * dx + dz * dz + dy * dy;
            double dist = Math.sqrt(distSq);
            double stopDistance = 0.5;



            float targetYaw = (float)(Math.toDegrees(Math.atan2(-dx, dz)));
            float currentYaw = this.getYRot();
            float newYaw = lerpAngle(currentYaw, targetYaw, 0.15f);
            this.setYRot(newYaw);
            this.setYBodyRot(newYaw);
            this.setYHeadRot(newYaw);

            if (dist > stopDistance) {
                double speed = 0.18;
                double motionX = -Math.sin(Math.toRadians(newYaw)) * speed;
                double motionZ = Math.cos(Math.toRadians(newYaw)) * speed;
                
                if (!this.isInWaterOrBubble() && !this.isPassenger()) {
                    boolean shouldJump = false;
                    double currentY = this.getY();
                    double lookYaw = Math.toRadians(newYaw);
                    double checkDist = 0.7;
                    double checkX = this.getX() - Math.sin(lookYaw) * checkDist;
                    double checkZ = this.getZ() + Math.cos(lookYaw) * checkDist;
                    
                    BlockPos frontPos = new BlockPos(
                        (int)Math.floor(checkX),
                        (int)Math.floor(currentY),
                        (int)Math.floor(checkZ)
                    );
                    BlockPos headPos = new BlockPos(
                        (int)Math.floor(checkX),
                        (int)Math.floor(currentY + 1.1),
                        (int)Math.floor(checkZ)
                    );
                    
                    if (this.level().getBlockState(frontPos).isSolidRender(this.level(), frontPos) && 
                        !this.level().getBlockState(headPos).isSolidRender(this.level(), headPos)) {
                        shouldJump = true;
                    }
                    
                    if (shouldJump && this.onGround()) {
                        this.setDeltaMovement(motionX, 0.42, motionZ);
                    } else {
                        this.setDeltaMovement(motionX, this.getDeltaMovement().y, motionZ);
                    }
                    
                    this.setSpeed((float)speed);
                    

                }
            } else {
                this.setDeltaMovement(0, 0, 0);
                this.getNavigation().stop();
                this.applyTargetRotation();
                this.lockRotation = true;
                this.lockedYaw = this.targetYaw;
                this.lockedPitch = this.targetPitch;
                this.lockedBodyYaw = this.targetBodyYaw;
                this.lockedHeadYaw = this.targetHeadYaw;
                this.targetPosition = null;
                this.targetYaw = null;
                this.targetPitch = null;
                this.targetBodyYaw = null;
                this.targetHeadYaw = null;
                if (this.prevJob != null) {
                    this.setJob(this.prevJob);
                    this.prevJob = null;
                }
            }
        }
    }

    public void setTargetPosition(Vec3 pos) {
        this.targetPosition = pos;
        lockRotation = false;
        lockedYaw = null;
        lockedPitch = null;
        lockedBodyYaw = null;
        lockedHeadYaw = null;
    }
    
    public Vec3 getTargetPosition() {
        return this.targetPosition;
    }
    public void setTargetRotation(float yaw, float pitch, float bodyYaw, float headYaw) {
        this.targetYaw = yaw;
        this.targetPitch = pitch;
        this.targetBodyYaw = bodyYaw;
        this.targetHeadYaw = headYaw;
        this.lockedYaw = yaw;
        this.lockedPitch = pitch;
        this.lockedBodyYaw = bodyYaw;
        this.lockedHeadYaw = headYaw;
        lockRotation = false;
    }
    public void applyTargetRotation() {
        if (targetYaw != null) {
            this.setYRot(targetYaw);
        }
        if (targetPitch != null) {
            this.setXRot(targetPitch);
        }
        if (targetBodyYaw != null) {
            this.setYBodyRot(targetBodyYaw);
        }
        if (targetHeadYaw != null) {
            this.setYHeadRot(targetHeadYaw);
        }
    }

    private boolean navigateTo(BlockPos pos) {
        if (pos == null) return false;
        // Optimization: if we are already moving to this target, don't create a new path
        if (!this.getNavigation().isDone() && this.getNavigation().getTargetPos() != null && this.getNavigation().getTargetPos().equals(pos)) {
            return true;
        }
        Path path = this.getNavigation().createPath(pos, 0);
        if (path != null && path.canReach()) {
            this.getNavigation().moveTo(path, 1.0D);
            // Pathing succeeded, reset counters for any previous failure.
            this.pathingFailures = 0;
            this.lastFailedTarget = null;
            return true;
        } else {
            // Pathing failed
            if (pos.equals(this.lastFailedTarget)) {
                this.pathingFailures++;
            } else {
                this.pathingFailures = 1;
                this.lastFailedTarget = pos;
            }
            return false;
        }
    }

    private boolean navigateTo(Entity entity) {
        if (entity == null) return false;
        return navigateTo(entity.blockPosition());
    }

    // В tickFarmer уже есть проверки farmer_ShouldDeposit и farmer_ShouldReplant — убедиться, что они используются везде
    // В методе посадки семян (plantSeed) и при поиске свободной грядки — добавить проверку this.farmer_ShouldReplant
    private void tickFarmer() {
        if (this.level().isClientSide) return;
        if (this.isSleeping) return; // Не выполняем AI фермера во время сна
        depositTimer++;
        
        // Если работа не активна и не в состоянии END_OF_DAY, не выполняем AI
        if (!this.isJobActive() && this.farmerState != FarmerState.END_OF_DAY) {
            return;
        }
        
        // Проверяем, нужно ли закончить рабочий день
        if (this.farmerState == FarmerState.END_OF_DAY) {
            if (this.farmer_ShouldDeposit && this.getFarmerChestPos() != null && hasDepositItems()) {
                if (this.blockPosition().closerThan(this.getFarmerChestPos(), 3.0)) {
                    depositItems(this.getFarmerChestPos());
                    // Проверяем, остался ли еще урожай для доставки
                    if (hasDepositItems()) {
                        // Еще есть что доставлять, остаемся в END_OF_DAY
                        idleTicks = 0;
                        return;
                    } else {
                        // Весь урожай доставлен, переходим в IDLE
                        this.farmerState = FarmerState.IDLE;
                    }
                } else {
                    boolean path = this.getNavigation().moveTo(this.getFarmerChestPos().getX() + 0.5, this.getFarmerChestPos().getY() + 1, this.getFarmerChestPos().getZ() + 0.5, 1.0);
                    if (!path) {
                        // Путь к сундуку недоступен, но не переходим в IDLE - пробуем снова
                    }
                }
                idleTicks = 0;
                return;
            } else {
                // Нет урожая для доставки или не настроена доставка
                this.farmerState = FarmerState.IDLE;
            }
        }
        
        // --- Анти-застревание в воде ---
        if (this.isInWaterOrBubble() || !this.level().getBlockState(this.blockPosition().below()).getFluidState().isEmpty()) {
            waterStuckTicks++;
            BlockPos safe = BlockPos.findClosestMatch(this.blockPosition(), 8, 2, pos -> this.level().getBlockState(pos).getFluidState().isEmpty() && this.level().getBlockState(pos.below()).isSolid()).orElse(null);
            if (safe != null && !this.blockPosition().closerThan(safe, 1.5)) {
                this.getNavigation().moveTo(safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5, 1.0);
            }
            if (waterStuckTicks > 40 && safe != null) {
                this.teleportTo(safe.getX() + 0.5, safe.getY() + 0.1, safe.getZ() + 0.5);
                waterStuckTicks = 0;
                BlockPos farm = BlockPos.findClosestMatch(this.blockPosition(), this.farmer_HarvestRadius, 8, pos -> this.level().getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.FarmBlock).orElse(null);
                if (farm != null) {
                    this.getNavigation().moveTo(farm.getX() + 0.5, farm.getY(), farm.getZ() + 0.5, 1.0);
                }
            }
            idleTicks = 0;
            return;
        } else {
            waterStuckTicks = 0;
        }
        // Таймаут на попытку дойти до цели
        if (!this.getNavigation().isDone()) {
            pathTimeout++;
            if (pathTimeout > 40) {
                this.getNavigation().stop();
                pathTimeout = 0;
                idleTicks = 0;
                return;
            }
        } else {
            pathTimeout = 0;
        }
        if (this.getNavigation().isDone()) {
            idleTicks++;
            if (idleTicks > 20) { // Более агрессивно сбрасываем задачу
                idleTicks = 0;
                this.getNavigation().stop();
            }
        } else {
            idleTicks = 0;
        }
        if (lastFarmBlock != null && this.blockPosition().distSqr(lastFarmBlock) > 100) {
            this.getNavigation().moveTo(lastFarmBlock.getX() + 0.5, lastFarmBlock.getY(), lastFarmBlock.getZ() + 0.5, 1.0);
            return;
        }
        
        // Во время работы НЕ ходим к сундуку автоматически, только в конце рабочего дня
        // Убираем автоматическую доставку во время работы
        // Подбирать предметы даже из воды, если они в радиусе 2.5 блока
        ItemEntity nearestItem = this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(6),
            item -> CROP_ITEMS.contains(item.getItem().getItem()) && this.inventory.canAddItem(item.getItem())
        ).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (nearestItem != null && this.distanceToSqr(nearestItem) < 2.5 * 2.5) {
            this.pickUpItem(nearestItem);
            idleTicks = 0;
            return;
        } else if (nearestItem != null) {
            this.getNavigation().moveTo(nearestItem.getX(), nearestItem.getY(), nearestItem.getZ(), 1.0);
            idleTicks = 0;
            return;
        }
        Optional<BlockPos> crop = BlockPos.findClosestMatch(this.blockPosition(), this.farmer_HarvestRadius, 8, pos -> {
            BlockState state = this.level().getBlockState(pos);
            boolean notInWater = this.level().getBlockState(pos).getFluidState().isEmpty();
            return notInWater && state.getBlock() instanceof net.minecraft.world.level.block.CropBlock cropBlock && cropBlock.isMaxAge(state);
        });
        if (crop.isPresent()) {
            BlockPos target = crop.get();
            lastFarmBlock = target;
            if (this.blockPosition().closerThan(target, 2.0)) {
                this.level().destroyBlock(target, true, this);
            } else {
                this.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
            }
            return;
        }
        Optional<BlockPos> farmland = BlockPos.findClosestMatch(this.blockPosition(), this.farmer_HarvestRadius, 8, pos -> {
            BlockState ground = this.level().getBlockState(pos);
            BlockState above = this.level().getBlockState(pos.above());
            boolean notInWater = this.level().getBlockState(pos).getFluidState().isEmpty();
            return notInWater && ground.getBlock() instanceof net.minecraft.world.level.block.FarmBlock && above.isAir();
        });
        if (farmland.isPresent() && hasSeeds() && this.farmer_ShouldReplant) {
            BlockPos target = farmland.get();
            lastFarmBlock = target;
            if (this.blockPosition().closerThan(target, 2.0)) {
                plantSeed(target);
            } else {
                this.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
            }
            return;
        }
        this.getNavigation().stop();
    }

    private void tickLumberjack() {
        if (isInventoryFull()) {
            if (this.lumberjack_ShouldDeposit && this.getFarmerChestPos() != null && !this.inventory.isEmpty()) {
                if (this.blockPosition().closerThan(this.getFarmerChestPos(), 3.0)) {
                    depositItems(this.getFarmerChestPos());
                } else {
                    this.getNavigation().moveTo(this.getFarmerChestPos().getX() + 0.5, this.getFarmerChestPos().getY() + 1, this.getFarmerChestPos().getZ() + 0.5, 1.0);
                }
                return;
            }
            return;
        }

        if (jobTargetBlock == null || !isLog(this.level().getBlockState(jobTargetBlock))) {
            this.getNavigation().stop();
            findNearbyTree(this.lumberjack_SearchRadius).ifPresentOrElse(
                pos -> jobTargetBlock = pos,
                () -> {
                    if (this.lumberjack_ShouldDeposit && this.getFarmerChestPos() != null && !this.inventory.isEmpty()) {
                        if (this.blockPosition().closerThan(this.getFarmerChestPos(), 3.0)) {
                            depositItems(this.getFarmerChestPos());
                        } else {
                            this.getNavigation().moveTo(this.getFarmerChestPos().getX() + 0.5, this.getFarmerChestPos().getY() + 1, this.getFarmerChestPos().getZ() + 0.5, 1.0);
                        }
                    }
                }
            );
        }

        if (jobTargetBlock != null) {
            if (!navigateTo(jobTargetBlock)) {
                if (pathingFailures > 5) jobTargetBlock = null; // Give up
                return;
            }

            if (this.getNavigation().isDone() && this.position().distanceToSqr(Vec3.atCenterOf(jobTargetBlock)) > 4.0) {
                return; // Stuck, will re-path next tick
            }

            if (this.position().distanceToSqr(Vec3.atCenterOf(jobTargetBlock)) < 4.0) { // Increased range for chopping
                // Chop the whole tree down
                BlockPos base = jobTargetBlock;
                while(isLog(this.level().getBlockState(base))) {
                    this.level().destroyBlock(base, true, this);
                    base = base.above();
                }
                this.getNavigation().stop();
                jobTargetBlock = null; // Tree is chopped
            }
        }
    }

    private void tickMiner() {
        if (this.level().isClientSide) return;
        if (this.isSleeping) return; // Не выполняем AI шахтера во время сна
        
        // Проверяем кирку
        ItemStack currentPickaxe = this.getMinerPickaxe();
        if (currentPickaxe.isEmpty()) {
            this.setJobActive(false);
            this.getBossUUID().ifPresent(bossUUID -> {
                Player boss = this.level().getPlayerByUUID(bossUUID);
                if (boss != null) {
                    boss.sendSystemMessage(Component.literal("§cУ работника " + this.getCustomName().getString() + " отсутствует кирка!"));
                }
            });
            return;
        }
        
        // Проверяем повреждение кирки - только если она полностью сломана
        if (currentPickaxe.getDamageValue() >= currentPickaxe.getMaxDamage()) {
            this.setJobActive(false);
            this.getBossUUID().ifPresent(bossUUID -> {
                Player boss = this.level().getPlayerByUUID(bossUUID);
                if (boss != null) {
                    boss.sendSystemMessage(Component.literal("§cУ работника " + this.getCustomName().getString() + " повреждена кирка!"));
                }
            });
            return;
        }
        

        
        // Проверяем инвентарь - если полный, идём к сундуку
        if (isInventoryFull()) {
            System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | inventory is full");
            if (this.miner_ShouldDeposit && this.getMinerChestPos() != null && !this.inventory.isEmpty()) {
                System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | going to chest at: " + this.getMinerChestPos());
                if (this.blockPosition().closerThan(this.getMinerChestPos(), 3.0)) {
                    System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | depositing items to chest");
                    depositItems(this.getMinerChestPos());
                } else {
                    this.getNavigation().moveTo(this.getMinerChestPos().getX() + 0.5, this.getMinerChestPos().getY() + 1, this.getMinerChestPos().getZ() + 0.5, 1.0);
                }
                return;
            } else {
                System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | shouldDeposit=" + this.miner_ShouldDeposit + " | chestPos=" + this.getMinerChestPos() + " | inventoryEmpty=" + this.inventory.isEmpty());
            }
            return;
        }
        
        // Подбираем предметы на земле
        ItemEntity nearestItem = this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(6),
            item -> MINERAL_ITEMS.contains(item.getItem().getItem()) && this.inventory.canAddItem(item.getItem())
        ).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (nearestItem != null && this.distanceToSqr(nearestItem) < 2.5 * 2.5) {
            this.pickUpItem(nearestItem);
            return;
        } else if (nearestItem != null) {
            this.getNavigation().moveTo(nearestItem.getX(), nearestItem.getY(), nearestItem.getZ(), 1.0);
            return;
        }
        
        // Ищем целевой минерал
        if (this.getMinerTargetMineral().isEmpty()) {
            System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | target mineral is empty");
            return;
        }
        
        // Определяем блок для поиска на основе минерала
        Block targetBlock = getTargetBlockForMineral(this.getMinerTargetMineral().getItem());
        if (targetBlock == null) {
            System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | target block is null for mineral: " + this.getMinerTargetMineral().getItem());
            return;
        }
        

        
        // Ищем блок в радиусе (включая под землёй)
        Optional<BlockPos> targetPos = BlockPos.findClosestMatch(this.blockPosition(), this.miner_SearchRadius, 64, pos -> {
            BlockState state = this.level().getBlockState(pos);
            boolean matches = state.getBlock() == targetBlock;
            if (matches) {
                System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | found target block at: " + pos + " | distance: " + this.blockPosition().distManhattan(pos));
            }
            return matches;
        });
        
        if (targetPos.isPresent()) {
            BlockPos target = targetPos.get();
            
            if (this.blockPosition().closerThan(target, 8.0)) {
                // Если цель на том же уровне или выше, копаем её
                if (target.getY() >= this.blockPosition().getY()) {
                    System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | target is at same level or higher, attempting to mine");
                    if (this.level().getBlockState(target).getBlock() == targetBlock) {
                        System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | mining block at: " + target);
                        this.level().destroyBlock(target, true, this);
                        currentPickaxe.hurt(1, this.level().getRandom(), null);
                        this.setMinerPickaxe(currentPickaxe);
                    } else {
                        System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | block at target is not the expected type: " + this.level().getBlockState(target).getBlock());
                    }
                } else {
                    System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | target is below, attempting to dig down");
                    // Если цель под нами, копаем вниз безопасно
                    BlockPos below = this.blockPosition().below();
                    if (!this.level().isEmptyBlock(below) && this.level().getFluidState(below).isEmpty()) {
                        // Копаем блок под нами
                        this.level().destroyBlock(below, true, this);
                        currentPickaxe.hurt(1, this.level().getRandom(), null);
                        this.setMinerPickaxe(currentPickaxe);
                        
                        // Спускаемся вниз
                        this.teleportTo(below.getX() + 0.5, below.getY() + 1, below.getZ() + 0.5);
                    } else {
                        // Если под нами пустота, ищем безопасный путь
                        BlockPos safePos = this.blockPosition().relative(this.getDirection().getOpposite());
                        if (this.level().isLoaded(safePos) && !this.level().isEmptyBlock(safePos)) {
                            this.getNavigation().moveTo(safePos.getX() + 0.5, safePos.getY() + 1, safePos.getZ() + 0.5, 1.0);
                            return;
                        }
                    }
                }
            } else {
                System.out.println("[DEBUG] tickMiner: " + this.getCustomName() + " | moving to target at: " + target);
                // Идём к цели
                BlockPos pathTarget = target;
                
                // Если цель под землёй, ищем безопасный путь вниз
                if (target.getY() < this.blockPosition().getY() - 2) {
                    // Сначала попробуем найти лестницу или безопасный спуск
                    Optional<BlockPos> safePath = BlockPos.findClosestMatch(this.blockPosition(), 10, 16, pos -> {
                        BlockState state = this.level().getBlockState(pos);
                        return state.getBlock() == Blocks.LADDER || 
                               state.getBlock() == Blocks.VINE ||
                               (!this.level().isEmptyBlock(pos) && !this.level().isEmptyBlock(pos.below()));
                    });
                    if (safePath.isPresent()) {
                        pathTarget = safePath.get();
                    } else {
                        // Если не нашли безопасный путь, копаем вниз прямо к цели
                        BlockPos directPath = new BlockPos(target.getX(), this.blockPosition().getY() - 1, target.getZ());
                        if (this.level().isLoaded(directPath) && !this.level().isEmptyBlock(directPath)) {
                            // Копаем блок под нами для спуска
                            this.level().destroyBlock(directPath, true, this);
                            currentPickaxe.hurt(1, this.level().getRandom(), null);
                            this.setMinerPickaxe(currentPickaxe);
                            
                            // Спускаемся
                            this.teleportTo(directPath.getX() + 0.5, directPath.getY() + 1, directPath.getZ() + 0.5);
                            return;
                        }
                    }
                }
                
                this.getNavigation().moveTo(pathTarget.getX() + 0.5, pathTarget.getY() + 1, pathTarget.getZ() + 0.5, 1.0);
            }
        } else {
            BlockPos randomPos = this.blockPosition().relative(this.getDirection());
            if (this.level().isLoaded(randomPos) && !this.level().isEmptyBlock(randomPos)) {
                BlockPos below = randomPos.below();
                if (!this.level().isEmptyBlock(below) && this.level().getFluidState(below).isEmpty()) {
                    this.level().destroyBlock(randomPos, true, this);
                    currentPickaxe.hurt(1, this.level().getRandom(), null);
                    this.setMinerPickaxe(currentPickaxe);
                }
            }
        }
    }
    
    private Block getTargetBlockForMineral(Item mineral) {
        return switch (mineral.toString()) {
            case "coal" -> Blocks.COAL_ORE;
            case "raw_iron", "iron_ingot" -> Blocks.IRON_ORE;
            case "raw_copper", "copper_ingot" -> Blocks.COPPER_ORE;
            case "raw_gold", "gold_ingot" -> Blocks.GOLD_ORE;
            case "diamond" -> Blocks.DIAMOND_ORE;
            case "emerald" -> Blocks.EMERALD_ORE;
            case "lapis_lazuli" -> Blocks.LAPIS_ORE;
            case "redstone" -> Blocks.REDSTONE_ORE;
            case "cobblestone" -> Blocks.STONE;
            default -> null;
        };
    }

    private void tickGuard() {
        // Attack any hostile mob in range
        this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(this.guard_PatrolRadius),
                entity -> entity instanceof Monster && entity.isAlive() && this.hasLineOfSight(entity))
            .stream()
            .findFirst()
            .ifPresent(this::setTarget);
    }

    private void setFarmerState(FarmerState newState) {
        System.out.println("[DEBUG] setFarmerState: " + this.getCustomName() + " | " + this.farmerState + " -> " + newState);
        if (this.farmerState != newState) {
            this.farmerState = newState;
            this.jobTargetBlock = null;
            this.jobTargetContainer = null;
            this.pathingFailures = 0;
            this.lastFailedTarget = null;
            this.getNavigation().stop();
        }
    }

    private boolean isCropMature(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        boolean mature = state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state);
        System.out.println("[DEBUG] isCropMature: " + pos + " | " + state + " | mature=" + mature);
        return mature;
    }

    private boolean isEmptyFarmland(BlockPos pos) {
        BlockState aboveState = this.level().getBlockState(pos.above());
        BlockState groundState = this.level().getBlockState(pos);
        return groundState.getBlock() instanceof FarmBlock && aboveState.isAir();
    }

    private boolean isInventoryFull() {
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            if (this.inventory.getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private boolean hasDepositItems() {
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (stack.isEmpty()) continue;
            Item item = stack.getItem();
            if (item == net.minecraft.world.item.Items.WHEAT_SEEDS) continue;
            if ((item == net.minecraft.world.item.Items.CARROT || item == net.minecraft.world.item.Items.POTATO || item == net.minecraft.world.item.Items.BEETROOT_SEEDS) && hasUnplantedFarmland(item)) {
                if (stack.getCount() > 1) return true; // Можно положить часть
                else continue; // Оставляем одну для посадки
            }
            return true; // Любой другой предмет можно положить
        }
        return false;
    }

    private Optional<BlockPos> findNearbyMatureCrop(int radius) {
        Optional<BlockPos> found = BlockPos.findClosestMatch(this.blockPosition(), radius, 8, this::isCropMature);
        System.out.println("[DEBUG] findNearbyMatureCrop: " + this.getCustomName() + " | found=" + found);
        return found;
    }

    private Optional<ItemEntity> findNearbyCropItem(int radius) {
        return this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(radius),
                itemEntity -> CROP_ITEMS.contains(itemEntity.getItem().getItem()) && this.inventory.canAddItem(itemEntity.getItem()))
            .stream()
            .min(Comparator.comparingDouble(item -> item.distanceToSqr(this)));
    }

    private Optional<BlockPos> findNearbyEmptyFarmland(int radius) {
        return BlockPos.findClosestMatch(this.blockPosition(), radius, 8, this::isEmptyFarmland);
    }

    private Optional<BlockPos> findNearbyChest(int radius) {
        return BlockPos.findClosestMatch(this.blockPosition(), radius, 4, pos -> this.level().getBlockState(pos).is(Blocks.CHEST));
    }

    private Optional<BlockPos> findNearbyTree(int radius) {
        return BlockPos.findClosestMatch(this.blockPosition(), radius, 16, pos -> {
            BlockState state = this.level().getBlockState(pos);
            return isLog(state);
        });
    }

    private boolean isLog(BlockState state) {
        return state.is(BlockTags.LOGS);
    }

    private boolean hasUnplantedFarmland(Item item) {
        // Проверяем, есть ли незасеянные грядки для данного типа урожая
        return BlockPos.findClosestMatch(this.blockPosition(), this.farmer_HarvestRadius, 8, pos -> {
            BlockState ground = this.level().getBlockState(pos);
            BlockState above = this.level().getBlockState(pos.above());
            boolean notInWater = this.level().getBlockState(pos).getFluidState().isEmpty();
            if (!(notInWater && ground.getBlock() instanceof net.minecraft.world.level.block.FarmBlock && above.isAir())) return false;
            // Для моркови, картошки, свёклы — ищем любую свободную грядку
            return item == net.minecraft.world.item.Items.CARROT || item == net.minecraft.world.item.Items.POTATO || item == net.minecraft.world.item.Items.BEETROOT_SEEDS;
        }).isPresent();
    }

    private void depositItems(BlockPos pos) {
        if (this.level().getBlockEntity(pos) instanceof Container chest) {
            for (int i = 0; i < this.inventory.getContainerSize(); i++) {
                ItemStack stackInSlot = this.inventory.getItem(i);
                if (!stackInSlot.isEmpty()) {
                    Item item = stackInSlot.getItem();
                    // Никогда не складываем WHEAT_SEEDS
                    if (item == net.minecraft.world.item.Items.WHEAT_SEEDS) continue;
                    // Для моркови, картошки, свёклы: если есть незасеянные грядки — оставляем хотя бы одну для посадки
                    if ((item == net.minecraft.world.item.Items.CARROT || item == net.minecraft.world.item.Items.POTATO || item == net.minecraft.world.item.Items.BEETROOT_SEEDS)) {
                        boolean hasUnplanted = hasUnplantedFarmland(item);
                        if (hasUnplanted && stackInSlot.getCount() > 1) {
                            // Оставляем одну для посадки
                            ItemStack toDeposit = stackInSlot.copy();
                            toDeposit.setCount(stackInSlot.getCount() - 1);
                            stackInSlot.setCount(1);
                            for (int j = 0; j < chest.getContainerSize(); j++) {
                                if (chest.getItem(j).isEmpty()) {
                                    chest.setItem(j, toDeposit.copy());
                                    break;
                                } else if (ItemStack.isSameItemSameTags(chest.getItem(j), toDeposit) && chest.getItem(j).getCount() < chest.getItem(j).getMaxStackSize()) {
                                    int transfer = Math.min(toDeposit.getCount(), chest.getItem(j).getMaxStackSize() - chest.getItem(j).getCount());
                                    chest.getItem(j).grow(transfer);
                                    toDeposit.shrink(transfer);
                                    if (toDeposit.isEmpty()) {
                                        break;
                                    }
                                }
                            }
                            this.inventory.setItem(i, stackInSlot);
                            continue;
                        } else if (hasUnplanted && stackInSlot.getCount() == 1) {
                            // Оставляем одну для посадки, ничего не кладём
                            continue;
                        }
                        // Если все грядки засеяны — складываем всё
                    }
                    // Обычное поведение для остального урожая
                    for (int j = 0; j < chest.getContainerSize(); j++) {
                        if (chest.getItem(j).isEmpty()) {
                            chest.setItem(j, stackInSlot.copy());
                            stackInSlot.setCount(0);
                            break;
                        } else if (ItemStack.isSameItemSameTags(chest.getItem(j), stackInSlot) && chest.getItem(j).getCount() < chest.getItem(j).getMaxStackSize()) {
                            int transfer = Math.min(stackInSlot.getCount(), chest.getItem(j).getMaxStackSize() - chest.getItem(j).getCount());
                            chest.getItem(j).grow(transfer);
                            stackInSlot.shrink(transfer);
                            if (stackInSlot.isEmpty()) {
                                break;
                            }
                        }
                    }
                    this.inventory.setItem(i, stackInSlot.isEmpty() ? ItemStack.EMPTY : stackInSlot);
                }
            }
        }
    }

    @Override
    public boolean canPickUpLoot() {
        return this.getJob() != CloneJob.NONE;
    }

    // Getters and Setters for job settings, will be called from network packets
    public int getFarmer_HarvestRadius() { return farmer_HarvestRadius; }
    public void setFarmer_HarvestRadius(int farmer_HarvestRadius) { this.farmer_HarvestRadius = Mth.clamp(farmer_HarvestRadius, 1, 1000); }
    public boolean getFarmer_ShouldDeposit() { return farmer_ShouldDeposit; }
    public void setFarmer_ShouldDeposit(boolean farmer_ShouldDeposit) {
        this.farmer_ShouldDeposit = farmer_ShouldDeposit;
    }
    public boolean getFarmer_ShouldReplant() { return farmer_ShouldReplant; }
    public void setFarmer_ShouldReplant(boolean farmer_ShouldReplant) {
        this.farmer_ShouldReplant = farmer_ShouldReplant;
    }
    public int getLumberjack_SearchRadius() { return lumberjack_SearchRadius; }
    public void setLumberjack_SearchRadius(int lumberjack_SearchRadius) { this.lumberjack_SearchRadius = Mth.clamp(lumberjack_SearchRadius, 1, 1000); }
    public boolean getLumberjack_ShouldDeposit() { return lumberjack_ShouldDeposit; }
    public void setLumberjack_ShouldDeposit(boolean lumberjack_ShouldDeposit) { this.lumberjack_ShouldDeposit = lumberjack_ShouldDeposit; }
    public boolean getMiner_ShouldDeposit() { return miner_ShouldDeposit; }
    public void setMiner_ShouldDeposit(boolean miner_ShouldDeposit) { this.miner_ShouldDeposit = miner_ShouldDeposit; }
    public int getMiner_SearchRadius() { return miner_SearchRadius; }
    public void setMiner_SearchRadius(int miner_SearchRadius) { this.miner_SearchRadius = Mth.clamp(miner_SearchRadius, 1, 1000); }
    public ItemStack getMinerPickaxe() { 
        CompoundTag tag = this.entityData.get(MINER_PICKAXE);
        return tag.isEmpty() ? ItemStack.EMPTY : ItemStack.of(tag);
    }
    public void setMinerPickaxe(ItemStack minerPickaxe) { 
        this.minerPickaxe = minerPickaxe; 
        CompoundTag tag = new CompoundTag();
        if (!minerPickaxe.isEmpty()) {
            minerPickaxe.save(tag);
        }
        this.entityData.set(MINER_PICKAXE, tag);
    }
    public ItemStack getMinerTargetMineral() { 
        CompoundTag tag = this.entityData.get(MINER_TARGET_MINERAL);
        return tag.isEmpty() ? ItemStack.EMPTY : ItemStack.of(tag);
    }
    public void setMinerTargetMineral(ItemStack minerTargetMineral) { 
        this.minerTargetMineral = minerTargetMineral; 
        CompoundTag tag = new CompoundTag();
        if (!minerTargetMineral.isEmpty()) {
            minerTargetMineral.save(tag);
        }
        this.entityData.set(MINER_TARGET_MINERAL, tag);
    }
    public BlockPos getMinerChestPos() {
        if (this.level().isClientSide) {
            Optional<BlockPos> synced = this.entityData.get(MINER_CHEST_POS);
            return synced.orElse(null);
        } else {
            return this.minerChestPos;
        }
    }
    public void setMinerChestPos(BlockPos pos) {
        this.minerChestPos = pos;
        this.entityData.set(MINER_CHEST_POS, Optional.ofNullable(pos));
    }
    public int getGuard_PatrolRadius() { return guard_PatrolRadius; }
    public void setGuard_PatrolRadius(int guard_PatrolRadius) { this.guard_PatrolRadius = Mth.clamp(guard_PatrolRadius, 1, 100); }

    // Bed methods
    public BlockPos getBedPos() {
        if (this.level().isClientSide) {
            Optional<BlockPos> synced = this.entityData.get(BED_POS);
            return synced.orElse(null);
        } else {
            return this.bedPos;
        }
    }

    public void setBedPos(BlockPos pos) {
        this.bedPos = pos;
        this.entityData.set(BED_POS, Optional.ofNullable(pos));
    }

    @Override
    public boolean isSleeping() {
        if (this.level().isClientSide) {
            return this.entityData.get(IS_SLEEPING);
        } else {
            return this.isSleeping;
        }
    }

    public void setSleeping(boolean sleeping) {
        this.isSleeping = sleeping;
        this.entityData.set(IS_SLEEPING, sleeping);
    }


    // Boss logic
    public Optional<UUID> getBossUUID() {
        return this.entityData.get(BOSS_UUID);
    }

    public void setBossUUID(Optional<UUID> uuid) {
        this.entityData.set(BOSS_UUID, uuid);
    }

    public void setBoss(Player player) {
        setBossUUID(Optional.of(player.getUUID()));
    }

    @Override
    protected void pickUpItem(ItemEntity pItemEntity) {
        if (this.getJob() != CloneJob.NONE) {
            ItemStack itemstack = pItemEntity.getItem();
            Set<Item> allowedItems = switch (this.getJob()) {
                case FARMER -> CROP_ITEMS;
                case LUMBERJACK -> LOG_ITEMS;
                case MINER -> MINERAL_ITEMS;
                default -> Sets.newHashSet();
            };
            if (allowedItems.contains(itemstack.getItem())) {
                // Для шахтёра проверяем сундук
                if (this.getJob() == CloneJob.MINER && !(this.miner_ShouldDeposit && this.getMinerChestPos() != null)) {
                    return;
                }
                // Для фермера проверяем сундук
                if (this.getJob() == CloneJob.FARMER && !(this.farmer_ShouldDeposit && this.getFarmerChestPos() != null)) {
                    return;
                }
                
                ItemStack leftover = this.inventory.addItem(itemstack.copy());
                if (leftover.isEmpty()) {
                    this.onItemPickup(pItemEntity);
                    pItemEntity.discard();
                } else {
                    itemstack.setCount(leftover.getCount());
                }
            }
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(ForgeMod.SWIM_SPEED.get(), 1.0D);
    }

    @Override
    public ItemStack getMainHandItem() {
        // Для шахтёра возвращаем специальную кирку
        if (this.getJob() == CloneJob.MINER) {
            ItemStack pickaxe = this.getMinerPickaxe();
            if (!pickaxe.isEmpty()) {
                return pickaxe;
            }
        }
        return equipment.getOrDefault(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
    }

    @Override
    public ItemStack getOffhandItem() {
        return equipment.getOrDefault(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (sitSeat != null) {
            sitSeat.remove(RemovalReason.DISCARDED);
            sitSeat = null;
        }
        super.remove(reason);
    }

    public void setTarget(net.minecraft.world.entity.LivingEntity target) {
        this.attackTarget = target;
    }

    @Override
    public float getAttackAnim(float partialTick) {
        return this.swinging ? (float)this.swingTime / (float)this.getAttackSwingDuration() : 0.0F;
    }

    public int getAttackSwingDuration() {
        return 6;
    }

    public void setLockRotation(boolean value) {
        this.lockRotation = value;
    }

    private boolean hasSeeds() {
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            Item item = this.inventory.getItem(i).getItem();
            if (item == net.minecraft.world.item.Items.WHEAT_SEEDS || item == net.minecraft.world.item.Items.CARROT || item == net.minecraft.world.item.Items.POTATO || item == net.minecraft.world.item.Items.BEETROOT_SEEDS) {
                return true;
            }
        }
        return false;
    }
    private void plantSeed(BlockPos pos) {
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (stack.isEmpty()) continue;
            Item item = stack.getItem();
            if (item == net.minecraft.world.item.Items.WHEAT_SEEDS) {
                this.level().setBlock(pos.above(), net.minecraft.world.level.block.Blocks.WHEAT.defaultBlockState(), 3);
                stack.shrink(1);
                return;
            } else if (item == net.minecraft.world.item.Items.CARROT) {
                this.level().setBlock(pos.above(), net.minecraft.world.level.block.Blocks.CARROTS.defaultBlockState(), 3);
                stack.shrink(1);
                return;
            } else if (item == net.minecraft.world.item.Items.POTATO) {
                this.level().setBlock(pos.above(), net.minecraft.world.level.block.Blocks.POTATOES.defaultBlockState(), 3);
                stack.shrink(1);
                return;
            } else if (item == net.minecraft.world.item.Items.BEETROOT_SEEDS) {
                this.level().setBlock(pos.above(), net.minecraft.world.level.block.Blocks.BEETROOTS.defaultBlockState(), 3);
                stack.shrink(1);
                return;
            }
        }
    }
    
    private boolean isPickaxe(Item item) {
        return item.toString().contains("pickaxe");
    }

    // Вспомогательная функция для плавного поворота
    private static float lerpAngle(float from, float to, float factor) {
        float diff = (((to - from) % 360) + 540) % 360 - 180;
        return from + diff * factor;
    }

    // Методы для новой системы Motion Capture
    public boolean isMocapPlaying() {
        return this.isMocapPlaying;
    }
    
    public void setMocapPlaying(boolean playing) {
        System.out.println("Клон " + this.getCloneName() + " - установка флага воспроизведения: " + playing);
        this.isMocapPlaying = playing;
    }
}