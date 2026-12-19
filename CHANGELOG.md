# Changelog

## [0.1.1] - 2026-12-13

### Added
- Material-level `shiny` switch: shiny ores use a highlight overlay; shiny ingots layer a separate highlight over the standard ingot instead of replacing it.
- All grayscale templates are generated from vanilla textures, with no third-party assets bundled.
- Custom metal blocks and ores are explicitly listed in the mod creative tab.
- Optimized metadata allocation to O(1) conflict checks and avoided redundant config writes on unchanged loads.
- Removed build-only OreDictionary name arrays from retained state; split item color handlers so ore stone layers stay uncolored.
- Removed the unused `enableOreGeneration` setting and added a `shiny` titanium example to the default config.
- Split storage block textures: normal metals use a vanilla iron-block-derived grayscale, shiny metals keep the former gold/diamond-block-derived texture.

## [0.1.0] - 2026-12-08

### Added
- JSON-driven material groups for ingots, nuggets, storage blocks and ores.
- One item ID for ingot/nugget variants and one block ID for block/ore variants, distinguished by metadata.
- One color per material, applied to all of its forms.
- Deterministic OreDictionary names derived from form names (`ingotCopper`, `oreCopper`, ...).
- JSON-controlled crafting and smelting recipes.
- Frozen metadata allocation via `meta-map.json`.
- Forge-standard registration without tile entities, ticks, entities or background threads.
- Grayscale item and block templates derived from vanilla iron/gold ingots, gold nugget, gold block and diamond block textures.
- Hardened configuration validation: duplicate forms, malformed colors and out-of-range values fail fast.
- Precomputed translation keys and safe creative-tab icon fallback; no per-frame string concatenation on item lookup.
- Fixed a startup freeze caused by a full-range integer blockstate property; only configured metadata values are now enumerated.
- Ore overlay derived from vanilla iron/coal/redstone/gold/diamond ore textures; vanilla stone remains the base layer.
- Fixed missing item/block models by registering variants in preInit, adding ItemBlock models and blockstates definitions, and using vanilla item transforms.
- Decoupled block metadata (0-15 slots) from item damage; more than 16 block variants now fail fast with a clear message.
- Increased grayscale template contrast to better separate outlines, midtones and highlights.
