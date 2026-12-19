# Stage 4 — Forge 工程与发布收尾 / parity audit

## 工程与发布

- Added `.github/workflows/build.yml`: PR/push build on Ubuntu with JDK 17; version-tag (`v*`) or manual workflow dispatch publishes to Modrinth, CurseForge, and GitHub Releases.
- Build command is `./gradlew --no-daemon build`; ForgeGradle's `jar` finalizer runs `reobfJar`. The workflow uploads JAR artifacts but excludes `-sources.jar` from game-mod publishing.
- The current `mod_version` remains `1.20.1-1.0.3-forge`; archive base name remains `tw-decoration-extension`, yielding `tw-decoration-extension-1.20.1-1.0.3-forge.jar`.
- Added Forge-specific changelog, project/source/issue links, `.gitattributes`, and license inclusion in the packaged JAR.
- `mods.toml` now requires Decorative Food Forge `1.20.1-2.0.1-forge+` and TW Core Forge `1.20.1-1.0.5-forge+`. Jade remains a runtime integration dependency for its tooltip plugin; it is not declared as a hard `mods.toml` dependency.
- During local integration, `libs/tw-core-forge-round11.jar` is preferred. A clean checkout falls back to `maven.modrinth:tw-core:1.20.1-1.0.5-forge`; that artifact must be published before GitHub Actions can build from a clean checkout. Until then, supply the local jar to local builds; CI requires the published artifact (or a future CI artifact-download step).

## Registry parity audit (source-level)

The Fabric and Forge `ModBlocks` registration identifiers were compared directly: **32 / 32 identifiers match**. This includes `egg_carton` and `wooden_shelf`; no missing block identifiers were found.

The Fabric and Forge `ModBlockEntityTypes` registries each define **5 block entity types**: hanging hook, picnic basket, hook, egg carton, and shelf. During this audit the Forge shelf block-entity registry key was aligned from `wooden_shelf` to Fabric's `shelf`; the block and item registry identifier remains `wooden_shelf`.

Forge source contains all six common content config classes (`EggCarton`, `Hook`, `HangingHook`, `PicnicBasket`, `Shelf`, `SignHanging`) plus `ContentItems` and `ModConfigs`. Client source contains the four render config classes (egg carton, hook, hanging hook, sign hanging), `ClientConfigs`, `RenderTransform`, and `RenderTransforms`.

The sign-hanging implementation includes `SignHanging`, `SignHangingEntry`, `SignHangingHandler`, `SignHangingS2CPacket`, `ModNetwork`, and both sign block-entity mixins. The Mixin config includes the server sync mixin and client renderer mixin in their respective lists.

## Validation status

This audit is a source/metadata comparison against the supplied Fabric ZIP and the accepted Stage 3B Forge tree. It is **not** a substitute for the user's clean Forge build or an in-game dedicated-server/client test. The workflow's first tag/manual publish run should be treated as the release dry run; ensure `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN` repository secrets are configured.

## Maintainer release procedure

1. Update `mod_version` and add a matching topmost `CHANGELOG.md` section.
2. Confirm Decorative Food Forge and TW Core Forge versions in `gradle.properties` / `mods.toml`.
3. Run `./gradlew --no-daemon clean build` with JDK 17.
4. Push a version tag `v<mod_version>` (for example `v1.20.1-1.0.3-forge`) or dispatch the workflow manually.
5. Verify the GitHub Release and Modrinth/CurseForge files point to the reobfuscated main JAR, not the sources JAR.
