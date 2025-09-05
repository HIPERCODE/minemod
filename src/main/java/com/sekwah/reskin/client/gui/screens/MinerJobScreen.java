package com.sekwah.reskin.client.gui.screens;

import com.sekwah.reskin.core.EntityClone;
import com.sekwah.reskin.network.PacketHandler;
import com.sekwah.reskin.network.protocol.UpdateMinerJobPacket;
import com.sekwah.reskin.network.protocol.SetJobActivePacket;
import com.sekwah.reskin.network.protocol.SetMinerChestPacket;
import com.sekwah.reskin.client.event.InputEvents;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import com.google.common.collect.Sets;
import java.util.Set;

public class MinerJobScreen extends CloneJobScreen {

    private Button setChestButton;
    private Button startStopButton;
    private RadiusSlider radiusSlider;
    private boolean waitingForChest = false;
    
    // Слоты для предметов
    private Slot pickaxeSlot;
    private Slot mineralSlot;
    
    // Настройки
    private int searchRadius = 50;
    private ItemStack selectedMineral = ItemStack.EMPTY;
    
    private static final Set<Item> MINERAL_ITEMS = Sets.newHashSet(
        Items.COBBLESTONE, Items.COAL, 
        Items.RAW_IRON, Items.IRON_INGOT,
        Items.RAW_COPPER, Items.COPPER_INGOT,
        Items.RAW_GOLD, Items.GOLD_INGOT,
        Items.DIAMOND, Items.EMERALD, Items.LAPIS_LAZULI, Items.REDSTONE, Items.DEEPSLATE
    );

    public MinerJobScreen(EntityClone clone) {
        super(clone, Component.literal("Настройки работника Шахтёра"));
    }

