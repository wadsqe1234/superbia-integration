package com.superbia.integration.curios;

import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Curio behaviour for the portable reader. It can be equipped in any slot (item tag
 * {@code curios:curio}); right-click use stays with the core item (opening storage), so
 * Curios must not auto-equip it from use.
 */
final class PortableReaderCurio implements ICurioItem {
    static final PortableReaderCurio INSTANCE = new PortableReaderCurio();

    private PortableReaderCurio() {
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return false;
    }
}
