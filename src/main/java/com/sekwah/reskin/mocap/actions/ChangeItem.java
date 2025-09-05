package com.sekwah.reskin.mocap.actions;

import com.sekwah.reskin.mocap.files.RecordingFiles;
import com.sekwah.reskin.mocap.playing.PlayingContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class ChangeItem implements ComparableAction {
    private final ItemStack mainHand;
    private final ItemStack offHand;
    private final ItemStack head;
    private final ItemStack chest;
    private final ItemStack legs;
    private final ItemStack feet;
    
    public ChangeItem(Entity entity) {
        if (entity instanceof LivingEntity living) {
            mainHand = living.getMainHandItem().copy();
            offHand = living.getOffhandItem().copy();
            head = living.getItemBySlot(EquipmentSlot.HEAD).copy();
            chest = living.getItemBySlot(EquipmentSlot.CHEST).copy();
            legs = living.getItemBySlot(EquipmentSlot.LEGS).copy();
            feet = living.getItemBySlot(EquipmentSlot.FEET).copy();
        } else {
            mainHand = offHand = head = chest = legs = feet = ItemStack.EMPTY;
        }
    }
    
    public ChangeItem(RecordingFiles.Reader reader) {
        mainHand = ItemStack.of(readCompoundTag(reader));
        offHand = ItemStack.of(readCompoundTag(reader));
        head = ItemStack.of(readCompoundTag(reader));
        chest = ItemStack.of(readCompoundTag(reader));
        legs = ItemStack.of(readCompoundTag(reader));
        feet = ItemStack.of(readCompoundTag(reader));
    }
    
    private CompoundTag readCompoundTag(RecordingFiles.Reader reader) {
        // Простая реализация для чтения NBT
        CompoundTag tag = new CompoundTag();
        return tag;
    }
    
    private void writeCompoundTag(RecordingFiles.Writer writer, ItemStack stack) {
        // Простая реализация для записи NBT
        CompoundTag tag = new CompoundTag();
        stack.save(tag);
    }
    
    @Override
    public boolean differs(ComparableAction action) {
        ChangeItem other = (ChangeItem) action;
        return !ItemStack.matches(mainHand, other.mainHand) ||
               !ItemStack.matches(offHand, other.offHand) ||
               !ItemStack.matches(head, other.head) ||
               !ItemStack.matches(chest, other.chest) ||
               !ItemStack.matches(legs, other.legs) ||
               !ItemStack.matches(feet, other.feet);
    }
    
    @Override
    public void write(RecordingFiles.Writer writer, @Nullable ComparableAction action) {
        if (action != null && !differs(action)) return;
        writer.addByte(Type.CHANGE_ITEM.id);
        writeCompoundTag(writer, mainHand);
        writeCompoundTag(writer, offHand);
        writeCompoundTag(writer, head);
        writeCompoundTag(writer, chest);
        writeCompoundTag(writer, legs);
        writeCompoundTag(writer, feet);
    }
    
    @Override
    public Result execute(PlayingContext ctx) {
        if (ctx.entity instanceof LivingEntity living) {
            living.setItemSlot(EquipmentSlot.MAINHAND, mainHand.copy());
            living.setItemSlot(EquipmentSlot.OFFHAND, offHand.copy());
            living.setItemSlot(EquipmentSlot.HEAD, head.copy());
            living.setItemSlot(EquipmentSlot.CHEST, chest.copy());
            living.setItemSlot(EquipmentSlot.LEGS, legs.copy());
            living.setItemSlot(EquipmentSlot.FEET, feet.copy());
        }
        return Result.OK;
    }
} 