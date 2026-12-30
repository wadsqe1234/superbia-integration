# Superbia Integration

Optional NeoForge 1.21.1 add-on that integrates Superbia with other mods. Superbia is the only required dependency; every integration is optional and inactive when its mod is absent.

## Requirements

- Minecraft 1.21.1, NeoForge 21.1.x, Java 21
- Superbia 3.1.0+ (tested with 3.1.1)
- Optional: ProjectE 1.1.0, Create 6.0.10, Applied Energistics 2 19.2.20 (with GuideME 21.1.22), Curios 9.6.1+1.21.1, Mekanism 10.7.20.86, Farmer's Delight 1.3.4
- Optional client rendering: Iris 1.8.14-beta.1 + Sodium 0.8.14-beta.3

Install Superbia and any optional mods you want, then put `superbia_integration-1.1.1.jar` into `mods/`. Missing optional mods are skipped with a log line.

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

### Farmer's Delight
- Adds the **Blade of Reality Collapse** (现实坍缩之刃, ID `superbia_integration:superbia_knife`), crafted on the core's **Precision Matter Crafting Table** (9x9, recipe id `superbia_integration:farmersdelight/superbia_knife`): a diagonal band of three Ingots of Taixu Origin and three Unstable Superbia Ingots (`SU` / `SU` / `SU` shifted one column left per row), one Artificial Bedrock directly below the band's left end and one Pride Origin Core at the lower-left. The recipe uses the core's `superbia:pride_crafting_table` type, so JEI and the guide book show its trimmed, centred pattern exactly like core recipes. Its 16x16 silhouette follows Farmer's Delight's netherite knife, recolored in Superbia cold steel; the pommel pixel is a 12-frame animated gem matching the core Superbia sword's pommel colors and timing. Its name is displayed in red, followed by the grey italic description 「它并不能切碎现实，但可以切肉。」 ("It cannot slice reality, but it can slice meat.").
- Adds the **Artificial Bedrock Knife** (人造基岩刀, ID `superbia_integration:artificial_bedrock_knife`), the artificial bedrock series entry for Farmer's Delight knives: smith the core's Artificial Bedrock Smithing Template + a Farmer's Delight Diamond Knife + Artificial Bedrock (`minecraft:smithing_transform`, recipe `superbia_integration:artificial_bedrock_knife_smithing`). It uses the core `ModTiers.ARTIFICIAL_BEDROCK` tier — the same 4683 durability (3x diamond), enchantment value 20, netherite-level mining and artificial-bedrock repair as the other artificial bedrock tools — with `Rarity.RARE`, fire resistance and the same grey italic description "Durable, reliable." (耐用，可靠。). Attack damage 8.5 (modifier 4.5 + Tiers.DIAMOND attack damage bonus 3.0 + player base 1), attack speed 2.0 (-2.0 modifier). Tagged `superbia:harden`: as a dropped item it is immune to fire, lava, cactus and explosions, but still despawns on the vanilla timer. It is a plain Farmer's Delight knife (knife tags, FD's ordinary +1 loot, no instant-break, no extra strike), and both knives appear in Farmer's Delight's creative tab with the Artificial Bedrock Knife listed before the Blade of Reality Collapse.
- Uses Farmer's Delight's `KnifeItem` behavior and knife tags: cutting board recipes, pumpkin carving, cake slicing, straw harvesting, knife enchantments and Farmer's Delight's knife-specific mob loot rules. Like the core Superbia tools, it instantly breaks blocks in `#farmersdelight:mineable/knife` (destroy speed 4096 and always counted as the correct tool). It is added to Farmer's Delight's creative tab.
- Tagged `superbia:immortal` and `superbia:anti_disarm` (as optional entries in the core tag files, loaded whenever the item exists): the blade gets the core's immortal-item protection, cannot be disarmed, and is locked in place by FixedMode while FixedMode is enabled.
- Knife mob loot keeps Farmer's Delight's original `scavenging_*` rules untouched, so the blade still receives FD's ordinary +1 drops (same targets, fire state and pig chance as any FD knife). In addition, when FD's original drop for the blade actually generated, the add-on adds 9 more of the same item with the same target/fire conditions (pig chance is not rolled again), for 10 in total; when FD's roll fails, nothing is added (0). Ordinary Farmer's Delight knives are unaffected (still +1). No Farmer's Delight files are overridden.
- Base attack attributes match Farmer's Delight's netherite knife (4.5 attack-damage modifier / 5.5 total damage, -2.0 attack-speed modifier / 2.0 attacks per second). The vanilla numeric attack-damage tooltip line is replaced by a rainbow-cycling "Massive Attack Damage" (大量 攻击伤害) line styled like the core Superbia sword's tooltip. The blade can be enchanted directly at an enchanting table with enchantability 30 (isEnchantable is not overridden), while the enchantment glint is disabled (isFoil returns false).
- The extra strike is a plain damage hit, not the core ForceKill chain: inside `hurtEnemy` (which vanilla only calls after the target's own `hurt` for the normal attack returned `true`), a player attacker deals one `Float.MAX_VALUE` hit from `superbia_integration:reality_collapse`. That damage type is tagged `bypasses_armor` (armor neither reduces it nor loses durability) and `bypasses_cooldown` (so it can land in the same tick as the confirmed base hit). Blocked hits (shield), invulnerable/dead targets, cancelled damage and misses never reach `hurtEnemy`, so they deal no extra damage; normal death handling (totems, death events) still applies. The knife is fire resistant and has infinite durability (`Unbreakable`).
- The blade uses the core cosmic starfield shader render layer masked to the blade; under an active Iris shader pack it falls back to the core Superbia sword's 48-frame baked star layer clipped to the same blade mask. The fallback renders from either face, so it stays visible in first person, third person and the dropped item.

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

- Build: `gradlew build` (or `mc_gradle build`); output `build/libs/superbia_integration-1.1.1.jar`; JUnit tests run with the build.
- The build expects the core jar `libs/superbia-3.1.1.jar` and the target mod jars in `libs/`: ProjectE, Create, AE2, GuideME, Curios, Mekanism (full jar for runs, API jar for compilation), Farmer's Delight. These jars are not committed or bundled.
- `gradlew syncTargetMods` copies the target mods into the run directories. `runClient` is the full-integration client; it also has Iris/Sodium and test shader packs installed locally in `run/mods` and `run/shaderpacks` (development only). Server run tasks: `runServer`, `runServerAll`, `runServerPE`, `runServerCreate`, `runServerAe2`, `runServerCurios`.
- The development client also installs JEI 19.76.1.481 and KubeJS 2101.7.2-build.382 as `runtimeOnly` dependencies (matching the core project's test environment); they are not bundled or required at runtime.
- The built jar bundles no Superbia or target mod classes, only the add-on's own classes, Mixin config, language files, pinyin dictionary and baked Iris fallback textures.

## License

- Code: MIT (`LICENSE`).
- Pinyin dictionary: MIT, from mozillazg/pinyin-data (`THIRD_PARTY_NOTICES.md`).
- Other assets: CC BY 4.0 (`LICENSE-ASSETS`).
