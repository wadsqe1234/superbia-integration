package com.superbia.integration.create;

import com.simibubi.create.content.equipment.goggles.GogglesItem;

/**
 * Create-only goggles hook. Kept in a separate class so that an API change or removal of
 * {@code GogglesItem} only disables the goggles feature (caught in
 * {@code CreateIntegration}) instead of breaking the rest of the Create integration.
 */
final class CreateGogglesHook {
    private CreateGogglesHook() {
    }

    static void register() {
        GogglesItem.addIsWearingPredicate(CreateGoggles::hasGoggles);
    }
}
