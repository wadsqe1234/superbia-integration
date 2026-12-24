# Superbia Integration

Optional NeoForge 1.21.1 add-on that wires Superbia into other mods. Superbia is required;
the ProjectE, Create, AE2 and Curios integrations are optional and only activate when the
corresponding mod is installed; the client-only Iris shader fallback activates only when
Iris has a shader pack in use. All integrations are soft dependencies: without them the
add-on loads normally and logs that the integration was skipped.

- Minecraft: 1.21.1
- NeoForge: 21.1.x (the add-on's development/test pin is 21.1.268; Curios 9.6.1 itself
  requires NeoForge 21.1.265 or newer in the same instance)
- Java: 21
- Superbia: 3.0.0+ (required)
- ProjectE: any MC 1.21.1 build (optional; tested with 1.1.0)
- Create: any MC 1.21.1 build (optional; tested with 6.0.10)
- Applied Energistics 2: any MC 1.21.1 build (optional; tested with 19.2.20; AE2 itself
  needs GuideME 21.1.22 or compatible)
- Curios: any MC 1.21.1 build (optional; tested with 9.6.1+1.21.1, which requires
  NeoForge 21.1.265 or newer)
- Iris: any MC 1.21.1 build (optional, client only; tested with Iris 1.8.14-beta.1 +
  Sodium 0.8.14-beta.3; Iris 1.8.x also requires Sodium 0.8.x)

No new items or blocks are added. The Create integration adds Engineer's Goggles
compatibility using two crafting recipes (see the Create section).

## Installation

1. Install Superbia 3.0.0 or newer.
2. Optionally install ProjectE, Create, Applied Energistics 2 and/or Curios (MC 1.21.1
   builds; tested with ProjectE 1.1.0, Create 6.0.10, AE2 19.2.20 with GuideME 21.1.22
   and Curios 9.6.1+1.21.1 on NeoForge 21.1.268).
3. Drop `superbia_integration-1.0.0.jar` into the `mods/` folder.

If a target mod is not installed its integration is skipped with a log line
(`projecte integration skipped (mod projecte not loaded)` /
`create integration skipped (mod create not loaded)` / `ae2 integration skipped (mod ae2 not loaded)` /
`curios integration skipped (mod curios not loaded)`).
Every integration other than Superbia is optional and never blocks mod loading: the
`projecte`, `create`, `ae2` and `curios` entries in the mod metadata are optional with an
unconstrained version range (`[0,)`).

**Version support.** The add-on is built for Minecraft 1.21.1 / NeoForge 21.1.x. There is
no target-mod version gate: any ProjectE or Create build running in the same 1.21.1
instance activates its integration (FML already enforces each mod's own Minecraft
 dependency). Tested with ProjectE 1.1.0, Create 6.0.10, AE2 19.2.20 (with GuideME 21.1.22)
 and Curios 9.6.1+1.21.1 (on NeoForge 21.1.268).

**Incompatibility containment.** Because there is no version gate, each integration is
written defensively:

- Superbia is the only hard dependency; target mods are only touched after
  `ModList.get().isLoaded(modid)` succeeds, and all target-mod classes live in their own
  package so a missing mod never triggers a `NoClassDefFoundError`.
- Each integration entry runs in its own `try/catch (Throwable)`. The Create goggles hook
  (the only non-API Create class used, `GogglesItem`) is a separate class in its own
  `try/catch`, and the ProjectE remap diagnostic listener is isolated the same way. A
  changed or removed target API disables only that hook and logs
  `... unavailable: ...`; the rest of the integration and the game keep working.
- ProjectE is only used through its public `moze_intel.projecte.api` mapper/event API;
  Create automation uses NeoForge's capability API plus core slot rules; machine
  interaction only relies on the vanilla `Container` interface and registry ids.
- Runtime config switches (`projecte.enabled`, `projecte.emc_values`, `create.enabled`,
  `create.automation_bridge`, `ae2.enabled`, `ae2.storage_bus_bridge`, `curios.enabled`,
  `iris.baked_fallback`)
  act as emergency kill-switches.
