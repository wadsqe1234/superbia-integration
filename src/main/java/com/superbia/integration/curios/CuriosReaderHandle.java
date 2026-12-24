package com.superbia.integration.curios;

import com.superbia.api.PortableReaderHandle;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * Handle to one portable reader equipped in a Curios slot of a specific player. Binding
 * changes are written back through {@code setStackInSlot} so Curios persists and syncs them.
 */
final class CuriosReaderHandle implements PortableReaderHandle {
    private final Player owner;
    private final String identifier;
    private final int index;
    private final boolean cosmetic;

    CuriosReaderHandle(Player owner, String identifier, int index, boolean cosmetic) {
        this.owner = owner;
        this.identifier = identifier;
        this.index = index;
        this.cosmetic = cosmetic;
    }

    private IDynamicStackHandler handler(Player player) {
        if (!(player instanceof ServerPlayer) || player != this.owner) {
            return null;
        }
        Optional<ICuriosItemHandler> inventory = CuriosApi.getCuriosInventory(player);
        if (inventory.isEmpty() || this.identifier == null) {
            return null;
        }
        Optional<ICurioStacksHandler> stacksHandler = inventory.get().getStacksHandler(this.identifier);
        if (stacksHandler.isEmpty()) {
            return null;
        }
        IDynamicStackHandler stacks = this.cosmetic
                ? stacksHandler.get().getCosmeticStacks()
                : stacksHandler.get().getStacks();
        if (stacks == null || this.index < 0 || this.index >= stacks.getSlots()) {
            return null;
        }
        return stacks;
    }

    @Override
    public ItemStack stack() {
        IDynamicStackHandler stacks = handler(this.owner);
        if (stacks == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = stacks.getStackInSlot(this.index);
        return stack == null ? ItemStack.EMPTY : stack.copy();
    }

    @Override
    public boolean valid(Player player) {
        if (player == null || player != this.owner || player.isRemoved()) {
            return false;
        }
        IDynamicStackHandler stacks = handler(player);
        return stacks != null && CuriosIntegration.isPortableReader(stacks.getStackInSlot(this.index));
    }

    @Override
    public boolean commit(Player player, ItemStack updatedStack) {
        if (updatedStack == null || !CuriosIntegration.isPortableReader(updatedStack) || !valid(player)) {
            return false;
        }
        IDynamicStackHandler stacks = handler(player);
        if (stacks == null) {
            return false;
        }
        stacks.setStackInSlot(this.index, updatedStack.copy());
        return true;
    }
}
