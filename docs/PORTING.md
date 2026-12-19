# MEGACells NeoForge 26.2 - notas de port

Parte de MEGACells-NeoForge-26.1.2 (cerrada: build + tests + datos + publishToMavenLocal). Todo lo descrito en `docs/PORTING.md` de 26.1.2 (fork de Applied Mekanistics, integraciones desactivadas, API de 26.1, partes JSON, modelo `megacells:crafting_cube`, datagen sobre `AE2ModelProvider`) sigue vigente; aqui solo el delta 26.1.2 -> 26.2.
Siguiente eslabon de la cadena: MEGACells-NeoForge-26.3.

## Configuracion
- `mcversion=26.2`, `neoversion=26.2.0.88`, `neo_version_range=[26.2,26.3)`, AE2 `26.2.1-alpha`, ae2wtlib `26.2.0-beta`, testframework `26.2.0.88`.
- `mod_version=1.0.0` (tambien la que declara `neoforge.mods.toml`). mavenLocal: `velrondevs.megacells:MEGACells:1.0.0-neoforge-26.2`.
- Applied Mekanistics (fork Velron-Devs) `com.github.Velron-Devs:Modern-Applied-Mekanistics:1.0.0-neoforge-26.2` por JitPack, solo `compileOnly`. Modern Mekanism no tiene build 26.2: se compila contra la API de 26.1.2 (`10.8.6-neoforge-26.1.2`, JitPack) y no hay runtime de Mekanism en este eslabon.
- Applied Flux y Applied Experienced no tienen release 26.2: se compilan como stubs `compileOnly` con los jar de 26.1.2 (CurseMaven) y se quitan sus `localRuntime`. Las integraciones desactivadas de 26.1.2 (AppBot, ArsEng, AppliedE, AppliedSoul) siguen igual y AppBot ya no tiene dependencia.
- `optional_cell_colours/pack.mcmeta`: formato de resource pack 88.

## Cambios de codigo (26.1.2 -> 26.2)
- `CellDockRenderer`: AE2 26.2 sustituye `CellLedRenderer.submitLed` por `CellLedRenderer.renderLed(Vector3f, VertexConsumer, PoseStack.Pose)`; los LED se envian con `nodes.submitCustomGeometry(poseStack, AERenderTypes.STORAGE_CELL_LEDS, ...)`.
- Datagen: `IntrinsicHolderTagsProvider` ya no existe, `tag(...)` trabaja con `ResourceKey` (`MEGATagProvider` usa `BuiltInRegistries.*.getResourceKey(...)`).
- `Items.WHITE_WOOL` -> `Items.WOOL.white()` (`MEGADataMapProvider`).
- Salida de datagen: los loot tables ya no llevan `bonus_rolls` y las recetas ya no llevan `category`; el resto de `src/generated/resources` es identico al de 26.1.2.

## Verificacion
- Comando: `JAVA_HOME="C:/Program Files/Java/jdk-25.0.5.0.3" ./gradlew.bat build runClientData publishToMavenLocal`.
- No se ha abierto Minecraft (smoke `runClient` pendiente del lider; en 26.2 no hay runtime de AppMek/AppFlux/AppEx en las pruebas de este mod).
