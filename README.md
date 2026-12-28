# Superbia Integration

Optional NeoForge 1.21.1 add-on that integrates Superbia with other mods. Superbia is the only required dependency; every integration is optional and inactive when its mod is absent.

## Requirements

- Minecraft 1.21.1, NeoForge 21.1.x, Java 21
- Superbia 3.1.0+
- Optional: ProjectE 1.1.0, Create 6.0.10, Applied Energistics 2 19.2.20 (with GuideME 21.1.22), Curios 9.6.1+1.21.1, Mekanism 10.7.20.86
- Optional client rendering: Iris 1.8.14-beta.1 + Sodium 0.8.14-beta.3

Install Superbia and any optional mods you want, then put `superbia_integration-1.1.0.jar` into `mods/`. Missing optional mods are skipped with a log line.

## Features

### ProjectE
- Adds EMC values through ProjectE's own calculation: Precision Matter Crafting Table recipes, both shaped and the 9x9 shapeless type, are mapped from their ingredients.
- Origin Analyst cores are priced as the configured count of matching vanilla materials (`pride_origin_analyst.items_per_core`, default 640) plus one tiny artificial black hole.
- Tiny artificial black hole EMC follows `pride_matter_compressor.items_per_output`; artificial dark matter is fixed at 2,048.
- Logs remapped EMC values. No learning lock is applied, and Time Watch may accelerate Superbia machines.

### Create
- Exposes machine `ItemHandler` capability for the Dark Matter Laboratory, Matter Compressor and Origin Analyst, so funnels, chutes and mechanical arms can insert/extract according to each machine's slot rules.
- Wearing the Superbia helmet counts as wearing Engineer's Goggles.
- Combine an Artificial Bedrock Helmet with Engineer's Goggles (shapeless) to install them, preserving enchantments, durability and custom name. Place the equipped helmet alone in a crafting table to remove the goggles. Recipes exist only while Create is installed.
- Superbia's Nether Pressure Core already provides its own automation support.

### Applied Energistics 2
- An AE2 Storage Bus attached to a bound Black Hole Interface reads and writes the whole bound channel directly as `ME_STORAGE` (item keys, `long` amounts).
- The interface's 27-slot buffer, transfer mode and filters do not apply to this direct path; AE2 Storage Bus cards/filters work as usual.
- Access follows the player who bound the interface. An unbound interface or an invalid binding exposes no storage and accepts no insertions. Artificial Black Hole Drives cannot be stored.

### Curios
- Makes the Portable Black Hole Information Reader equippable in any Curio slot; right-click behavior is unchanged.
- While equipped, the storage hotkey (default `B`) opens the reader; binding/unbinding is written back to the equipped stack.
- Players need Curios slots from their Curios config or another slot-providing mod/datapack.

### Iris shader fallback (client)
- When an Iris shader pack is active, baked fallbacks automatically replace Superbia's custom shader effects: annihilation cloud, energy shield, flying wings, cosmic items, full-set star veil (including first-person arms) and armor star cells.
- New in 1.1.0: the Origin Core uses a baked 64-frame celestial flipbook; Superbia Horse and Wolf Armor use baked 16-frame star overlays on their entity layers and baked star overlays on their item icons. Artificial Bedrock mount armor uses only vanilla layers and needs no fallback.
- With Iris absent or shaders disabled, the core's native rendering is used unchanged. Fallback is visual only.
- Your own energy shield is hidden in first person; press `F5` for third person.

### Mekanism
- Wearing the full Superbia armor set grants complete immunity to radiation and cures existing internal radiation.
- Shielding matches Mekanism's hazmat suit per piece: helmet 25%, chestplate 40%, leggings 20%, boots 15%. Full-set healing follows the core's `isGuarded` state, including its 20-tick grace period after a piece is removed and its breach-window exception; per-piece shielding follows the pieces actually worn.

### Pinyin search (client)
- Adds full-pinyin, initials, mixed Chinese/Latin and polyphonic search to Superbia storage terminals; built-in search still works.
- Bundles a Han pinyin table from mozillazg/pinyin-data (MIT), no extra mod dependency.

### Guide entries
- Every integration or compatibility project has a corresponding guide entry in the Intro category when its mod is installed.
- Texts are provided in `en_us` and `zh_cn`.

## Configuration

`config/superbia_integration-common.toml`; all switches default to `true`.

| Key | Effect |
|---|---|
| `projecte.enabled` | Enable ProjectE hooks. |
| `projecte.emc_values` | Contribute Superbia EMC mappings. |
| `create.enabled` | Enable Create hooks (automation and goggles behavior). |
| `create.automation_bridge` | Expose machine item automation capability. |
| `ae2.enabled` | Enable AE2 hooks. |
| `ae2.storage_bus_bridge` | Expose bound Black Hole Interface channels to AE2 Storage Buses. |
| `curios.enabled` | Enable the Curio equipment and equipped-reader source. |
| `iris.baked_fallback` | Use baked fallback rendering while an Iris shader pack is active. |
| `mekanism.enabled` | Enable Superbia armor radiation shielding and full-set radiation healing. |
| `search.pinyin_enabled` | Enable the client pinyin search provider. |

Debug flag for Iris: `-DsuperbiaIrisFallback=force` or `-DsuperbiaIrisFallback=off` overrides detection.

## Development

- Build: `gradlew build` (or `mc_gradle build`); output `build/libs/superbia_integration-1.1.0.jar`; JUnit tests run with the build.
- The build expects the core artifact `com.superbia:superbia:3.1.0` in Maven Local and the target mod jars in `libs/`: Superbia, ProjectE, Create, AE2, GuideME, Curios, Mekanism (full jar for runs, API jar for compilation). These jars are not committed or bundled.
- `gradlew syncTargetMods` copies the target mods into the run directories. `runClient` is the full-integration client; it also has Iris/Sodium and test shader packs installed locally in `run/mods` and `run/shaderpacks` (development only). Server run tasks: `runServer`, `runServerAll`, `runServerPE`, `runServerCreate`, `runServerAe2`, `runServerCurios`.
- The built jar bundles no Superbia or target mod classes, only the add-on's own classes, Mixin config, language files, pinyin dictionary and baked Iris fallback textures.

## License

- Code: MIT (`LICENSE`).
- Pinyin dictionary: MIT, from mozillazg/pinyin-data (`THIRD_PARTY_NOTICES.md`).
- Other assets: CC BY 4.0 (`LICENSE-ASSETS`).
