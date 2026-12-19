# Stage 2 — Wooden Shelf migration

Based on the supplied Fabric master shelf implementation and Stage 1 Fix 1 Forge workspace.

## Included
- Forge `ShelfBlock` based on TW Core Forge `UpPlaceBlock`.
- Two-slot `ShelfBlockEntity` based on TW Core Forge `UpPlaceBlockEntity` / `Container`.
- Flower-pot insertion metadata and flower recovery on block break.
- Shelf renderer registered through Forge `EntityRenderersEvent.RegisterRenderers`.
- Deferred block, item and block-entity registration; creative tab entry.
- Fabric master blockstate/model/item model/texture, recipe, loot table and translations copied into Forge main resources.
- `ShelfContentConfig` registered through TW Core `TwConfig` (no duplicate config framework).

## Review points for the first Forge build
- Verify the Forge 1.20.1 mapped field name used by `FlowerPotBlockAccessor` (`POTTED_BY_CONTENT`).
- Verify shelf renderer appearance and facing transforms in-game.
- Verify flower-pot content survives save/reload and is dropped with the pot when the shelf is broken.
- Verify shelf support direction and placement match Fabric master.
- Shelf retrieval intentionally follows Fabric master, whose `tryFetchItem` implementation returns PASS.

## Build environment
Use the same local Forge 47.4.20 + local Decorative Food Forge 2.0.1 jar + TW Core round11 jar arrangement used for Stage 1 Fix 1 validation. No formal 47.4.16 build is claimed here.
