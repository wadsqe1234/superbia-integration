package com.superbia.integration.curios;

import com.superbia.api.PortableReaderHandle;
import com.superbia.api.PortableReaderSource;
import com.superbia.integration.IntegrationConfig;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/**
 * Portable reader source backed by the player's equipped Curios inventory. All methods are
 * invoked by the core on the server thread with a server player.
 */
final class CuriosReaderSource implements PortableReaderSource {
    static final CuriosReaderSource INSTANCE = new CuriosReaderSource();

    private CuriosReaderSource() {
    }

    @Override
    public Optional<PortableReaderHandle> find(Player player) {
        if (!IntegrationConfig.curiosEnabled() || !(player instanceof ServerPlayer)) {
            return Optional.empty();
        }
        Optional<ICuriosItemHandler> inventory = CuriosApi.getCuriosInventory(player);
        if (inventory.isEmpty()) {
            return Optional.empty();
        }
        Optional<SlotResult> found = inventory.get().findFirstCurio(CuriosIntegration::isPortableReader);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        SlotResult result = found.get();
        SlotContext context = result.slotContext();
        if (context == null || !CuriosIntegration.isPortableReader(result.stack())) {
            return Optional.empty();
        }
        return Optional.of(new CuriosReaderHandle(player, context.identifier(), context.index(), context.cosmetic()));
    }
}
