package com.superbia.integration.common;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Exposes a machine's vanilla {@link Container} as an {@link IItemHandler} for automation.
 * Insertions use {@code insertSlots}, extractions use {@code extractSlots}, and
 * {@code swallowSlots} are consumed by the container on insertion.
 */
public final class MachineItemHandler implements IItemHandler {
    private final Container container;
    private final int slots;
    private final boolean[] insertable;
    private final boolean[] extractable;
    private final boolean[] swallow;
    private final int[] slotLimits;

    /**
     * @param container machine container
     * @param insertSlots insertable slot ids
     * @param extractSlots extractable slot ids
     * @param swallowSlots insert slots consumed on insertion
     * @param slotLimits per-slot stack limits; missing or non-positive entries use the container max
     */
    public MachineItemHandler(Container container, int[] insertSlots, int[] extractSlots, int[] swallowSlots, int[] slotLimits) {
        this.container = container;
        this.slots = container.getContainerSize();
        this.insertable = mark(this.slots, insertSlots);
        this.extractable = mark(this.slots, extractSlots);
        this.swallow = mark(this.slots, swallowSlots);
        this.slotLimits = new int[this.slots];
        int fallback = Math.max(1, container.getMaxStackSize());
        for (int i = 0; i < this.slots; i++) {
            int limit = (slotLimits != null && i < slotLimits.length && slotLimits[i] > 0) ? slotLimits[i] : fallback;
            this.slotLimits[i] = Math.min(limit, fallback);
        }
    }

    private static boolean[] mark(int size, int[] ids) {
        boolean[] flags = new boolean[size];
        if (ids != null) {
            for (int id : ids) {
                if (id >= 0 && id < size) {
                    flags[id] = true;
                }
            }
        }
        return flags;
    }

    private boolean validSlot(int slot) {
        return slot >= 0 && slot < slots;
    }

    @Override
    public int getSlots() {
        return slots;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        if (!validSlot(slot)) {
            return ItemStack.EMPTY;
        }
        // Callers must not modify the live container stack.
        return container.getItem(slot).copy();
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !validSlot(slot) || !insertable[slot]) {
            return stack;
        }

        if (swallow[slot]) {
            if (!container.canPlaceItem(slot, stack)) {
                return stack;
            }
            if (!simulate) {
                // Let the container consume swallowed items.
                container.setItem(slot, stack.copy());
                container.setChanged();
            }
            return ItemStack.EMPTY;
        }

        int limit = slotLimits[slot];
        ItemStack existing = container.getItem(slot);
        if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, stack)) {
            return stack;
        }
        int accepted = maxAcceptedCount(slot, stack, limit);
        if (accepted <= 0) {
            return stack;
        }
        int space = accepted - existing.getCount();
        if (space <= 0) {
            return stack;
        }
        int toInsert = Math.min(stack.getCount(), space);
        if (!simulate) {
            int newCount = existing.isEmpty() ? toInsert : existing.getCount() + toInsert;
            container.setItem(slot, stack.copyWithCount(newCount));
            container.setChanged();
        }
        ItemStack remainder = stack.copy();
        remainder.shrink(toInsert);
        return remainder;
    }

    /** Largest stack size up to the limit accepted by Container#canPlaceItem, or 0. */
    private int maxAcceptedCount(int slot, ItemStack stack, int limit) {
        for (int count = limit; count >= 1; count--) {
            if (container.canPlaceItem(slot, stack.copyWithCount(count))) {
                return count;
            }
        }
        return 0;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0 || !validSlot(slot) || !extractable[slot]) {
            return ItemStack.EMPTY;
        }
        ItemStack existing = container.getItem(slot);
        if (existing.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int toExtract = Math.min(amount, Math.min(existing.getCount(), existing.getMaxStackSize()));
        if (toExtract <= 0) {
            return ItemStack.EMPTY;
        }
        if (simulate) {
            return existing.copyWithCount(toExtract);
        }
        ItemStack removed = container.removeItem(slot, toExtract);
        container.setChanged();
        return removed;
    }

    @Override
    public int getSlotLimit(int slot) {
        if (!validSlot(slot)) {
            return 0;
        }
        return slotLimits[slot];
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (stack.isEmpty() || !validSlot(slot) || !insertable[slot]) {
            return false;
        }
        if (container.canPlaceItem(slot, stack)) {
            return true;
        }
        // Single-item slots still accept their item, one at a time.
        return stack.getCount() > 1 && container.canPlaceItem(slot, stack.copyWithCount(1));
    }
}