- Detected target mod versions are logged at startup
  (`projecte detected (version ...)` / `create detected (version ...)` / `ae2 detected (version ...)` /
  `curios detected (version ...)`).

## Features (1.0.0)

### ProjectE

**EMC values follow ProjectE's own calculation.** When ProjectE is installed, the add-on
teaches ProjectE how to read Superbia's systems instead of shipping invented numbers:

- **Precision Matter Crafting Table recipes** (`superbia:pride_crafting_table`): the add-on registers
  a ProjectE recipe type mapper, so every item crafted there (materials, machines, tools,
  armor, the smithing template, ...) gets EMC calculated from its ingredients by ProjectE's
  normal recipe mapping. Tag ingredients use the cheapest matching item; recipes that
  duplicate an item (such as the smithing template copy recipe) are resolved by ProjectE's
  graph rules.
- **Origin Analyst cores**: registered as conversions — `N` units of the matching vanilla
  material (the nine entries of the machine's conversion table) plus 1 tiny artificial black
  hole → 1 core. `N` comes from Superbia's `pride_origin_analyst.items_per_core` config
  (default 640), read at mapping time, and the black hole value itself comes from the
  Compressor config below. Example (ProjectE 1.1.0 vanilla values, default config):
  `pride_copper_core` = 640 × 128 + 6,400 = 88,320; `pride_diamond_core` =
  640 × 8,192 + 6,400 = 5,249,280.
- **Vanilla recipes** (ingot ↔ nugget ↔ block, `smithing_transform` for the
  `artificial_bedrock_*` gear, `pride_terminal`) are mapped by ProjectE's built-in recipe
  mappers as usual.

Machine outputs with **no fixed material recipe** are priced by rule:

| Item (`superbia:` prefix) | EMC | Rule |
|---|---|---|
| `tiny_artificial_blackhole` | current `pride_matter_compressor.items_per_output` config value (default 6,400) | The Compressor accepts arbitrary items, so a player feeds the cheapest item (EMC 1); EMC equals the number of items the current config requires per output. |
| `artificial_dark_matter` | 2,048 (fixed reference value) | The Artificial Dark Matter output of the Dark Matter Laboratory is time-based and can be accelerated by the Time Watch, so it is deliberately kept low. Fixed at 2,048 (the default gold ingot EMC); it does not follow ProjectE's gold ingot value. |

Derived examples (ProjectE 1.1.0, default Superbia config, at the time of writing):
`artificial_bedrock` = 656 (40 deepslate + 9 obsidian), `galaxy_in_jar` = 1,153,413,
`unstable_superbia_ingot` = 61,693,342, `superbia_ingot` = 1,001,555,298, `superbia_sword` =
16,039,309,186. Values follow ProjectE's vanilla EMC table and Superbia's config, so they
may differ across ProjectE versions or config changes. The smithing template copy recipe
lets ProjectE resolve the template to 1,914 (its graph rule), and the ingot is rounded by
ProjectE from the 1/9 nugget relation.

- No learning lock is applied: Superbia items with an EMC value can be learned in the
  transmutation table like any other item.
- No EMC storage item is added by this release.

**EMC remap diagnostics.** After every EMC remap a diagnostic line is logged. ProjectE
triggers the remap on datapack sync, so on a dedicated server it appears after `/reload`
or when the first player joins (not before any player has connected):

```
[superbia_integration] projecte EMC remapped: artificial_bedrock=656 tiny_artificial_blackhole=6400 artificial_dark_matter=2048 pride_diamond_core=5249280 ... superbia_ingot=1001555298 ...
```

**Time Watch.** ProjectE's Time Watch is allowed to accelerate Superbia machines; no
blacklist tags are shipped.

### Create

**Machine automation bridge.** While Create is installed, the add-on exposes the NeoForge
`ItemHandler` block capability (`Capabilities.ItemHandler.BLOCK`) for three Superbia
machine block entities, so Create funnels, chutes and mechanical arms can move items in
and out. Vanilla hopper behavior is unchanged.

| Block entity (`superbia:` prefix) | Insert | Extract | Notes |
|---|---|---|---|
| `dark_matter_lab` | slot 0 | slot 1 | Slot 0 is the catalyst slot and accepts only 1 artificial black hole. |
| `pride_matter_compressor` | slot 0 | slot 1 | Slot 0 is a swallowing input: inserted items are consumed immediately and count toward progress. |
| `pride_origin_analyst` | slots 0, 1 | slot 2 | Slot 0 accepts the 9 valid materials (same material while a craft is in progress), slot 1 accepts 1 artificial black hole. |

- All sides expose the same handler (no per-face differentiation in this version).
- Insertion respects the machine's own slot rules; output slots never accept items.
- The **Nether Pressure Core** multi-block is already automatable without the add-on:
  Superbia itself exposes the `ItemHandler` on `superbia:nether_pressure_core` and on every
  `superbia:nether_pressure_shell` block (proxying to the controller), and exposes the lava
  tank as a `FluidHandler` on both. Create funnels, chutes, mechanical arms and fluid pipes
  therefore work with it as-is. (The separate `superbia:nether_pressure_port` block is not
  placed by the current forming code, so the add-on does not register anything for it.)

**Engineer's Goggles compatibility.**

- Wearing `superbia:superbia_helmet` counts as wearing Create's Engineer's Goggles, so the
  usual goggle information overlay works automatically.
- `superbia:artificial_bedrock_helmet` + `create:goggles` in a crafting table (shapeless)
  installs the goggles into the helmet. A helmet with goggles installed counts as wearing
  Engineer's Goggles and shows a golden tooltip line with the goggles' official name
  (taken from Create's own `item.create.goggles` translation, e.g. "Engineer's Goggles" /
  "工程师护目镜"; no local translation is provided).
- Placing a helmet with goggles installed alone in a crafting table takes the goggles out:
  the result is the plain helmet and the goggles item is returned to the crafting grid.
- The two recipes are `superbia_integration:create/goggles_install` and
  `superbia_integration:create/goggles_extract`, both custom crafting-table recipes
  (custom serializers). Installing copies the input helmet stack and adds the
  `superbia_integration:goggles_installed` component (an already installed helmet is not
  accepted again); extracting copies the input helmet stack and removes only that
  component and returns the Engineer's Goggles item as a crafting remainder. In both
  directions enchantments, durability, custom names and other helmet components are
  preserved. Both recipes are gated by the add-on's
  `superbia_integration:integration_supported` data-pack condition, which passes only when
  Create is installed, so they do not exist without Create.
- Setting `create.enabled=false` disables the goggles wearing predicate and the tooltip;
  the recipes are data-pack content and are not controlled by the config (recipes are
  unaffected).
- No Create items, blocks or ponders are added by this release.

### Applied Energistics 2 (Storage Bus direct access)

When AE2 is installed, the add-on registers AE2's `ME_STORAGE` capability
(`AECapabilities.ME_STORAGE`) on Superbia's Black Hole Interface block entity
(`superbia:artificial_blackhole_interface`). The core stays free of any AE2 dependency; the
capability lives in the add-on's `com.superbia.integration.ae2` package.

- Place an AE2 Storage Bus against a Black Hole Interface that is bound to a storage
  channel. The bus sees the **whole bound channel directly** as external storage: all stored
  item types with their exact `long` amounts, not only the interface's 27-slot buffer.
- Direct bidirectional read/write: inserting through the AE2 network credits the channel
  ledger, extracting debits it. The interface's insert/extract mode, item/tag filter,
  auto-pickup and 27-slot buffer transfer limit only apply to its conventional ItemHandler
  path and do not restrict the AE2 direct path. AE2's own Storage Bus access restriction,
  fuzzy/filter/inverter/void cards and priority work as usual.
- Access is inherited from the binding player (`boundBy`): when the interface is unbound,
  the channel is deleted, or that player can no longer access the channel, the bus sees an
  empty storage and transfers return zero. As with any AE2 storage bus, players who can
  access the AE2 network can use the channel through it.
- Only item keys are exposed (no fluids or other key types). Artificial Black Hole Drives
  cannot be stored (core rule, also guarded by the add-on). `SIMULATE` operations never
  change the ledger.
- The available-stacks snapshot is cached per channel/actor and refreshed when the
  interface binding or the channel ledger revision changes; external changes (terminal,
  other interfaces) become visible on the next AE2 refresh. Successful inserts/extracts
  update the snapshot incrementally.
- Config switches: `ae2.enabled` and `ae2.storage_bus_bridge` (default `true`). When disabled
  the capability provider returns no storage.

### Curios (portable reader as an accessory)

When Curios is installed, the add-on makes Superbia's Portable Black Hole Information Reader
(`superbia:artificial_blackhole_mobile_reader`) equippable as a Curio in **any slot** and
keeps the storage hotkey working while it is equipped:

- At common setup the add-on registers the portable reader item with Curios and the mod
  ships the item tag `curios:curio` (`data/curios/tags/item/curio.json`). Curios' slot
  validator accepts that tag for every slot type (`ring`, `head`, `necklace`, `back`,
  `body`, `bracelet`, `hands`, `belt`, `charm`, `curio`, ...).
- Equip it by placing it in a Curios slot. Right-click use is left to the core item, so
  right-clicking the reader still opens its storage view/channel list; Curios is configured
  not to auto-equip it from use.
- While equipped, the core hotkey (`key.superbia.access_storage`, default `B`) opens the
  reader through the core's `PortableReaderApi` extension point: the add-on registers a
  `PortableReaderSource` backed by the player's equipped Curios inventory. A bound, valid
  channel opens directly; an unbound or invalidated reader opens the channel list/binding
  flow.
- Binding and unbinding from the terminal UI are written back into the equipped Curios
  stack through its `ICurioItemHandler` stack handler, so the channel UUID/name components
  persist and synchronise. If the reader is unequipped or replaced while the menu is open,
  the handle becomes invalid and the action fails safely like an invalid inventory slot.
- Without Curios installed the item behaves exactly as before (ordinary item + right-click
  or hotkey from the player inventory).
- Config switch: `curios.enabled` (default `true`). When `false`, the Curio capability and
  the reader source are not registered.
- Note: Curios 9.6.1 itself does not assign slot counts to players; the player must have
  Curios slots from their Curios configuration or another slot-providing mod/datapack. The
  local development Test world contains a dev-only datapack granting one of each standard
  slot for testing; it is not shipped in the mod jar.

### Iris shader fallback (accepted art-session delivery)

When Iris is loaded and a shader pack is active, Superbia's custom shader effects cannot
be drawn by the pack. The client-only integration in `com.superbia.integration.client`
(`IrisCompat` API-v0 reflection, 250 ms state cache) cancels only the affected custom
draws through 7 client Mixins and renders baked fallbacks instead; with Iris absent, no
pack active, or `iris.baked_fallback=false`, the core native shader path runs unchanged.
JVM debug overrides: `-DsuperbiaIrisFallback=force` / `=off`. Config default is `true`.

- **Annihilation Bomb**: `IrisNukeRenderer` reads core `BLASTS` (read-only reflection) and
  draws the same cloud layers/timeline with the baked 8-frame smoke/glow flipbooks
  (`entityTranslucent` smoke, `entityTranslucentEmissive` glow), including accretion disk,
  twin pillars, vortex cap, ground stardust ring and shockwaves.
- **Dark Matter Energy Shield**: `IrisShieldRenderer` reads core `STATES` and draws the
  same 24×36 ellipsoid with the baked 8-phase shield flipbook through non-emissive
  `entityTranslucent` (avoids MakeUp-UltraFast bloom blowing it to white); scale stays 1.0
  and only strength fades. Your own shield remains hidden in first person (press F5 to
  switch to third person). The earlier vertex-coloured rim shell was intentionally dropped because
  its low-poly alpha gradient fogged the lattice under MakeUp.
- **Wings**: `IrisWingMixin` draws the new baked `wings_fallback.png` on the core wing
  model using the core's fade state; same flight/passenger conditions and fade timing.
- **Cosmic items**: `IrisItemOverlayMixin` + `IrisCosmicItemRenderer` draw the old 2.1.5
  star-blue animation overlays on all 15 cosmic item models (12 texture sequences:
  8 tool/material sequences at 48 frames × 50 ms, 4 armor icon sequences at 16 frames ×
  200 ms), visible in GUI/hotbar, first/third-person hand, dropped and displayed items.
- **Full-set star veil & first-person arms**: `IrisStarVeilMixin` overlays the 16-frame
  256×256 legacy star veil on the full player model; `IrisFirstPersonArmMixin` overlays
  the first-person right/left arm and sleeve while a full set is worn.
- **Armor star cells**: `IrisArmorStarMixin` draws the baked outer/inner star-cell
  overlays (`cosmic/armor/star_cells_outer.png`, `star_cells_inner.png`) on the core armor
  model for the full set.
- **Assets**: 34 PNGs under `assets/superbia_integration/textures/iris_fallback/`
  (nuke ×2, shield flipbook, wings, armor cells ×2, legacy armor frames ×16, legacy item
  sequences ×12). The unreferenced `fx_white.png` and `shield_surface_static.png` were
  deleted after acceptance to reduce the jar size (no runtime references existed).
  The handoff's older mentions of `cosmic/item_overlays/*`, `starveil_player_64.png` and
  `assets/minecraft/atlases/blocks.json` are stale — the accepted implementation uses the
  legacy sequences above and needs no atlas changes.
- **Guide entries**: the Intro category now also includes `integration_ae2` (order 4) and
  `integration_iris` (order 5), registered via `GuideApi` with en_us/zh_cn simplified title/text only.
- **Acceptance (2026-12-24)**: built clean; JUnit 11/11; in-world probe under Iris
  1.8.14-beta.1 + Sodium 0.8.14-beta.3 with both ComplementaryReimagined_r5.10.1 and
  MakeUp-UltraFast-9.6b verified shield, wings, cosmic item icons, full armor/star veil,
  first-person arm star layer, nuke smoke/glow cloud; no Mixin/GL/runtime errors. MakeUp's
  nuke cloud is still very bright/pastel (bloom), noted as a visual caveat rather than a
  functional failure. Evidence: `C:\SD\DSH\plans\iris-acceptance-evidence\makeup_*.png`.

### Pinyin search (storage terminals)

Client-side only. The add-on registers a search provider with Superbia's storage search
extension point (`com.superbia.api.storage.StorageSearchApi`, provider id
`superbia_integration:pinyin`, priority 100). It is fully self-contained: a bundled Han
character pinyin table plus a pure-JDK matcher, no JeCharacters dependency.

- Matches full pinyin (`tieding`), initials (`td`), partial/substring input (`eding`),
  cross-syllable substrings and mixed Chinese+Latin names (`铁锭 Ingot`); spaces,
  punctuation and letter case are ignored and tone marks are stripped.
- Polyphonic characters match every reading from the table (for example 长 / 重 / 行 / 乐).
  `nv`/`lv` and `nu`/`lu` style spellings for `ü` are both accepted.
- Matching is a substring search over the concatenation of per-character alternatives
  (full readings and their first-letter initials) and folded Latin/digit runs, evaluated
  with a KMP automaton over a set of reachable states; alternative readings therefore do
  not cause combinatorial explosion. Per-name token lists are cached.
- The core's built-in search (localized name / item id substring) is unchanged; providers
  are OR-ed. Names without Han characters return no match from this provider.
- Guide book search is not covered in this release.
- Config switch: `search.pinyin_enabled` (default `true`), read on every match call.
- Dictionary: `assets/superbia_integration/pinyin/mandarin.tsv` (26,713 characters,
  246,095 bytes), generated from mozillazg/pinyin-data `pinyin.txt` (MIT). The license
  notice is in `THIRD_PARTY_NOTICES.md` and next to the resource.

### Guide book entries

The add-on adds one entry per installed integration under the "intro" category of
Superbia's guide book:

| Entry id | Shown when |
|---|---|
| `integration_projecte` (ProjectE Integration / 等价交换（ProjectE）联动) | `projecte` is installed |
| `integration_create` (Create Integration / 机械动力（Create）联动) | `create` is installed |

Entries are registered through Superbia's public `GuideApi` during mod initialization; the
core merges registered entries after every data-pack reload and syncs the combined table
to clients itself. Without the target mod the entry is not registered. Titles and texts live in
`assets/superbia_integration/lang/en_us.json` and `zh_cn.json`.

## Configuration

Common config: `config/superbia_integration-common.toml`.

| Key | Type | Default | Effect |
|---|---|---|---|
| `projecte.enabled` | boolean | `true` | Master switch for runtime ProjectE hooks (EMC values and remap diagnostics). When `false`, the EMC mapper writes nothing and the remap diagnostic line is skipped. |
| `projecte.emc_values` | boolean | `true` | Whether the add-on contributes its Superbia EMC mappings (machine conversions, the two machine-only output rules and the pride crafting table recipe mapping). |
| `create.enabled` | boolean | `true` | Master switch for runtime Create hooks. When `false`, the machine capability provider returns no handler (Create logistics cannot interact), and the goggles wearing predicate and tooltip are disabled. |
| `create.automation_bridge` | boolean | `true` | Whether the machine `ItemHandler` capability is exposed to automation. |
| `ae2.enabled` | boolean | `true` | Master switch for runtime AE2 hooks. When `false` the AE2 storage-bus capability provider returns no storage. |
| `ae2.storage_bus_bridge` | boolean | `true` | Expose the bound channel of a Black Hole Interface as an AE2 `ME_STORAGE` target for direct bidirectional read/write access. Read at capability lookup; a restart is needed after changing it. |
| `curios.enabled` | boolean | `true` | Make the Portable Black Hole Information Reader an equippable Curio (any slot) and a hotkey reader source while equipped. Read during common setup; restart after changing it. |
| `iris.baked_fallback` | boolean | `true` | Use baked fallback rendering for Superbia's custom shader effects while an Iris shader pack is active (client only). Ignored when shaders are off; JVM flags `-DsuperbiaIrisFallback=force|off` override detection for debugging. |
| `search.pinyin_enabled` | boolean | `true` | Client-side pinyin search provider for Superbia storage terminals; read on every match. When `false` it returns no matches and the built-in search is unaffected. |

Configuration only controls Java-side runtime hooks. It is read at runtime (mapper,
events, capability providers), never during registration. Data-pack files (the two
goggles recipes) are not affected by the switches.

## Development build

Superbia's core publishes its API packages (`com.superbia.api`, `com.superbia.api.storage`,
API_VERSION 1) as `com.superbia:superbia:3.0.0` in the local Maven repository. The add-on
development build uses NeoForge 21.1.268 so Curios 9.6.1 can run in dev; the core itself
still builds on 21.1.249 and both target 1.21.1/NeoForge 21.1.x. Publish the core API once from the
core repository (`gradlew publishToMavenLocal`). The add-on compiles against it with
`compileOnly "com.superbia:superbia:3.0.0"` (resolved via `mavenLocal()`) and uses the
release jar from `libs/` for development runtime.

