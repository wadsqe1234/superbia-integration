package com.superbia.integration.create;

import com.simibubi.create.content.equipment.goggles.GogglesItem;

/** Isolates the Create-only GogglesItem hook so API changes disable only goggles support. */
final class CreateGogglesHook {
    private CreateGogglesHook() {
    }

    static void register() {
        GogglesItem.addIsWearingPredicate(CreateGoggles::hasGoggles);
    }
}
