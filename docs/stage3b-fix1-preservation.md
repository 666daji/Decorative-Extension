# Stage 3B Fix 1 — Stage 3A preservation audit

This package is based directly on the accepted Stage 3A tree (`Decoration-Extension-forge-stage3a-config-system.zip`).

## Preserved verbatim from Stage 3A

- `config/ContentItems.java`
- `config/HookContentConfig.java`
- `config/HangingHookContentConfig.java`
- `config/PicnicBasketContentConfig.java`
- all six content config types and the complete `ModConfigs.registerAll()` registration/accessor set
- Stage 3A config-aware implementations of `HookBlock`, `HangingHookBlock`, `PicnicBasketBlock`, `PicnicBasketBlockEntity`, and `ModModelLoader`
- `ShelfBlock` with `shelfBox(...)` and `canBeReplaced()` fixes
- `docs/stage3a-config-system.md`

## Stage 3B additions

- client render config models and transform codecs
- sign hanging data, interaction handler, packet and SimpleChannel
- client packet handler
- sign block entity persistence and renderer mixins
- mixin config entries for the two sign mixins
- renderer transform calls in Hook, HangingHook and EggCarton renderers

## Merge corrections

- `DFoodExpand` keeps Stage 3A's `ModConfigs.registerAll()` and adds the client config event listener plus sign/network initialization.
- `HangingHookBlockEntityRenderer` explicitly imports `ClientConfigs` and `RenderTransforms`.
- `ModModelLoader` is deliberately retained from Stage 3A; the Stage 3B candidate's replacement used a stale hard-coded item map and would have undone Stage 3A's config-driven basket model loading.

This is a source merge candidate only. It has not yet been compiled against the user's local Forge/TW Core/Decorative Food dev-jar environment.
