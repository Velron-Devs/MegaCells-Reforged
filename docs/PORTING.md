# MEGACells NeoForge 26.3 - notas de port

Parte de MEGACells-NeoForge-26.2 (cerrada: build + tests + datos + publishToMavenLocal). Lo descrito en los `docs/PORTING.md` de 26.1.2 y 26.2 sigue vigente; aqui solo el delta 26.2 -> 26.3.
Ultimo eslabon de la cadena 1.21.1 -> 26.1.2 -> 26.2 -> 26.3.

## Configuracion
- `mcversion=26.3`, `neoversion=26.3.0.100`, `neo_version_range=[26.3,26.4)`, AE2 `26.3.3-alpha`, ae2wtlib `26.3.3-beta`, testframework `26.3.0.100`.
- `mod_version=1.0.0` (tambien la que declara `neoforge.mods.toml`). mavenLocal: `velrondevs.megacells:MEGACells:1.0.0-neoforge-26.3`.
- Applied Mekanistics (fork Velron-Devs) `com.github.Velron-Devs:Modern-Applied-Mekanistics:1.0.0-neoforge-26.3` por JitPack, solo `compileOnly`; Modern Mekanism, Applied Flux y Applied Experienced siguen como stubs de compilacion con los jar de 26.1.2 (sin release 26.3). Integraciones desactivadas como en 26.1.2.
- Dos runs de datos (`clientData` -> `src/generated/client`, `serverData` -> `src/generated/server`); `src/main` usa ambas carpetas como `resources.srcDirs`. Como los dos runs emiten el mismo `data/` (registros de datapack) y la misma `.cache`, `processResources` y `sourcesJar` excluyen `.cache` y usan `DuplicatesStrategy.EXCLUDE`.
- `optional_cell_colours/pack.mcmeta`: formato de resource pack 97.
- `neoforge.mods.toml`: `logoFile` -> `iconFile`.

## Cambios de codigo (26.2 -> 26.3)
- `MEGACells`: `ModConfig.Type.COMMON` -> `ModConfig.Type.LOCAL`.
- `CellDockRenderer`: `PoseStack.mulPose(Quaternionf)` -> `PoseStack.rotate(Quaternionfc)`; AE2 26.3 vuelve a exponer `CellLedRenderer.submitLed(Vector3f, PoseStack, SubmitNodeCollector)` (en 26.2 se usaba `renderLed` via `submitCustomGeometry`).
- Datagen: recetas y loot pasan a registros de datapack, se registran en `GatherDataRegistryEntriesEvent` (`event.recipe(MEGARecipeProvider::new).lootTable(...)`). `MEGARecipeProvider` recibe `BootstrapContext<Recipe<?>>` y `BootstrapContext<Advancement>` (sin `Runner`); `MEGALootProvider` pasa a ser directamente un `BlockLootSubProvider` con `LootTableSubProvider.Context`.
- `MEGADataGenerators` ya no esta restringido a `Dist.CLIENT` (el run de servidor tambien carga el mod) y escucha tres eventos: registros, `GatherDataEvent.Client` (lang, modelos, pack de colores clasicos) y `GatherDataEvent.Server` (data maps y tags).
- Salida de datos respecto a 26.2: los advancements de receta usan `"recipes"` en lugar de `"recipe"` y los loot tables usan el formato nuevo (`condition` con `type`, `rolls` entero); assets y recetas identicos.

## Verificacion
- Comando: `JAVA_HOME="C:/Program Files/Java/jdk-25.0.5.0.3" ./gradlew.bat build runClientData runServerData publishToMavenLocal`.
- No se ha abierto Minecraft (smoke `runClient` pendiente del lider).
