# Changelog

All notable changes to Superbia Integration are documented in this file.

## [1.0.0] - Unreleased

### Added

- ProjectE integration (optional soft dependency, ProjectE 1.1.0+):
  - EMC values are derived by ProjectE's own calculation instead of being fixed: a
    `@RecipeTypeMapper` teaches ProjectE the `superbia:pride_crafting_table` recipe type,
    so items crafted there (materials, machines, tools, armor, the smithing template) get
    EMC from their ingredients via ProjectE's recipe mapping (tags use the cheapest match;
    duplicate/circular recipes follow ProjectE's graph rules). Origin Analyst cores are
    registered as conversions: `N` matching vanilla materials (from Superbia's
    `origin_analyst.items_per_core` config, default 640) + 1 tiny artificial black hole
    -> 1 core.
  - Machine-only outputs: `tiny_artificial_blackhole` is priced at Superbia's current
    `pride_matter_compressor.items_per_output` config value (default 6400, the cost of the
    cheapest EMC-1 input), and `artificial_dark_matter` uses a fixed reference value of
    2048 (deliberately low: the Dark Matter Lab is time-based and Time Watch acceleration
    is allowed). Both the core conversion count and the black hole value are read from
    Superbia's config at mapping time, so EMC follows non-default config values instead of
    hard-coded defaults.
  - EMC remap diagnostics: a log line reporting the resolved EMC values after every EMC
    remap (triggered by datapack sync: `/reload` or the first player joining).
  - Config switches `projecte.enabled` and `projecte.emc_values`.
- Create integration (optional soft dependency, tested with Create 6.0.10):
  - Machine automation bridge: exposes the NeoForge `ItemHandler` block capability for
    `superbia:dark_matter_lab`, `superbia:pride_matter_compressor` and
    `superbia:pride_origin_analyst`, respecting each machine's slot rules (including the
    compressing machine's consume-on-insert input slot).
    The Nether Pressure Cooker multi-block already exposes its inventory (core + shell
    blocks) and lava tank (fluid handler) through Superbia itself, so Create logistics and
    pipes automate it without add-on changes.
  - Config switches `create.enabled` and `create.automation_bridge`.
- Engineer's Goggles compatibility (Create):
  - Wearing `superbia:superbia_helmet` automatically counts as wearing Create's Engineer's
    Goggles.
  - `superbia:artificial_bedrock_helmet` + `create:goggles` (shapeless crafting) installs
    the goggles into the helmet (stored as the `superbia_integration:goggles_installed`
    component); the helmet then counts as goggles and shows a golden tooltip line using
    Create's official Engineer's Goggles item name. Placing the installed helmet alone in
    a crafting table returns the plain helmet and the goggles item. Both directions are
    custom crafting recipes that copy the input helmet stack, so enchantments, durability,
    custom names and other components are preserved (and a helmet that already has the
    goggles installed cannot be installed again).
  - New data-pack condition `superbia_integration:integration_supported` (passes only when
    the named target integration is installed) gates the two recipes.
- Guide book integration entries: one entry per installed target mod under the "intro"
  category (`integration_projecte`, `integration_create`), inserted into the server-side
  guide map on datapack sync before Superbia sends its guide payload (entries are absent
  when the target mod is not installed). English and Chinese titles/texts included.
- Pinyin search for Superbia storage terminals (client-side): registers a provider through
  the core `StorageSearchApi` (`superbia_integration:pinyin`, priority 100). Bundled
  26,713-character tone-less pinyin table plus a pure-JDK subtitle-style matcher covering
  full pinyin, initials, substring input, cross-syllable matches, mixed Chinese+Latin
  names and polyphonic characters; no JeCharacters dependency. New config switch
  `search.pinyin_enabled` (default true). Guide book search is not covered.
- Bundled pinyin dictionary generated from mozillazg/pinyin-data (MIT); attribution in
  `THIRD_PARTY_NOTICES.md` and next to the resource.
- AE2 19.2.20 integration (optional soft dependency): registers `AECapabilities.ME_STORAGE`
  on Superbia's `superbia:artificial_blackhole_interface` block entity so an AE2 Storage
  Bus facing a bound Black Hole Interface reads and writes the whole bound channel ledger
  directly (all item types, exact `long` amounts, bidirectional) instead of only the
  27-slot buffer. The interface's insert/extract mode, filters, auto-pickup and buffer
  transfer limits do not restrict the AE2 path; AE2 Storage Bus access/fuzzy/filter/void
  settings and priority still apply. Access is inherited from the binding player
  (`boundBy`); unbound/revoked/deleted channels appear empty and reject transfers.
  Available stacks are cached per channel/actor/revision and refreshed incrementally after
  own transfers; only item keys are exposed and Artificial Black Hole Drives are rejected.
  New config switches `ae2.enabled` and `ae2.storage_bus_bridge` (default true).
