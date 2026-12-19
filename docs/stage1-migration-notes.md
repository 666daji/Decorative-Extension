# Decoration Extension Forge stage 1 migration notes

Baseline: uploaded `Decoration-Extension-forge.zip` and `Decoration-Extension-fabric.zip`.
Reference: Fabric master 1.20.1-1.0.3. Target: Forge 1.20.1.

## Included in this stage

- Ported the egg carton block, eight-slot block entity, item registration, block-entity registration, loot preservation, item tooltip, basic open-state item rendering, blockstate/model/item model/texture and en_us/zh_cn localization.
- Added the EggCartonContentConfig using TW Core 1.0.4 API (`ConfigType`, `TwConfig`, `TwModManager`, `TwCoreRegisterEvent`) rather than creating a parallel configuration framework.
- Registered Decoration Extension with TW Core from Forge's mod event bus `TwCoreRegisterEvent`. This is the Forge event class in the supplied TW Core round11 source; no Fabric-only `TW_CORE_REGISTRAR` field is referenced.
- Updated the declared Decorative Food Forge dependency target to the user's stated local `1.20.1-2.0.1-forge` line and Decoration Extension mod version to `1.20.1-1.0.3-forge`.
- Added an optional local compile classpath hook for the unpublished TW Core Forge round11 candidate jar.

## Local dependency required for compile

Place the locally built TW Core Forge round11 jar at:

`libs/tw-core-forge-round11.jar`

The `build.gradle` adds it to `compileOnly` when present. TW Core itself must also be installed as a runtime mod in the Forge run profile. The published/runtime dependency is declared in `mods.toml` as `tw_core` >= 1.0.4.

The Decorative Food dependency is configured as Modrinth Maven version `1.20.1-2.0.1-forge`, based on the user's confirmation that this Forge build exists locally. If that exact Maven coordinate is not published, use the local jar route in the next iteration; the source in this stage does not rely on new Decorative Food 2.0.1 APIs directly.

## Scope deliberately deferred

- Wooden shelf: stage 2.
- Sign hanging/network/mixins: stage 3.
- Full common/client config suite and per-item render transforms: stage 3. Egg-carton content allow-list is already backed by TW Core config because the block requires it.
- CI, changelog, broader metadata/docs: stage 4.

## Hook/chair audit

The Forge baseline already contains the Forge-native HookBlock, HangingHookBlock, ChairBlock, ChairEntity and their block-entity/entity registrations/renderers. These were retained rather than replaced with Fabric classes. Their current Forge structure is compatible with the intended stage-one scope; deeper behavior/config parity is scheduled alongside the relevant TW Core config and render-config migration in stage 3.

## Validation status

This package has been source-edited and structurally checked (resource JSON parsing and ZIP contents). It has **not** been run through ForgeGradle compilation in this environment. First independent build should use JDK 17, Forge 47.4.16, Decorative Food Forge 2.0.1, and the TW Core round11 jar at the path above.
