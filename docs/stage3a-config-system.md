# Stage 3A — TW Core common content configuration

This stage ports the six Fabric master common content config types to the Forge 1.20.1 Mojmap API and registers them through the Forge `TwCoreRegisterEvent` path already used by the Stage 1 candidate.

## Included config types

- `SignHangingContentConfig` (`SignHanging`)
- `EggCartonContentConfig` (`EggCartonContent`)
- `HookContentConfig` (`HookContent`)
- `HangingHookContentConfig` (`HangingHookContent`)
- `PicnicBasketContentConfig` (`PicnicBasketContent`)
- `ShelfContentConfig` (`ShelfContent`)

Minecraft API types are ported to Forge Mojmap: `Identifier` → `ResourceLocation`, `Registries` → `BuiltInRegistries`. Config registration uses the TW Core Forge round11 `TwConfig`, `ConfigType`, and `ConfigInfluencer` API; no Fabric registrar or Fabric event is referenced.

## Behavior wired in this stage

- Egg carton allow-list: retained from Stage 1.
- Shelf allow-list and flower-pot toggle: retained from Stage 2.
- Hook allow-list: reads `ModConfigs.hookContent()` rather than a hard-coded set.
- Hanging hook allow-list and two-block-space behavior: reads `ModConfigs.hangingHookContent()` rather than a Fabric tag placeholder / hard-coded set.
- Picnic basket item count limits: reads `ModConfigs.picnicBasketContent()`; additional basket display models are registered from the same config entries.

## Influencer payloads

- Egg carton / Hook / Hanging Hook / Shelf: `List<ResourceLocation>`.
- Picnic basket: `Map<String, Integer>` where keys are item IDs and values are maximum counts.
- Hanging Hook entries supplied by influencers default `two_block_space` to `false`.
- Shelf flower pots default to allowed.

Invalid picnic-basket resource-location strings and incompatible influencer payload types are ignored as in Fabric master.

## Deliberately not included

Client render configs (`ClientConfigs`, `RenderConfig`, `RenderTransform`, `RenderTransforms`) and sign-hanging runtime/network/mixins are Stage 3B. This stage adds the common `SignHangingContentConfig` type so the sign system can consume it in the next batch.

## Validation status

Source-level migration and reference checks were performed. This ZIP has not been built in a real Forge environment in this session. Please run the independent-copy build with the same dev-jar dependency setup used for Stage 2. Verify that TW Core common config loading has completed before the client `ModelEvent.RegisterAdditional` callback reads picnic-basket config.