The following mod jars are used from `libs/` (not committed, never packaged into the add-on jar):

- `libs/superbia-3.0.0.jar` (the core `build/libs` jar, which contains `com.superbia.api`)
- `libs/ProjectE-1.21.1-PE1.1.0.jar`
- `libs/create-1.21.1-6.0.10.jar`
- `libs/appliedenergistics2-19.2.20.jar` (AE2; compile-time only for the add-on, also
  supplied to the development runs that include AE2)
- `libs/guideme-21.1.22.jar` (runtime dependency of AE2, only needed in development runs
  that include AE2; the add-on does not compile against it)
- `libs/curios-neoforge-9.6.1-1.21.1.jar` (Curios; compile-time only for the add-on, also
  supplied to the development runs that include Curios)
- The local `run/mods` directory additionally contains Iris 1.8.14-beta.1 and Sodium
  0.8.14-beta.3 installed for the art acceptance runs (development-only; not in `libs/`
  and not bundled in the add-on jar). `run/shaderpacks` holds MakeUp-UltraFast-9.6b and
  ComplementaryReimagined_r5.10.1; shader selection lives in `run/config/iris.properties`.

Then run `gradlew.bat build` (Windows) or `./gradlew build`. Output jar:
`build/libs/superbia_integration-1.0.0.jar`.

