package com.sekwah.reskin.client.gui.screens;

import com.sekwah.reskin.core.EntityClone;
import com.sekwah.reskin.network.PacketHandler;
import com.sekwah.reskin.network.protocol.UpdateFarmerJobPacket;
import com.sekwah.reskin.network.protocol.SetFarmerChestPacket;
import com.sekwah.reskin.network.protocol.SetJobActivePacket;
import com.sekwah.reskin.client.event.InputEvents;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class FarmerJobScreen extends CloneJobScreen {

    private Checkbox shouldDepositCheckbox;
    private Checkbox shouldReplantCheckbox;
    private RadiusSlider radiusSlider;
    private Button setChestButton;
    private Button startStopButton;
    private boolean waitingForChest = false;

    public FarmerJobScreen(EntityClone clone) {
        super(clone, Component.translatable("gui.reskin.job_settings.farmer.title"));
    }

    public static void open(EntityClone clone) {
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> net.minecraft.client.Minecraft.getInstance().setScreen(new FarmerJobScreen(clone)));
    }

    @Override
    protected void init() {
        super.init();
        int centerX = this.width / 2;
        int startY = this.height / 4;

        this.addRenderableWidget(new EditBox(this.font, centerX - 100, startY - 20, 200, 20, Component.translatable("gui.reskin.job_settings.farmer.title"))).setEditable(false);

        this.radiusSlider = this.addRenderableWidget(new RadiusSlider(centerX - 100, startY + 20, 200, 20,
                Component.translatable("gui.reskin.job_settings.harvest_radius", clone.getFarmer_HarvestRadius()),
                (double)(clone.getFarmer_HarvestRadius() - 1) / 999.0, clone, this::sendUpdate)
        );
        this.radiusSlider.updateMessage();

        boolean chestSelected = clone.getFarmerChestPos() != null;
        // Если клон только что создан — чекбоксы выключены
        boolean shouldDeposit = clone.getFarmer_ShouldDeposit();
        boolean shouldReplant = clone.getFarmer_ShouldReplant();
        if (chestSelected) {
            this.shouldDepositCheckbox = this.addRenderableWidget(new Checkbox(centerX - 100, startY + 50, 250, 20, Component.translatable("gui.reskin.job_settings.deposit_to_chest"), shouldDeposit, true));
        } else {
            this.shouldDepositCheckbox = null;
        }
        this.setChestButton = this.addRenderableWidget(Button.builder(Component.literal("Установить сундук"), (btn) -> {
            this.waitingForChest = true;
            InputEvents.setWaitingForChest(this.clone.getId());
            this.onClose();
            net.minecraft.client.Minecraft.getInstance().player.sendSystemMessage(Component.literal("Нажмите ПКМ на сундук (обычный или ловушку) для привязки"));
        }).bounds(centerX - 100, startY + 80, 200, 20).build());
        this.shouldReplantCheckbox = this.addRenderableWidget(new Checkbox(centerX - 100, startY + 110, 250, 20, Component.translatable("gui.reskin.job_settings.replant_crops"), shouldReplant, true));

        this.addRenderableWidget(Button.builder(Component.translatable("gui.reskin.job_settings.done"), (p_280798_) -> {
            this.onClose();
        }).bounds(centerX - 50, startY + 150, 100, 20).build());

        String startStopText = clone.isJobActive() ? "Закончить рабочий день" : "Начать работу!";
        this.startStopButton = this.addRenderableWidget(Button.builder(Component.literal(startStopText), (btn) -> {
            boolean newActive = !clone.isJobActive();
            clone.setJobActive(newActive);
            btn.setMessage(Component.literal(newActive ? "Закончить рабочий день" : "Начать работу!"));
            PacketHandler.INSTANCE.sendToServer(new SetJobActivePacket(this.clone.getId(), newActive));
        }).bounds(centerX - 100, startY + 180, 200, 20).build());
    }

    public boolean isWaitingForChest() {
        return waitingForChest;
    }

    public void setWaitingForChest(boolean waiting) {
        this.waitingForChest = waiting;
    }

    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        boolean clicked = super.mouseClicked(pMouseX, pMouseY, pButton);
        if (this.shouldDepositCheckbox != null && this.shouldDepositCheckbox.active && this.shouldDepositCheckbox.isMouseOver(pMouseX, pMouseY)) {
            boolean newValue = !clone.getFarmer_ShouldDeposit();
            clone.setFarmer_ShouldDeposit(newValue);
            sendUpdate();
            return true;
        }
        if (this.shouldReplantCheckbox.active && this.shouldReplantCheckbox.isMouseOver(pMouseX, pMouseY)) {
            boolean newValue = !clone.getFarmer_ShouldReplant();
            clone.setFarmer_ShouldReplant(newValue);
            sendUpdate();
            return true;
        }
        return clicked;
    }

    private void sendUpdate() {
        PacketHandler.INSTANCE.sendToServer(new UpdateFarmerJobPacket(
                this.clone.getId(),
                clone.getFarmer_HarvestRadius(),
                clone.getFarmer_ShouldDeposit(),
                clone.getFarmer_ShouldReplant()
        ));
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        // Синхронизируем состояние чекбоксов и кнопки с clone (только серверное значение)
        if (this.shouldDepositCheckbox != null) {
            if (this.shouldDepositCheckbox.selected() != clone.getFarmer_ShouldDeposit()) {
                this.shouldDepositCheckbox.onPress();
            }
        }
        if (this.shouldReplantCheckbox != null) {
            if (this.shouldReplantCheckbox.selected() != clone.getFarmer_ShouldReplant()) {
                this.shouldReplantCheckbox.onPress();
            }
        }
        if (this.startStopButton != null) {
            boolean isActive = clone.isJobActive();
            this.startStopButton.setMessage(Component.literal(isActive ? "Закончить рабочий день" : "Начать работу!"));
            this.startStopButton.active = true;
        }
        this.renderBackground(pGuiGraphics);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        pGuiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 16777215);
    }

    // Custom Slider
    private static class RadiusSlider extends AbstractSliderButton {
        private final EntityClone clone;
        private final Runnable updateCallback;

        public RadiusSlider(int x, int y, int width, int height, Component message, double initialValue, EntityClone clone, Runnable updateCallback) {
            super(x, y, width, height, message, initialValue);
            this.clone = clone;
            this.updateCallback = updateCallback;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            int radius = (int)Mth.lerp(Mth.clamp(this.value, 0.0, 1.0), 1, 1000);
            this.setMessage(Component.translatable("gui.reskin.job_settings.harvest_radius", radius));
        }

        @Override
        protected void applyValue() {
            int radius = (int)Mth.lerp(Mth.clamp(this.value, 0.0, 1.0), 1, 1000);
            this.clone.setFarmer_HarvestRadius(radius);
            this.updateCallback.run();
        }
    }
} 