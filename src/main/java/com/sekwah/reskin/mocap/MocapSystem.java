package com.sekwah.reskin.mocap;

import com.sekwah.reskin.core.EntityClone;
import com.sekwah.reskin.mocap.actions.Action;
import com.sekwah.reskin.mocap.actions.ComparableAction;
import com.sekwah.reskin.mocap.actions.Movement;
import com.sekwah.reskin.mocap.actions.NextTick;
import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class MocapSystem {
    
    private static MinecraftServer server;
    private static final Map<UUID, RecordingSession> activeRecordings = new HashMap<>();
    private static final Map<EntityClone, PlayingSession> activePlaying = new HashMap<>();
    
    public static class RecordingSession {
        public final ServerPlayer player;
        public final String name;
        public final RecordingFiles.Writer writer = new RecordingFiles.Writer();
        public ComparableAction lastAction = null;
        public int tickCount = 0;
        
        public RecordingSession(ServerPlayer player, String name) {
            this.player = player;
            this.name = name;
            
            // Записываем заголовок
            writer.addByte(RecordingFiles.RECORDING_VERSION);
            
            // Записываем начальную позицию напрямую
            writer.addDouble(player.getX());
            writer.addDouble(player.getY());
            writer.addDouble(player.getZ());
            writer.addFloat(player.getYRot());
            writer.addFloat(player.getXRot());
            
            System.out.println("Записана начальная позиция: " + player.getX() + ", " + player.getY() + ", " + player.getZ());
        }
    }
    
    public static class PlayingSession {
        public final EntityClone clone;
        public final List<Action> actions = new ArrayList<>();
        public final PlayingContext context;
        public int currentAction = 0;
        
        public PlayingSession(EntityClone clone, String fileName) {
            this.clone = clone;
            this.context = new PlayingContext(clone, Vec3.ZERO);
            loadFromFile(fileName);
        }
        
        private void loadFromFile(String fileName) {
            System.out.println("Загружаем файл: " + fileName);
            RecordingFiles.Reader reader = RecordingFiles.Reader.fromFile(server, fileName);
            if (reader == null) {
                System.out.println("Не удалось загрузить файл!");
                return;
            }
            
            try {
                // Читаем заголовок
                int version = reader.readByte();
                System.out.println("Версия файла: " + version);
                
                // Проверяем что есть достаточно данных
                if (!reader.hasMore()) {
                    System.out.println("Файл слишком короткий - нет данных позиции!");
                    return;
                }
                
                double startX = reader.readDouble();
                double startY = reader.readDouble();
                double startZ = reader.readDouble();
                float startYaw = reader.readFloat();
                float startPitch = reader.readFloat();
                
                System.out.println("Начальная позиция записи: " + startX + ", " + startY + ", " + startZ);
                System.out.println("Текущая позиция клона: " + clone.getX() + ", " + clone.getY() + ", " + clone.getZ());
                
                // НЕ телепортируем клона на начальную позицию записи!
                // Вместо этого оставляем клона на его текущей позиции
                // clone.moveTo(startX, startY, startZ, startYaw, startPitch); // УБИРАЕМ ЭТУ СТРОКУ!
                
                // Только устанавливаем безопасную высоту если нужно
                if (clone.getY() < clone.level().getMinBuildHeight() + 10) {
                    double safeY = clone.level().getMinBuildHeight() + 10;
                    clone.moveTo(clone.getX(), safeY, clone.getZ(), clone.getYRot(), clone.getXRot());
                    System.out.println("Клон поднят на безопасную высоту: " + safeY);
                }
                
                // Читаем действия
                int actionCount = 0;
                int maxActions = 10000; // Ограничиваем количество действий
                
                while (reader.hasMore() && actionCount < maxActions) {
                    try {
                        Action action = Action.readAction(reader);
                        if (action != null) {
                            actions.add(action);
                            actionCount++;
                        } else {
                            // Если действие null, прекращаем чтение
                            break;
                        }
                    } catch (Exception e) {
                        System.out.println("Ошибка при чтении действия " + actionCount + ": " + e.getMessage());
                        break;
                    }
                }
                System.out.println("Загружено действий: " + actionCount);
            } catch (Exception e) {
                System.out.println("Ошибка при загрузке файла: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    public static void setServer(MinecraftServer minecraftServer) {
        server = minecraftServer;
        Action.init();
    }
    
    public static boolean startRecording(ServerPlayer player, String name) {
        UUID playerId = player.getUUID();
        if (activeRecordings.containsKey(playerId)) {
            System.out.println("Игрок уже записывает!");
            return false;
        }
        
        System.out.println("Начинаем запись для игрока: " + player.getName().getString());
        System.out.println("Имя записи: " + name);
        
        activeRecordings.put(playerId, new RecordingSession(player, name));
        return true;
    }
    
    public static boolean stopRecording(ServerPlayer player) {
        UUID playerId = player.getUUID();
        RecordingSession session = activeRecordings.remove(playerId);
        if (session == null) {
            System.out.println("Нет активной записи для игрока!");
            return false;
        }
        
        System.out.println("Останавливаем запись: " + session.name);
        System.out.println("Записано тиков: " + session.tickCount);
        
        boolean success = session.writer.saveToFile(server, session.name);
        System.out.println("Файл сохранен: " + success);
        return success;
    }
    
    public static boolean isRecording(UUID playerId) {
        return activeRecordings.containsKey(playerId);
    }
    
    public static boolean startPlaying(EntityClone clone, String fileName) {
        if (activePlaying.containsKey(clone)) {
            System.out.println("Клон уже воспроизводит запись!");
            return false;
        }
        
        System.out.println("=== НАЧАЛО ВОСПРОИЗВЕДЕНИЯ ===");
        System.out.println("Клон: " + clone.getCloneName());
        System.out.println("Файл: " + fileName);
        System.out.println("Позиция клона ДО: " + clone.getX() + ", " + clone.getY() + ", " + clone.getZ());
        System.out.println("Здоровье клона ДО: " + clone.getHealth());
        
        PlayingSession session = new PlayingSession(clone, fileName);
        System.out.println("Загружено действий: " + session.actions.size());
        
        if (session.actions.isEmpty()) {
            System.out.println("Нет действий для воспроизведения!");
            return false;
        }
        
        // Устанавливаем защиту ПЕРЕД добавлением в активные
        clone.setMocapPlaying(true);
        clone.setInvulnerable(true);
        clone.setNoGravity(true);
        clone.fallDistance = 0.0f;
        clone.setHealth(clone.getMaxHealth());
        
        activePlaying.put(clone, session);
        
        System.out.println("Позиция клона ПОСЛЕ: " + clone.getX() + ", " + clone.getY() + ", " + clone.getZ());
        System.out.println("Здоровье клона ПОСЛЕ: " + clone.getHealth());
        System.out.println("Воспроизведение запущено успешно!");
        System.out.println("=== КОНЕЦ НАЧАЛА ВОСПРОИЗВЕДЕНИЯ ===");
        return true;
    }
    
    public static void stopPlaying(EntityClone clone) {
        activePlaying.remove(clone);
        
        // Устанавливаем клона на безопасную позицию ПЕРЕД отключением защиты
        double safeY = Math.max(clone.getY(), clone.level().getMinBuildHeight() + 20); // Поднимаем еще выше
        clone.moveTo(clone.getX(), safeY, clone.getZ(), clone.getYRot(), clone.getXRot());
        clone.setHealth(clone.getMaxHealth());
        clone.fallDistance = 0.0f;
        
        System.out.println("Клон " + clone.getCloneName() + " перемещен на безопасную высоту: " + safeY);
        
        // Ждем немного чтобы клон стабилизировался
        try {
            Thread.sleep(200); // Увеличиваем время ожидания
        } catch (InterruptedException e) {
            // Игнорируем
        }
        
        // Проверяем что клон все еще жив
        if (clone.isDeadOrDying()) {
            System.out.println("Клон " + clone.getCloneName() + " мертв! Восстанавливаем...");
            clone.setHealth(clone.getMaxHealth());
        }
        
        // Теперь отключаем защиту
        clone.setMocapPlaying(false);
        clone.setNoGravity(false); // Включаем гравитацию обратно
        clone.setInvulnerable(false); // Отключаем неуязвимость
        
        // Дополнительная проверка через секунду
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                if (clone.isDeadOrDying()) {
                    System.out.println("Клон " + clone.getCloneName() + " умер после остановки! Восстанавливаем...");
                    clone.setHealth(clone.getMaxHealth());
                    clone.fallDistance = 0.0f;
                }
            } catch (InterruptedException e) {
                // Игнорируем
            }
        }).start();
        
        System.out.println("Клон " + clone.getCloneName() + " остановлен на позиции: " + 
            clone.getX() + ", " + clone.getY() + ", " + clone.getZ());
    }
    
    public static boolean isPlaying(EntityClone clone) {
        return activePlaying.containsKey(clone);
    }
    
    public static void onServerTick() {
        // Обновляем записи
        for (RecordingSession session : activeRecordings.values()) {
            updateRecording(session);
        }
        
        // Обновляем воспроизведение
        List<EntityClone> toRemove = new ArrayList<>();
        for (PlayingSession session : activePlaying.values()) {
            if (!updatePlaying(session)) {
                toRemove.add(session.clone);
            }
        }
        
        // Удаляем завершенные сессии
        for (EntityClone clone : toRemove) {
            stopPlaying(clone);
        }
    }
    
    private static void updateRecording(RecordingSession session) {
        // Записываем движение игрока только если оно изменилось
        Movement currentMovement = new Movement(session.player);
        
        if (session.lastAction == null || currentMovement.differs(session.lastAction)) {
            currentMovement.write(session.writer, session.lastAction);
            session.lastAction = currentMovement;
            
            if (session.tickCount % 50 == 0) { // Логируем каждые 50 тиков
                System.out.println("Записано движение: " + session.player.getX() + ", " + session.player.getY() + ", " + session.player.getZ());
            }
        }
        
        // Записываем NextTick в конце каждого тика
        new NextTick().write(session.writer);
        session.tickCount++;
        
        if (session.tickCount % 100 == 0) {
            System.out.println("Записано тиков: " + session.tickCount);
        }
    }
    
    private static boolean updatePlaying(PlayingSession session) {
        if (session.currentAction >= session.actions.size()) {
            System.out.println("Воспроизведение завершено для клона: " + session.clone.getCloneName());
            return false; // Завершено
        }
        
        // Выполняем действия до NextTick
        int actionsThisTick = 0;
        while (session.currentAction < session.actions.size()) {
            Action action = session.actions.get(session.currentAction);
            Action.Result result = action.execute(session.context);
            
            session.currentAction++;
            actionsThisTick++;
            
            if (result == Action.Result.NEXT_TICK || result == Action.Result.END) {
                break;
            }
        }
        
        if (session.clone.tickCount % 100 == 0) {
            System.out.println("Клон " + session.clone.getCloneName() + " выполнил " + actionsThisTick + " действий. Позиция: " + 
                session.clone.getX() + ", " + session.clone.getY() + ", " + session.clone.getZ());
        }
        
        return true;
    }
} 