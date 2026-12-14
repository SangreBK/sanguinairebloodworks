package com.sanguinaire.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Item NBT moved into data components in 1.20.5. The mod keeps its own per-item values (serum type, blood type,
 * cane mode, briefcase contents, ...) in the {@code minecraft:custom_data} component, which is where the game's
 * world upgrader puts the old free-form item tag. That way items from a 1.20.1 world keep their data.
 */
public final class ItemData {
    private ItemData() {
    }

    /** A copy of the stack's custom tag, or {@code null} when it has none. Changing the copy changes nothing. */
    @Nullable
    public static CompoundTag getTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }

    /** The stack's custom tag as a copy, or a new empty tag. */
    public static CompoundTag getOrEmpty(ItemStack stack) {
        CompoundTag tag = getTag(stack);
        return tag == null ? new CompoundTag() : tag;
    }

    public static boolean has(ItemStack stack, String key) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.contains(key);
    }

    /** Edits the stack's custom tag in place (the old {@code getOrCreateTag()} pattern). */
    public static void update(ItemStack stack, Consumer<CompoundTag> editor) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, editor);
    }

    /** Replaces the stack's custom tag; an empty tag removes the component. */
    public static void set(ItemStack stack, CompoundTag tag) {
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    public static void remove(ItemStack stack, String key) {
        if (has(stack, key)) {
            update(stack, tag -> tag.remove(key));
        }
    }
}
