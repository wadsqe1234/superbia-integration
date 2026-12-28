# Changelog

## [1.1.0] - 2026-12-29

### Added

- Iris fallback for the Origin Core (`pride_origin_core`): a baked 64-frame celestial flipbook (64x64 per frame, 100 ms per frame, 6.4 s loop) replaces its custom shader overlay while an Iris shader pack is active; it follows camera yaw/pitch outside the GUI.
- Iris fallback for Superbia Horse Armor and Wolf Armor: baked 16-frame star overlays (200 ms per frame) on the entity armor layers, plus baked star overlays for both item icons. The vanilla base armor textures remain underneath; Artificial Bedrock mount armor uses only vanilla layers and needs no fallback.

### Changed

- Updated the required Superbia version to 3.1.0.
- Removed the "when a mod is installed" prefix sentences from all guide texts (ProjectE, Create, AE2 and Iris) in English and Simplified Chinese.
- Shortened and standardized comments in the new Iris fallback code.

### Fixed

- Pending vanilla armor batches are now flushed before drawing the new mount armor star overlays, so the baked stars render above the base armor.
- Completed the missing baked item-icon overlays for Superbia Horse Armor and Wolf Armor.
- ProjectE EMC mapping now recognizes the Precision Matter Crafting Table's 9x9 shapeless recipe type (`superbia:pride_crafting_table_shapeless`), so shapeless results such as the Origin Core receive EMC from their ingredients.

## [1.0.0] - 2026-12-25

### Added

- ProjectE integration: EMC mappings for Superbia crafting recipes, Origin Analyst cores, machine-only outputs and remap diagnostics.
- Create integration: machine item automation and Engineer's Goggles installation/removal for helmets.
- Applied Energistics 2 integration: ME Storage Bus direct read/write access to a bound Black Hole Interface channel.
- Curios integration: Portable Black Hole Information Reader equippable in any Curio slot and usable via the storage hotkey while equipped.
- Iris shader fallback (client): baked fallbacks for the energy shield, annihilation cloud, wings, cosmic items, full-set star veil, first-person arms and armor star cells while a shader pack is active.
- Mekanism integration: Superbia armor provides hazmat-suit radiation shielding per slot (helmet 25%, chestplate 40%, leggings 20%, boots 15%); the full set blocks new radiation exposure, and full-set healing (core `isGuarded`, with its 20-tick grace period and breach-window exception) cures existing internal radiation.
- Guide entries for ProjectE, Create, AE2, Iris and Mekanism under the Intro category, with English and Simplified Chinese texts. The Mekanism entry summarizes full-set radiation immunity and healing.
- Client-side pinyin search for storage terminals.
- Runtime configuration switches for all optional integrations and pinyin search.

### Changed

- Simplified the AE2, Iris and Mekanism guide texts; removed the AE2 and Iris tip sections.
- Removed two unused Iris fallback textures (`fx_white.png`, `shield_surface_static.png`), dead rendering code and unused Gradle version properties.
- Shortened and standardized source, configuration and build comments.

### Fixed

- Integration failure and exception logs now attach the throwable without leaving a literal `{}` placeholder.
- Added missing English and Chinese translation names for the ProjectE EMC mapper and Pride Crafting Table recipe mapper.
