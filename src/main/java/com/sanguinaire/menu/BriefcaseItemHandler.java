package com.sanguinaire.menu;

import com.sanguinaire.item.SerumBriefcaseItem;
import com.sanguinaire.registry.ModTags;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * The Serum Briefcase's inventory: a fixed-size, filtered item handler whose contents are persisted on the
 * briefcase {@link ItemStack} in the vanilla {@code minecraft:container} data component (1.21 port).
 * <p>
 * Because the contents live on the item stack itself, they automatically survive the briefcase being closed,
 * dropped, moved, stored in a chest, the player logging out, or changing dimensions.
 */
public class BriefcaseItemHandler extends ItemStackHandler {
    public static final int ROWS = 2;
    public static final int COLUMNS = 9;
    public static final int SIZE = ROWS * COLUMNS;

    public BriefcaseItemHandler() {
        super(SIZE);
    }

    /**
     * The single source of truth for what the briefcase accepts: items in {@link ModTags#BRIEFCASE_STORABLE}
     * (serums and Empty Syringes), never another briefcase and never any item that refuses to be placed inside
     * container items (e.g. shulker boxes). This prevents recursive storage even if a datapack edits the tag.
     */
    public static boolean isStorable(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof SerumBriefcaseItem) {
            return false;
        }
        if (!stack.getItem().canFitInsideContainerItems()) {
            return false;
        }
        return stack.is(ModTags.BRIEFCASE_STORABLE);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return isStorable(stack);
    }

    /**
     * Replaces this handler's contents with those stored on the briefcase, without firing change callbacks.
     *
     * @return stacks found on the item that are not allowed in the briefcase (e.g. inserted by commands or a changed
     * tag). They are removed from the handler and must be returned to the player by the caller, never deleted.
     */
    public List<ItemStack> loadFrom(ItemStack briefcase) {
        List<ItemStack> rejected = new ArrayList<>();
        NonNullList<ItemStack> stored = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ItemContainerContents contents = briefcase.get(DataComponents.CONTAINER);
        if (contents != null) {
            contents.copyInto(stored);
        }
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stored.get(i);
            if (stack.isEmpty() || isStorable(stack)) {
                stacks.set(i, stack);
            } else {
                stacks.set(i, ItemStack.EMPTY);
                rejected.add(stack);
            }
        }
        return rejected;
    }

    /** Writes the current contents onto the briefcase stack. */
    public void saveTo(ItemStack briefcase) {
        List<ItemStack> copy = new ArrayList<>(stacks.size());
        for (ItemStack stack : stacks) {
            copy.add(stack.copy());
        }
        briefcase.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(copy));
    }

    /** Read-only view of the stacks stored on a briefcase, for tooltips. */
    public static List<ItemStack> readContents(ItemStack briefcase) {
        List<ItemStack> contents = new ArrayList<>();
        ItemContainerContents stored = briefcase.get(DataComponents.CONTAINER);
        if (stored != null) {
            stored.nonEmptyItemsCopy().forEach(contents::add);
        }
        return contents;
    }
}
