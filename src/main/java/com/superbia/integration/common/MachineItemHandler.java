package com.superbia.integration.common;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Wraps a vanilla {@link Container} (a Superbia machine block entity) as a NeoForge
 * {@link IItemHandler} for automation (Create funnels, chutes, mechanical arms, ...).
 *
 * <p>Shared code: this class only uses vanilla + NeoForge types and never references
 * any Superbia class. Slot roles are configured by the caller.</p>
 *
 * <ul>
 *   <li>Insertion only happens in {@code insertSlots}; extraction only from {@code extractSlots}.</li>
 *   <li>A slot listed in {@code swallowSlots} consumes items on insertion: the whole stack is
 *       handed to {@link Container#setItem(int, ItemStack)} (machines such as the Pride Matter
 *       Compressor accumulate progress there and clear the slot), so the inserted amount is
 *       reported as fully consumed with no duplication.</li>
 *   <li>Other insertable slots follow the container rules: {@link Container#canPlaceItem(int, ItemStack)},
 *       existing stack compatibility, per-slot limit and {@code getMaxStackSize()}.</li>
 * </ul>
 */
public final class MachineItemHandler implements IItemHandler {
    private final Container container;
    private final int slots;
    private final boolean[] insertable;
    private final boolean[] extractable;
    private final boolean[] swallow;
    private final int[] slotLimits;

    /**
     * @param container     the machine container (slot count is read once)
     * @param insertSlots   slot ids that accept insertions
     * @param extractSlots  slot ids that can be extracted from
     * @param swallowSlots  insertable slot ids whose contents are consumed on insertion
     * @param slotLimits    max stack size per slot (missing/&lt;=0 entries fall back to the container max)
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
        // Never expose the live container stack (IItemHandler contract: callers must not modify it).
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
                // Let the container's own setItem() consume the stack (progress accumulation).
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

    /**
     * Largest stack count in {@code [1, limit]} that {@link Container#canPlaceItem(int, ItemStack)}
     * accepts for this item in this slot (e.g. catalyst slots accept at most 1), or 0 if none.
     */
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
        // Some slots (e.g. a 1-item catalyst slot) only accept single-item stacks; the item
        // itself is still valid, it just gets inserted one at a time.
        return stack.getCount() > 1 && container.canPlaceItem(slot, stack.copyWithCount(1));
    }
}
