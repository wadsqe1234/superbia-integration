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
 * AE2 storage view of one Black Hole Interface. Every operation resolves the interface's
 * current active binding through {@link StorageApi#interfaceBinding} and uses the binding
 * player ({@code actorId}) as the channel actor, so channel access rules are inherited from
 * the binding player. Items are read and written directly on the bound channel ledger in
 * {@code long} amounts; the interface's 27-slot buffer, transfer mode and filters are not used.
 *
 * <p>The available-stacks snapshot is rebuilt only when the bound channel, actor or ledger
 * revision changes. Successful real inserts/extracts update the snapshot incrementally. All
 * methods are expected on the server thread; if called elsewhere they fail safe (empty/zero).</p>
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
                    // Fall through to the unbound/ unavailable label.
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

    /** Active binding of the interface, or empty when unbound, removed, revoked or off-thread. */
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

    /**
     * Resolves the current binding and keeps the cached snapshot in sync with the channel
     * ledger revision. Returns the active binding, or {@code null} when unavailable.
     */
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

    /**
     * After a real mutation through this adapter the snapshot already reflects our own delta;
     * adopt the new ledger revision so the next read does not trigger a full rebuild. If the
     * binding changed in the meantime, drop the snapshot so it is rebuilt on the next read.
     */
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