Gradle tasks:

- `build`: compiles, runs tests and builds the mod jar. The jar contains no ProjectE,
  Create, AE2, GuideME, Curios, Iris, Sodium or Superbia classes and no nested jars. (The
  only data file in the `curios` namespace is the `curios:curio` item tag entry for the
  portable reader; the client Mixin config, 7 Mixins and 34 iris_fallback PNGs are included.)
- `syncTargetMods`: copies the ProjectE / Create / AE2 / GuideME / Curios jars from `libs/` into the scenario
  `mods/` directories.
- `runClient` / `runClientAll`: Superbia + this mod + ProjectE + Create + AE2 + GuideME + Curios after
  `syncTargetMods` (`run/`, `run-all/`). The default dev client (`runClient`) is a full-integration client; its
  `Test` world includes the local dev-only Curios slot datapack (not part of the mod).
  The local `run/` client also has Iris+Sodium from the art acceptance runs; `run/config/iris.properties`
  is set to ComplementaryReimagined_r5.10.1 with shaders enabled.
- `runServer`: Superbia + this mod only (`run-server/`) — used for the missing-target-mod
  soft-dependency check (`run-server/mods` stays empty).
- `runServerAll`: Superbia + this mod + ProjectE + Create + AE2 + GuideME + Curios (`run-server-all/`).
- `runServerPE`: Superbia + this mod + ProjectE (`run-server-pe/`).
- `runServerCreate`: Superbia + this mod + Create (`run-server-create/`).
- `runServerAe2`: Superbia + this mod + AE2 + GuideME (`run-server-ae2/`), for AE2-only checks.
- `runServerCurios`: Superbia + this mod + Curios (`run-server-curios/`), for Curios-only checks.

