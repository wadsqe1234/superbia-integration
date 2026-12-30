# Changelog

## [1.1.1] - 2026-12-30

### Added

- Farmer's Delight 1.3.4 integration, including the add-on's first own item: the **Blade of Reality Collapse** (现实坍缩之刃, ID `superbia_integration:superbia_knife`), with a red item name. It is crafted on the core's Precision Matter Crafting Table using the core `superbia:pride_crafting_table` recipe type (9x9 pattern: a 5x5 shape with an `SU`/`SU`/`SU` diagonal band of Superbia ingots (S) and Unstable Superbia ingots (U) shifted one column left per row, Artificial Bedrock below its left end, and a Pride Origin Core at the lower-left), so JEI and the guide book display the trimmed, centred 5x5 shape exactly like core recipes.

- Added the **Artificial Bedrock Knife** (人造基岩刀, `superbia_integration:artificial_bedrock_knife`): a Farmer's Delight Diamond Knife upgraded with the core Artificial Bedrock Smithing Template and Artificial Bedrock (`minecraft:smithing_transform`, recipe `superbia_integration:artificial_bedrock_knife_smithing`). It uses the core `ModTiers.ARTIFICIAL_BEDROCK` tier (4683 durability = 3x diamond, enchantment value 20, netherite mining level, artificial-bedrock repair), `Rarity.RARE`, fire resistance, attack damage 8.5 (modifier 4.5 + Tiers.DIAMOND attack damage bonus 3.0 + player base 1), attack speed 2.0 (-2.0 modifier) and the description "Durable, reliable." like the other artificial bedrock tools. It is a plain Farmer's Delight knife (knife tags, FD's original loot rules, no instant break, no extra strike), registered in Farmer's Delight's creative tab before the Blade of Reality Collapse. Tagged `superbia:harden` (dropped form immune to fire, lava, cactus and explosions; still despawns on the vanilla timer).

### Changed

- Development and runtime dependencies now use Superbia core 3.1.1 (`libs/superbia-3.1.1.jar`); the minimum required core version remains 3.1.0.

### Fixed

- Fixed the development client reporting `superbia` as a missing prerequisite after the core jar was upgraded from 3.1.0 to 3.1.1 (the build still referenced the replaced 3.1.0 jar).
- Fixed the knife's Iris fallback only showing in first person: non-GUI item overlays now draw depth-tested quads on both faces, so the blade stars remain visible in third person and on dropped items.
- Dropped the earlier approach of overriding Farmer's Delight's loot modifier files to exclude the blade; those 9 overrides were removed so FD's original rules apply to every knife.
- The development client now includes JEI 19.76.1.481 and KubeJS 2101.7.2-build.382 as runtime-only dependencies, matching the core project's test environment.

## [1.1.0] - 2026-12-29

### Added

- Iris fallback for the Origin Core (`pride_origin_core`): a baked 64-frame celestial flipbook (64x64 per frame, 100 ms per frame, 6.4 s loop) replaces its custom shader overlay while an Iris shader pack is active; it follows camera yaw/pitch outside the GUI.
- Iris fallback for Superbia Horse Armor and Wolf Armor: baked 16-frame star overlays (200 ms per frame) on the entity armor layers, plus baked star overlays for both item icons. The vanilla base armor textures remain underneath; Artificial Bedrock mount armor uses only vanilla layers and needs no fallback.

### Changed

- Updated the required Superbia version to 3.1.0.

- Shortened and standardized comments in the new Iris fallback code.

### Fixed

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
