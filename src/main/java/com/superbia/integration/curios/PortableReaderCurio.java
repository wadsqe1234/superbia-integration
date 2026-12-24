package com.superbia.integration.curios;

import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Curio item behavior: valid in any slot via {@code curios:curio}; right-click opens storage instead of equipping. */
final class PortableReaderCurio implements ICurioItem {
    static final PortableReaderCurio INSTANCE = new PortableReaderCurio();

    private PortableReaderCurio() {
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return false;
    }
}