Run `gradlew.bat syncTargetMods` before the scenario runs. The server run tasks expect
`eula=true` in the matching `run-server*/eula.txt`.

## Future extensions

The 1.0.0 release adds no new items or blocks. It adds EMC mappings, EMC remap
diagnostics, the machine `ItemHandler` automation bridge, Engineer's Goggles compatibility
using two crafting recipes, two guide entries, client-side pinyin search for storage
terminals, direct AE2 Storage Bus access to Black Hole Interface channels, and Curios
accessory support for the portable reader with hotkey opening. New
integration content (items, blocks, recipes, world transmutations, etc.) must be discussed
with and approved by the author first.

Adding a new target mod integration:

1. Create a subpackage `com.superbia.integration.<modid>` with an entry class exposing
   `public static void init(IEventBus modBus)` (no target-mod types in the signature).
2. Add a config section (`<modid>.enabled` plus sub-switches) to `IntegrationConfig`;
   read values only at runtime.
3. Add the target mod as an `optional` dependency in `src/main/resources/META-INF/neoforge.mods.toml`
   and its version range in `gradle.properties`.
4. In `Integrations`, gate the entry point with `ModList.get().isLoaded("<modid>")` and
   call it inside its own `try/catch (Throwable)` so failures stay isolated.
5. Keep shared classes (`Integrations`, `IntegrationConfig`, `common/*`) free of any
   target mod type references; keep target-mod classes inside their own subpackage.

Adding content to an existing integration requires author approval first, then:
register items/blocks only when the target mod is present (gated from the integration's
entry point), add data files under `data/superbia_integration/` with a
`neoforge:mod_loaded` condition where applicable, and add assets under
`assets/superbia_integration/`.

## License

- Source code: MIT (see `LICENSE`).
- Bundled pinyin dictionary (`assets/superbia_integration/pinyin/mandarin.tsv`): generated
  from mozillazg/pinyin-data (MIT); see `THIRD_PARTY_NOTICES.md`.
- Other art and assets: CC BY 4.0 (see `LICENSE-ASSETS`).
