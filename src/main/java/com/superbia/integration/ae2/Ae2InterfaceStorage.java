package com.superbia.integration.ae2;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import com.superbia.api.SuperbiaItems;
import com.superbia.api.storage.StorageApi;
import com.superbia.api.storage.StorageChannelInfo;
import com.superbia.api.storage.StorageInterfaceBinding;
import com.superbia.api.storage.StorageStoredType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/**
 * ME storage view of one bound Black Hole Interface.
 * Reads and writes the bound channel ledger directly in long amounts, bypassing the
 * interface's buffer, transfer mode and filters. Server thread only; off-thread calls fail safe.
 */
final class Ae2InterfaceStorage implements MEStorage {
    private final ServerLevel level;
    private final BlockPos pos;

    private final KeyCounter snapshot = new KeyCounter();
    private boolean snapshotValid;
    private UUID snapshotChannelId;
    private UUID snapshotActorId;
    private long snapshotRevision;

    Ae2InterfaceStorage(ServerLevel level, BlockPos pos) {
        this.level = level;
        this.pos = pos;
    }

    @Override
    public Component getDescription() {
        Optional<StorageInterfaceBinding> binding = currentBinding();
        if (binding.isPresent()) {
            MinecraftServer server = level.getServer();
            if (server != null && server.isSameThread()) {
                try {
                    Optional<StorageChannelInfo> channel = StorageApi.channel(server, binding.get().channelId());
                    if (channel.isPresent()) {
                        return Component.translatable("gui.superbia_integration.ae2.interface_storage",
                                channel.get().name());
                    }
                } catch (RuntimeException | LinkageError ignored) {
                    // Unbound or unavailable.
                }
            }
        }
        return Component.translatable("gui.superbia_integration.ae2.interface_storage.unbound");
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        if (out == null) {
            return;
        }
        if (refreshIfNeeded() == null || !snapshotValid) {
            return;
        }
        out.addAll(snapshot);
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof AEItemKey itemKey) || amount <= 0L || mode == null) {
            return 0L;
        }
        StorageInterfaceBinding binding = refreshIfNeeded();
        if (binding == null) {
            return 0L;
        }
        ItemStack prototype = itemKey.toStack(1);
        if (prototype.isEmpty() || prototype.is(SuperbiaItems.ARTIFICIAL_BLACKHOLE_DRIVE.get())) {
            return 0L;
        }
        boolean simulate = mode == Actionable.SIMULATE;
        long moved;
        try {
            moved = StorageApi.insert(level.getServer(), binding.actorId(), binding.channelId(),
                    prototype, amount, simulate);
        } catch (RuntimeException | LinkageError e) {
            invalidateSnapshot();
            return 0L;
        }
        if (!simulate && moved > 0L) {
            if (snapshotValid) {
                snapshot.add(itemKey, moved);
            }
            syncRevisionAfterMutation();
        }
        return moved;
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof AEItemKey itemKey) || amount <= 0L || mode == null) {
            return 0L;
        }
        StorageInterfaceBinding binding = refreshIfNeeded();
        if (binding == null) {
            return 0L;
        }
        ItemStack prototype = itemKey.toStack(1);
        if (prototype.isEmpty()) {
            return 0L;
        }
        boolean simulate = mode == Actionable.SIMULATE;
        long moved;
        try {
            moved = StorageApi.extract(level.getServer(), binding.actorId(), binding.channelId(),
                    prototype, amount, simulate);
        } catch (RuntimeException | LinkageError e) {
            invalidateSnapshot();
            return 0L;
        }
        if (!simulate && moved > 0L) {
            if (snapshotValid) {
                long remaining = snapshot.get(itemKey) - moved;
                if (remaining > 0L) {
                    snapshot.set(itemKey, remaining);
                } else {
                    snapshot.remove(itemKey);
                }
            }
            syncRevisionAfterMutation();
        }
        return moved;
    }

    /** Current interface binding, or empty when unavailable. */
    private Optional<StorageInterfaceBinding> currentBinding() {
        MinecraftServer server = level.getServer();
        if (server == null || !server.isSameThread()) {
            return Optional.empty();
        }
        try {
            return StorageApi.interfaceBinding(level, pos);
        } catch (RuntimeException | LinkageError e) {
            return Optional.empty();
        }
    }

    /** Returns the current binding, rebuilding the snapshot when the ledger revision changed. */
    private StorageInterfaceBinding refreshIfNeeded() {
        Optional<StorageInterfaceBinding> current = currentBinding();
        if (current.isEmpty()) {
            invalidateSnapshot();
            return null;
        }
        StorageInterfaceBinding binding = current.get();
        if (snapshotValid
                && binding.channelId().equals(snapshotChannelId)
                && binding.actorId().equals(snapshotActorId)
                && binding.revision() == snapshotRevision) {
            return binding;
        }
        rebuildSnapshot(binding);
        return binding;
    }

    private void rebuildSnapshot(StorageInterfaceBinding binding) {
        snapshot.clear();
        snapshotValid = false;
        MinecraftServer server = level.getServer();
        if (server == null || !server.isSameThread()) {
            return;
        }
        try {
            int offset = 0;
            while (true) {
                List<StorageStoredType> page = StorageApi.contents(server, binding.channelId(), binding.actorId(),
                        offset, StorageApi.MAX_CONTENT_PAGE);
                if (page.isEmpty()) {
                    break;
                }
                for (StorageStoredType entry : page) {
                    if (entry == null || entry.count() <= 0L) {
                        continue;
                    }
                    ItemStack descriptor = entry.descriptor();
                    if (descriptor.isEmpty()) {
                        continue;
                    }
                    AEItemKey key = AEItemKey.of(descriptor);
                    if (key == null) {
                        continue;
                    }
                    snapshot.add(key, entry.count());
                }
                if (page.size() < StorageApi.MAX_CONTENT_PAGE) {
                    break;
                }
                offset += page.size();
            }
            snapshotChannelId = binding.channelId();
            snapshotActorId = binding.actorId();
            snapshotRevision = binding.revision();
            snapshotValid = true;
        } catch (RuntimeException | LinkageError e) {
            invalidateSnapshot();
        }
    }

    /** Adopts the new ledger revision after a local change, or invalidates the snapshot if the binding changed. */
    private void syncRevisionAfterMutation() {
        if (!snapshotValid) {
            return;
        }
        Optional<StorageInterfaceBinding> after = currentBinding();
        if (after.isPresent()
                && after.get().channelId().equals(snapshotChannelId)
                && after.get().actorId().equals(snapshotActorId)) {
            snapshotRevision = after.get().revision();
        } else {
            invalidateSnapshot();
        }
    }

    private void invalidateSnapshot() {
        snapshot.clear();
        snapshotValid = false;
        snapshotChannelId = null;
        snapshotActorId = null;
        snapshotRevision = 0L;
    }
}