    public static void open(EntityClone clone) {
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> net.minecraft.client.Minecraft.getInstance().setScreen(new MinerJobScreen(clone)));
    }

    @Override
    protected void init() {
        super.init();
        int centerX = this.width / 2;
        int startY = this.height / 4;

        // Заголовок
        this.addRenderableWidget(new EditBox(this.font, centerX - 100, startY - 40, 200, 20, Component.literal("Настройки работника Шахтёра"))).setEditable(false);

        // Радиус поиска
        this.radiusSlider = this.addRenderableWidget(new RadiusSlider(centerX - 100, startY - 10, 200, 20,
                Component.literal("Радиус поиска: " + searchRadius + " блоков"),
                (double)(searchRadius - 1) / 999.0, clone, this::sendUpdate)
        );
        this.radiusSlider.updateMessage();

        // Кнопка установки сундука
        boolean chestSelected = clone.getMinerChestPos() != null;
        this.setChestButton = this.addRenderableWidget(Button.builder(Component.literal(chestSelected ? "Сундук установлен" : "Установить сундук"), (btn) -> {
            this.waitingForChest = true;
            InputEvents.setWaitingForChest(this.clone.getId());
            this.onClose();
            net.minecraft.client.Minecraft.getInstance().player.sendSystemMessage(Component.literal("Нажмите ПКМ на сундук (обычный или ловушку) для привязки"));
        }).bounds(centerX - 100, startY + 20, 200, 20).build());

        // Кнопка "Готово"
        this.addRenderableWidget(Button.builder(Component.translatable("gui.reskin.job_settings.done"), (p_280798_) -> {
            this.onClose();
        }).bounds(centerX - 50, startY + 150, 100, 20).build());

        // Кнопка старт/стоп
        String startStopText = clone.isJobActive() ? "Завершить рабочий день" : "Начать работу!";
        this.startStopButton = this.addRenderableWidget(Button.builder(Component.literal(startStopText), (btn) -> {
            if (!clone.isJobActive()) {
                // Проверяем условия для начала работы
                if (clone.getMinerChestPos() == null) {
                    net.minecraft.client.Minecraft.getInstance().player.sendSystemMessage(Component.literal("§cОшибка: Не установлен сундук!"));
                    return;
                }
                if (clone.getMinerPickaxe().isEmpty()) {
                    net.minecraft.client.Minecraft.getInstance().player.sendSystemMessage(Component.literal("§cОшибка: У рабочего шахтёра отсутствует кирка!"));
                    return;
                }
                if (clone.getMinerTargetMineral().isEmpty()) {
                    net.minecraft.client.Minecraft.getInstance().player.sendSystemMessage(Component.literal("§cОшибка: Не выбран минерал для поиска!"));
                    return;
                }
            }
            
            boolean newActive = !clone.isJobActive();
            clone.setJobActive(newActive);
            btn.setMessage(Component.literal(newActive ? "Завершить рабочий день" : "Начать работу!"));
            PacketHandler.INSTANCE.sendToServer(new SetJobActivePacket(this.clone.getId(), newActive));
            
            if (newActive) {
                this.onClose();
            }
        }).bounds(centerX - 100, startY + 180, 200, 20).build());
    }

    public boolean isWaitingForChest() {
        return waitingForChest;
    }

    public void setWaitingForChest(boolean waiting) {
        this.waitingForChest = waiting;
    }

    private void sendUpdate() {
        PacketHandler.INSTANCE.sendToServer(new UpdateMinerJobPacket(
                this.clone.getId(),
                clone.getMiner_ShouldDeposit(),
                searchRadius,
                clone.getMinerTargetMineral(),
                clone.getMinerPickaxe()
        ));
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        this.renderBackground(pGuiGraphics);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        
        int centerX = this.width / 2;
        int startY = this.height / 4;
        
        // Рендерим заголовок
        pGuiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 16777215);
        
        // Рендерим информацию о слотах
        pGuiGraphics.drawString(this.font, "Кирка:", centerX - 50, startY + 50, 16777215);
        pGuiGraphics.drawString(this.font, "Поиск минерала:", centerX - 50, startY + 80, 16777215);
        
        // Рендерим слоты
        renderSlot(pGuiGraphics, centerX, startY + 50, clone.getMinerPickaxe());
        renderSlot(pGuiGraphics, centerX, startY + 80, clone.getMinerTargetMineral());
        
        // Обновляем состояние кнопок
        if (this.startStopButton != null) {
            boolean isActive = clone.isJobActive();
            this.startStopButton.setMessage(Component.literal(isActive ? "Завершить рабочий день" : "Начать работу!"));
        }
        
        if (this.setChestButton != null) {
            boolean chestSelected = clone.getMinerChestPos() != null;
            this.setChestButton.setMessage(Component.literal(chestSelected ? "Сундук установлен" : "Установить сундук"));
        }
    }
    
    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        boolean clicked = super.mouseClicked(pMouseX, pMouseY, pButton);
        
        int centerX = this.width / 2;
        int startY = this.height / 4;
        
        // Проверяем клик по слоту кирки
        if (pMouseX >= centerX && pMouseX <= centerX + 18 && pMouseY >= startY + 50 && pMouseY <= startY + 68) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.player != null) {
                ItemStack heldItem = mc.player.getMainHandItem();
                if (!heldItem.isEmpty() && isPickaxe(heldItem.getItem())) {
                    clone.setMinerPickaxe(heldItem.copy());
                    sendUpdate();
                    mc.player.sendSystemMessage(Component.literal("Кирка установлена!"));
                } else {
                    mc.player.sendSystemMessage(Component.literal("§cВозьмите кирку в руку и нажмите на слот!"));
                }
                return true;
            }
        }
        
        // Проверяем клик по слоту минерала
        if (pMouseX >= centerX && pMouseX <= centerX + 18 && pMouseY >= startY + 80 && pMouseY <= startY + 98) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.player != null) {
                ItemStack heldItem = mc.player.getMainHandItem();
                if (!heldItem.isEmpty() && isMineral(heldItem.getItem())) {
                    clone.setMinerTargetMineral(heldItem.copy());
                    sendUpdate();
                    mc.player.sendSystemMessage(Component.literal("Минерал установлен!"));
                } else {
                    mc.player.sendSystemMessage(Component.literal("§cВозьмите минерал в руку и нажмите на слот!"));
                }
                return true;
            }
        }
        
        return clicked;
    }
    
    private boolean isPickaxe(Item item) {
        return item.toString().contains("pickaxe");
    }
    
    private boolean isMineral(Item item) {
        return MINERAL_ITEMS.contains(item);
    }
    

    
    private void renderSlot(net.minecraft.client.gui.GuiGraphics pGuiGraphics, int x, int y, ItemStack stack) {
        // Рендерим фон слота
        pGuiGraphics.fill(x, y, x + 18, y + 18, 0xFF555555);
        pGuiGraphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF000000);
        
        // Рендерим предмет
        if (!stack.isEmpty()) {
            pGuiGraphics.renderItem(stack, x + 1, y + 1);
            pGuiGraphics.renderItemDecorations(this.font, stack, x + 1, y + 1);
        }
    }

    // Custom Slider для радиуса поиска
    private static class RadiusSlider extends AbstractSliderButton {
        private final EntityClone clone;
        private final Runnable onValueChanged;

        public RadiusSlider(int x, int y, int width, int height, Component message, double value, EntityClone clone, Runnable onValueChanged) {
            super(x, y, width, height, message, value);
            this.clone = clone;
            this.onValueChanged = onValueChanged;
        }

        @Override
        protected void updateMessage() {
            int radius = Mth.floor(Mth.lerp(this.value, 1.0, 1000.0));
            this.setMessage(Component.literal("Радиус поиска: " + radius + " блоков"));
        }

        @Override
        protected void applyValue() {
            int radius = Mth.floor(Mth.lerp(this.value, 1.0, 1000.0));
            clone.setMiner_SearchRadius(radius);
            if (this.onValueChanged != null) {
                this.onValueChanged.run();
            }
        }
    }
} 