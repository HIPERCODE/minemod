package com.sekwah.reskin.commands;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.options.EntitySelectorOptions;
import com.sekwah.reskin.core.ModEntities;
import com.sekwah.reskin.core.EntityClone;
import com.sekwah.reskin.core.arguments.URLArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import java.util.stream.Collectors;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;

public class WCloneCommand {
    private static final SuggestionProvider<CommandSourceStack> PLAYER_SUGGESTIONS = (ctx, builder) -> {
        return SharedSuggestionProvider.suggest(
            ctx.getSource().getServer().getPlayerList().getPlayers().stream()
                .map(ServerPlayer::getGameProfile)
                .map(profile -> profile.getName())
                .collect(Collectors.toList()),
            builder
        );
    };

    private static final SuggestionProvider<CommandSourceStack> POSTURE_SUGGESTIONS = (ctx, builder) ->
        SharedSuggestionProvider.suggest(new String[]{"default", "sit", "lay"}, builder);

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("wclone")
            .then(argument("nickname", StringArgumentType.string())
                .suggests(PLAYER_SUGGESTIONS)
                .then(argument("posture", StringArgumentType.word())
                    .suggests(POSTURE_SUGGESTIONS)
                    .then(argument("skin_url", URLArgument.urlArg())
                        .executes(ctx -> {
                            try {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                ServerLevel world = player.serverLevel();
                                Vec3 pos = player.position();
                                String nickname = StringArgumentType.getString(ctx, "nickname");
                                String posture = StringArgumentType.getString(ctx, "posture");
                                String skinUrl = URLArgument.getURL(ctx, "skin_url");
                                EntityClone clone = ModEntities.CLONE.get().create(world);
                                if (clone != null) {
                                    clone.setPos(pos.x, pos.y, pos.z);
                                    clone.setCloneName(nickname);
                                    clone.setPosture(posture);
                                    clone.setYRot(player.getYRot());
                                    clone.setXRot(player.getXRot());
                                    clone.setYBodyRot(player.yBodyRot);
                                    clone.setYHeadRot(player.getYHeadRot());
                                    for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
                                        clone.setItemSlot(slot, player.getItemBySlot(slot));
                                    }
                                    clone.getCapability(com.sekwah.reskin.capabilities.SkinCapabilityHandler.SKIN_DATA, null).ifPresent(skinCap -> {
                                        skinCap.setSkin(skinUrl);
                                    });
                                    world.addFreshEntity(clone);
                                    ctx.getSource().sendSuccess(() -> Component.literal("Клон успешно создан!"), false);
                                } else {
                                    ctx.getSource().sendFailure(Component.literal("Не удалось создать клона!"));
                                }
                                return Command.SINGLE_SUCCESS;
                            } catch (Exception e) {
                                e.printStackTrace();
                                ctx.getSource().sendFailure(Component.literal("Ошибка: " + e));
                                return 0;
                            }
                        })
                    )
                )
            )
        );

        dispatcher.register(literal("wclone_to")
            .then(argument("bot_name", StringArgumentType.string())
                .suggests((ctx, builder) -> {
                    ServerLevel world = ctx.getSource().getLevel();
                    var names = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null)
                        .stream()
                        .map(e -> e.getCustomName().getString())
                        .collect(Collectors.toSet());
                    return SharedSuggestionProvider.suggest(names, builder);
                })
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    ServerLevel world = player.serverLevel();
                    String botName = StringArgumentType.getString(ctx, "bot_name");
                    EntityClone clone = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null && e.getCustomName().getString().equals(botName))
                        .stream().findFirst().orElse(null);
                    if (clone == null) {
                        ctx.getSource().sendFailure(Component.literal("Клон с именем '" + botName + "' не найден!"));
                        return 0;
                    }
                    clone.prevJob = clone.getJob();
                    clone.setJob(EntityClone.CloneJob.NONE);
                    Vec3 target = player.position();
                    float yaw = player.getYRot();
                    float pitch = player.getXRot();
                    float bodyYaw = player.yBodyRot;
                    float headYaw = player.getYHeadRot();
                    
                    clone.setTargetRotation(yaw, pitch, bodyYaw, headYaw);
                    clone.setTargetPosition(target);
                    
                   ctx.getSource().sendSuccess(() -> Component.literal("Клон '" + botName + "' идёт к точке!"), false);
                    return Command.SINGLE_SUCCESS;
                })
            )
        );

        dispatcher.register(literal("wclone_attack")
            .then(argument("bot_name", StringArgumentType.string())
                .suggests((ctx, builder) -> {
                    ServerLevel world = ctx.getSource().getLevel();
                    var names = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null)
                        .stream()
                        .map(e -> e.getCustomName().getString())
                        .collect(Collectors.toSet());
                    return SharedSuggestionProvider.suggest(names, builder);
                })
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    ServerLevel world = player.serverLevel();
                    String botName = StringArgumentType.getString(ctx, "bot_name");
                    EntityClone clone = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null && e.getCustomName().getString().equals(botName))
                        .stream().findFirst().orElse(null);
                    if (clone == null) {
                        ctx.getSource().sendFailure(Component.literal("Клон с именем '" + botName + "' не найден!"));
                        return 0;
                    }
                    // Новый ray trace по сущностям
                    double reach = 20.0;
                    Vec3 eyePos = player.getEyePosition(1.0F);
                    Vec3 lookVec = player.getLookAngle();
                    Vec3 reachVec = eyePos.add(lookVec.x * reach, lookVec.y * reach, lookVec.z * reach);
                    final net.minecraft.world.entity.LivingEntity[] foundEntity = {null};
                    double[] minDist = {reach};
                    for (net.minecraft.world.entity.LivingEntity entity : world.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, player.getBoundingBox().expandTowards(lookVec.scale(reach)).inflate(1.0))) {
                        if (entity == clone || !entity.isPickable() || !entity.isAlive()) continue;
                        java.util.Optional<Vec3> intercept = entity.getBoundingBox().clip(eyePos, reachVec);
                        if (intercept.isPresent()) {
                            double dist = eyePos.distanceTo(intercept.get());
                            if (dist < minDist[0]) {
                                minDist[0] = dist;
                                foundEntity[0] = entity;
                            }
                        }
                    }
                    if (foundEntity[0] == null) {
                        ctx.getSource().sendFailure(Component.literal("Нет сущности в зоне видимости!"));
                        return 0;
                    }
                    clone.setTarget(foundEntity[0]);
                    ctx.getSource().sendSuccess(() -> Component.literal("Клон '" + botName + "' атакует " + foundEntity[0].getName().getString() + "!"), false);
                    return Command.SINGLE_SUCCESS;
                })
            )
        );

        dispatcher.register(literal("wclone_seeto_all")
            .executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                ServerLevel world = player.serverLevel();
                Vec3 centerTarget = player.position();
                var clones = world.getEntities(ModEntities.CLONE.get(), e -> true);
                if (clones.isEmpty()) {
                    ctx.getSource().sendFailure(Component.literal("Нет клонов для перемещения!"));
                    return 0;
                }
                
                // Сохраняем углы от игрока для всех клонов
                float yaw = player.getYRot();
                float pitch = player.getXRot();
                float bodyYaw = player.yBodyRot;
                float headYaw = player.getYHeadRot();
                
                // Распределяем клонов по кругу вокруг цели
                int cloneIndex = 0;
                double radius = 2.0; // Радиус круга
                for (EntityClone clone : clones) {
                    // Вычисляем позицию по кругу
                    double angle = (2 * Math.PI * cloneIndex) / clones.size();
                    double offsetX = Math.cos(angle) * radius;
                    double offsetZ = Math.sin(angle) * radius;
                    
                    Vec3 individualTarget = new Vec3(
                        centerTarget.x + offsetX,
                        centerTarget.y,
                        centerTarget.z + offsetZ
                    );
                    
                    // Сохраняем старую профессию и временно отключаем её
                    clone.prevJob = clone.getJob();
                    clone.setJob(EntityClone.CloneJob.NONE);
                    
                    // Устанавливаем цель и углы для каждого клона
                    clone.setTargetPosition(individualTarget);
                    clone.setTargetRotation(yaw, pitch, bodyYaw, headYaw);
                    
                    cloneIndex++;
                }
                ctx.getSource().sendSuccess(() -> Component.literal("Все клоны идут к точке!"), false);
                return Command.SINGLE_SUCCESS;
            })
        );

        dispatcher.register(literal("wclone_pose")
            .then(argument("bot_name", StringArgumentType.string())
                .suggests((ctx, builder) -> {
                    ServerLevel world = ctx.getSource().getLevel();
                    var names = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null)
                        .stream()
                        .map(e -> e.getCustomName().getString())
                        .collect(Collectors.toSet());
                    return SharedSuggestionProvider.suggest(names, builder);
                })
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    ServerLevel world = player.serverLevel();
                    String botName = StringArgumentType.getString(ctx, "bot_name");
                    EntityClone clone = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null && e.getCustomName().getString().equals(botName))
                        .stream().findFirst().orElse(null);
                    if (clone == null) {
                        ctx.getSource().sendFailure(Component.literal("Клон с именем '" + botName + "' не найден!"));
                        return 0;
                    }
                    float yaw = player.getYRot();
                    float pitch = player.getXRot();
                    float bodyYaw = player.yBodyRot;
                    float headYaw = player.getYHeadRot();
                    clone.setTargetRotation(yaw, pitch, bodyYaw, headYaw);
                    clone.applyTargetRotation();
                    clone.setLockRotation(true);
                    ctx.getSource().sendSuccess(() -> Component.literal("Клон '" + botName + "' принял вашу позу!"), false);
                    return Command.SINGLE_SUCCESS;
                })
            )
        );

        dispatcher.register(literal("wclone_class")
            .then(argument("bot_name", StringArgumentType.string())
                .suggests((ctx, builder) -> {
                    ServerLevel world = ctx.getSource().getLevel();
                    var names = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null)
                        .stream()
                        .map(e -> e.getCustomName().getString())
                        .collect(Collectors.toSet());
                    return SharedSuggestionProvider.suggest(names, builder);
                })
                .then(argument("invisible", BoolArgumentType.bool())
                    .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(new String[]{"true", "false"}, builder))
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        ServerLevel world = player.serverLevel();
                        String botName = StringArgumentType.getString(ctx, "bot_name");
                        boolean invisible = BoolArgumentType.getBool(ctx, "invisible");
                        EntityClone clone = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null && e.getCustomName().getString().equals(botName))
                            .stream().findFirst().orElse(null);
                        if (clone == null) {
                            ctx.getSource().sendFailure(Component.literal("Клон с именем '" + botName + "' не найден!"));
                            return 0;
                        }
                        clone.setInvisibleForMobs(invisible);
                        ctx.getSource().sendSuccess(() -> Component.literal("Клон '" + botName + "' теперь " + (invisible ? "невидим для мобов" : "видим для мобов") + "!"), false);
                        return Command.SINGLE_SUCCESS;
                    })
                )
            )
        );

        dispatcher.register(literal("wclone_angry")
            .executes(ctx -> {
                ServerLevel world = ctx.getSource().getLevel();
                var clones = world.getEntities(ModEntities.CLONE.get(), e -> true);
                if (clones.isEmpty()) {
                    ctx.getSource().sendFailure(Component.literal("Нет клонов для управления!"));
                    return 0;
                }
                for (EntityClone clone : clones) {
                    clone.setAggressionState(EntityClone.AggressionState.ANGRY_OTHERS);
                }
                ctx.getSource().sendSuccess(() -> Component.literal("Все клоны теперь атакуют враждебных существ!"), false);
                return Command.SINGLE_SUCCESS;
            })
        );

        dispatcher.register(literal("wclone_angry_all")
            .executes(ctx -> {
                ServerLevel world = ctx.getSource().getLevel();
                var clones = world.getEntities(ModEntities.CLONE.get(), e -> true);
                if (clones.isEmpty()) {
                    ctx.getSource().sendFailure(Component.literal("Нет клонов для управления!"));
                    return 0;
                }
                for (EntityClone clone : clones) {
                    clone.setAggressionState(EntityClone.AggressionState.ANGRY_ALL);
                }
                ctx.getSource().sendSuccess(() -> Component.literal("Все клоны теперь атакуют всех существ!"), false);
                return Command.SINGLE_SUCCESS;
            })
        );

        dispatcher.register(literal("wclone_calm")
            .executes(ctx -> {
                ServerLevel world = ctx.getSource().getLevel();
                var clones = world.getEntities(ModEntities.CLONE.get(), e -> true);
                if (clones.isEmpty()) {
                    ctx.getSource().sendFailure(Component.literal("Нет клонов для управления!"));
                    return 0;
                }
                for (EntityClone clone : clones) {
                    clone.setAggressionState(EntityClone.AggressionState.IDLE);
                    clone.setTarget(null);
                }
                ctx.getSource().sendSuccess(() -> Component.literal("Все клоны успокоены!"), false);
                return Command.SINGLE_SUCCESS;
            })
        );

        dispatcher.register(literal("wclone_job")
            .then(argument("bot_name", StringArgumentType.string())
                .suggests((ctx, builder) -> {
                    ServerLevel world = ctx.getSource().getLevel();
                    var names = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null)
                        .stream()
                        .map(e -> e.getCustomName().getString())
                        .collect(Collectors.toSet());
                    return SharedSuggestionProvider.suggest(names, builder);
                })
                .then(argument("job", StringArgumentType.word())
                    .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(new String[]{"farmer","lumberjack","miner","guard","builder","fisher"}, builder))
                    .executes(ctx -> {
                        ServerLevel world = ctx.getSource().getLevel();
                        String botName = StringArgumentType.getString(ctx, "bot_name");
                        String jobStr = StringArgumentType.getString(ctx, "job").toUpperCase();
                        EntityClone clone = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null && e.getCustomName().getString().equals(botName))
                            .stream().findFirst().orElse(null);
                        if (clone == null) {
                            ctx.getSource().sendFailure(Component.literal("Клон с именем '" + botName + "' не найден!"));
                            return 0;
                        }
                        try {
                            EntityClone.CloneJob job = EntityClone.CloneJob.valueOf(jobStr);
                            clone.setJob(job);
                            ctx.getSource().sendSuccess(() -> Component.literal("Клон '" + botName + "' теперь работает: " + jobStr.toLowerCase()), false);
                        } catch (Exception e) {
                            ctx.getSource().sendFailure(Component.literal("Неизвестная работа: " + jobStr));
                        }
                        return Command.SINGLE_SUCCESS;
                    })
                )
            )
        );

        dispatcher.register(literal("wclone_stop")
            .then(argument("bot_name", StringArgumentType.string())
                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(ctx.getSource().getLevel().getEntitiesOfClass(EntityClone.class, new AABB(BlockPos.containing(ctx.getSource().getPosition())).inflate(100), (e) -> true).stream().map(EntityClone::getCustomName).map(e -> e.getString()).collect(Collectors.toList()), builder))
                .executes(ctx -> {
                    ServerLevel world = ctx.getSource().getLevel();
                    String botName = StringArgumentType.getString(ctx, "bot_name");
                    EntityClone clone = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null && e.getCustomName().getString().equals(botName))
                        .stream().findFirst().orElse(null);
                    if (clone == null) {
                        ctx.getSource().sendFailure(Component.literal("Клон с именем '" + botName + "' не найден!"));
                        return 0;
                    }
                    clone.setJob(EntityClone.CloneJob.NONE);
                    ctx.getSource().sendSuccess(() -> Component.literal("Клон '" + botName + "' больше не работает."), false);
                    return Command.SINGLE_SUCCESS;
                })));

        dispatcher.register(literal("wclone_job_boss")
                .then(argument("bot_name", StringArgumentType.string())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(ctx.getSource().getLevel().getEntitiesOfClass(EntityClone.class, new AABB(BlockPos.containing(ctx.getSource().getPosition())).inflate(100), (e) -> true).stream().map(EntityClone::getCustomName).map(e -> e.getString()).collect(Collectors.toList()), builder))
                        .then(argument("player", EntityArgument.player())
                                .executes(ctx -> {
                                    String botName = StringArgumentType.getString(ctx, "bot_name");
                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                    EntityClone clone = ctx.getSource().getLevel().getEntitiesOfClass(EntityClone.class, new AABB(BlockPos.containing(ctx.getSource().getPosition())).inflate(100), (e) -> e.getCustomName().getString().equals(botName)).stream().findFirst().orElse(null);

                                    if (clone == null) {
                                        ctx.getSource().sendFailure(Component.literal("Clone with name '" + botName + "' not found."));
                                        return 0;
                                    }

                                    clone.setBoss(player);
                                    ctx.getSource().sendSuccess(() -> Component.literal("Set " + player.getName().getString() + " as boss for " + botName), true);
                                    return 1;
                                }))));
    }
} 