- Curios 9.6.1 integration (optional soft dependency): while Curios is installed, the
  Portable Black Hole Information Reader (`superbia:artificial_blackhole_mobile_reader`)
  becomes an equippable curio valid in any slot (registered Curio item behaviour plus the
  `curios:curio` item tag; Curios auto-equip on use is disabled so right-click keeps
  opening storage). While equipped, the core storage hotkey (`key.superbia.access_storage`,
  default `B`) opens the reader through the core `PortableReaderApi` extension point: the
  add-on registers a `PortableReaderSource` backed by the player's equipped Curios
  inventory and writes binding/unbinding changes back into the equipped stack. Without
  Curios present the item is unchanged. New config switch `curios.enabled` (default true).
  Development build now pins NeoForge 21.1.268 (Curios 9.6.1 requires 21.1.265+).
- Iris shader fallback (accepted art-session delivery, optional client-only soft
  dependency, tested with Iris 1.8.14-beta.1 + Sodium 0.8.14-beta.3 on NeoForge 21.1.268):
  when Iris has a shader pack active, 7 client Mixins cancel the affected core custom
  draws and the add-on renders baked fallbacks (`com.superbia.integration.client`):
  `IrisNukeRenderer` (8-frame smoke/glow flipbooks, same cloud layers/timeline),
  `IrisShieldRenderer` (baked 8-phase shield surface via non-emissive `entityTranslucent`,
  fixed scale 1.0, no MakeUp white blowout), `IrisCosmicItemRenderer` (legacy 2.1.5
  star-blue animation overlays for all 15 cosmic item models), legacy 16-frame full-set
  star veil and first-person arm/sleeve overlays, baked armor star cells, and the new baked
  `wings_fallback.png` wing layer. Detection uses Iris API v0 reflection with a 250 ms
  cache; config `iris.baked_fallback` (default true); JVM debug flags
  `-DsuperbiaIrisFallback=force|off`. No Iris/shader pack leaves the core native path
  untouched. 34 art PNGs ship under `textures/iris_fallback/`; optional `iris` client
  dependency and `superbia_integration.mixins.json` added.
- Guide entries: Intro category now includes `integration_ae2` (AE2 Storage Bus direct
  channel access, order 4) and `integration_iris` (Iris baked fallback rendering, order 5)
  with simplified title/text in en_us and zh_cn (no tips); `Integrations` also reports iris detection and
  accepts `iris` in `isIntegrationSupported`.
- Dead-code cleanup: removed the unused fresnel rim branch/parameters and constant pulse
  from `IrisShieldRenderer`, unreferenced `WHITE_TEX`/`WHITE_TYPE` from `IrisFallbackTypes`,
  the dead `Iris.isShaderPackInUse` reflection fallback, unused renderer `stack` parameter,
  and unused imports in `IrisItemOverlayMixin`, `IrisWingMixin`, `PinyinMatcher`.
- Asset cleanup: deleted unreferenced `iris_fallback/fx_white.png` and
  `iris_fallback/shield_surface_static.png`; the jar shrinks from 9,014,163 to
  8,555,123 bytes (~459 KB saved). All remaining 34 iris_fallback PNGs are referenced
  by the renderers (legacy sequences are loaded by loop/pattern).
- Shared infrastructure: mod detection with per-integration failure isolation, common
  config (`config/superbia_integration-common.toml`), and `[superbia_integration]`
  log messages.
- Optional target mods never block loading: the `projecte` / `create` / `ae2` / `curios` metadata entries are
  unconstrained optional dependencies (`versionRange="[0,)"`) and missing mods skip their
  integration. There is no target-mod version gate: any ProjectE, Create, AE2 or Curios build running
  in the same Minecraft 1.21.1 instance activates the integration (tested with ProjectE
  1.1.0, Create 6.0.10, AE2 19.2.20 with GuideME 21.1.22 and Curios 9.6.1+1.21.1 on NeoForge
  21.1.268); each integration/hook is isolated so a changed or removed
  target API disables only that hook and logs the failure.
- License files: MIT for code (`LICENSE`) and CC BY 4.0 for art/assets (`LICENSE-ASSETS`).
