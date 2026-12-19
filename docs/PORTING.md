# MEGACells NeoForge 26.1.2 - notas de port

Parte de MEGACells-NeoForge-1.21.1 (puerto manual del codigo 1.21.1 de esta cadena; no se ha copiado ni comparado con ningun otro puerto).
Siguiente eslabon de la cadena: MEGACells-NeoForge-26.2.

## Configuracion
- Templates de ModDevGradle (`net.neoforged.moddev` 2.0.150, Gradle 9.1.0, JDK 25). Solo se editan dependencias y variables.
- `mcversion=26.1.2`, `neoversion=26.1.2.130`, AE2 `26.1.15-beta`, ae2wtlib `26.1.4-beta`.
- `mod_version=1.0.0` (tambien la que declara `neoforge.mods.toml`; ae2wtlib declara incompatibles las versiones de megacells <= 4.0.0-alpha).
- mavenLocal: `velrondevs.megacells:MEGACells:1.0.0-neoforge-26.1.2`.
- Run de datos: en 26.x un unico `clientData` (`GatherDataEvent.Client`) genera tambien los providers de servidor; salida en `src/generated/resources`.

## Fork de Applied Mekanistics
- `me.ramidzkh.mekae2` -> `velrondevs.appmek` (modid `appmek`). Dependencia por JitPack (`com.github.Velron-Devs:Modern-Applied-Mekanistics:1.0.0-neoforge-26.1.2`, `compileOnly` + `localRuntime`) y Modern Mekanism por JitPack (`com.github.Modern-Mods:Modern-Mekanism:10.8.6-neoforge-26.1.2`, clasificador `all`).
- Los ids de las celdas quimicas de AppMek (`appmek:chemical_storage_cell_*`) se mantienen.

## Integraciones en 26.1.2
- Activas: ae2wtlib, Applied Mekanistics (fork), Applied Flux, Applied Experienced (CurseMaven).
- Desactivadas (entradas deshabilitadas en `Addons`, con tooltip "not yet available", y sus paquetes `integration/*` excluidos del source set): Applied Botanics, Ars Energistique, AppliedE, Applied Soul, porque no existe release para 26.1.2. Los items/bloques de esos mods siguen registrados como "dummy" para no romper ids ni recetas condicionadas.

## Cambios de API de Minecraft / NeoForge / AE2
- `ResourceLocation` -> `Identifier`. Bloques e items reciben `Properties` ya con id (`DeferredRegister.registerBlock/registerItem`); items de bloque con `useBlockDescriptionPrefix()`.
- `BlockEntityType` nuevo constructor `(supplier, blocks)`; `InteractionResult` sustituye a `ItemInteractionResult`; `neighborChanged` con `Orientation`.
- Tooltips: `appendHoverText(stack, ctx, TooltipDisplay, Consumer<Component>, flag)`; `addCheckedInformation` con `Consumer<Component>`.
- NBT de partes/inventarios con `ValueInput`/`ValueOutput`.
- Capabilities: `Capabilities.Energy.ITEM` con `PoweredItemCapabilities` de AE2 y `Capabilities.Item.BLOCK` (`toResourceHandler()`) para la parte Cell Dock.
- Recetas: `recipeAccess().recipeMap().byType(...)`, `placementInfo()` y `assemble(CraftingInput.EMPTY)` en `CompressionService` y `LavaTransformLogic` (ahora sobre `ServerLevel`). Los ingredientes se leen con `Ingredient.items()`: se pierden los componentes de ingredientes personalizados (aproximacion documentada).
- GUI en modo retenido (`GuiGraphicsExtractor`): `PortableCellWorkbenchClientTooltipComponent` (`extractText`/`extractImage`) y `CompressionCutoffButton` (`extractContents`). `appeng.util.Icon`, `appeng.client.InitScreens`.
- Acciones de menu con `ClientActionKey` + `registerClientAction` con `StreamCodec` (`CompressionCutoffHost`, `PortableCellWorkbenchMenu`, `CellWorkbenchMenuMixin`).
- Los modelos de partes de AE2 pasan a JSON (`assets/megacells/ae2/parts/*.json`, generados): `cell_dock`, `decompression_module`, `cable_mega_interface`, `cable_mega_pattern_provider`. Las partes ya no registran `PartModels`; el indicador de estado sale de `AEBasePart.collectModelData`.
- Cell Dock: modelo propio de parte `megacells:cell_dock_chassis` (`CellDockChassisModel`, chasis de la celda segun `CELL_ITEM`/`SPIN` via `ModelProperty`) y `CellDockRenderer` (`PartRenderer`) para los LED. Sustituye a `FaceRotatingModel` y al mixin `BuiltInModelHooksMixin` (eliminados).
- Unidades de crafteo formadas: modelo de blockstate propio `megacells:crafting_cube` (`MEGACraftingCubeModel`, `CustomUnbakedBlockStateModel`) + `MEGACraftingUnitModelProvider` reescrito con `UnitBakedModel`/`LightBakedModel`/`MonitorBakedModel` de AE2. `MEGACraftingUnitType` pasa a `StringRepresentable` con `CODEC`.
- Modelos de items: ya no hay `ItemProperties` ni `ItemColor`; las celdas usan definiciones `assets/megacells/items/*.json` con tint sources de AE2 (`ae2:storage_cell_state`, portable color) y la celda de energia un `range_dispatch` con `ae2:energy_fill_level`.
- Mixins revisados contra las firmas de AE2/MC 26.1: `AbstractCraftingUnitBlockMixin` (`removeUpgrade` pasa a un `@Inject` en HEAD que devuelve `InteractionResult.FAIL` para la unidad MEGA; `getUpgradedBlock` con `ServerLevel`), `CellWorkbenchBlockEntityMixin`, `CraftingBlockItemMixin`, `ItemMenuHostMixin`, `ItemEntityMixin`, `CellWorkbenchScreenMixin`, `CellWorkbenchMenuMixin`.
- Los tratos de aldeano (investigador de fluix nivel 5) pasan a datapack: `data/ae2/tags/villager_trade/fluix_researcher/level_5.json` y `data/megacells/villager_trade/fluix_researcher/5/*.json`.

## Datagen (26.1)
- `MEGADataGenerators` con `GatherDataEvent.Client` y `event.createProvider(...)`.
- `MEGAModelProvider` es ahora un `ModelSubProvider` registrado en `AE2ModelProvider` (blockstates, modelos, definiciones de item y modelos de parte). Los modelos de celdas dentro del ME Drive se escriben como JSON directo (`block/drive/cells/*`).
- Recetas con `RecipeProvider.Runner` (`ResourceKey<Recipe<?>>`, `ItemStackTemplate`); loot con `dropSelf`; tags con `BlockTagsProvider`/`BlockTagCopyingItemTagProvider`.
- `OverrideModelProvider` genera el pack opcional `optional_cell_colours` (definiciones e item models con la banda de tier clasica para AE2, AppMek, AppBot, ArsEng, AppEx, AppliedSoul y AE2Things). `pack.mcmeta` del pack con `min_format`/`max_format` 84.
- Resultado: `data/` identico (en contenido) al generado en 1.21.1 salvo el formato de las recetas; assets nuevos del formato 26.1.

## Tests
- `BulkCellInventoryTest`: los tres tests que no recibian `MinecraftServer` ahora lo reciben (en 26.1 los componentes de item solo estan enlazados con el servidor efimero arrancado).

## Verificacion
- Comando: `JAVA_HOME="C:/Program Files/Java/jdk-25.0.5.0.3" ./gradlew.bat build runClientData publishToMavenLocal`.
- NO se ha abierto Minecraft: pendiente el smoke `runClient` del lider (Cell Dock, unidades de crafteo formadas, mixins y GUI solo se han validado por compilacion y datagen).

## Notas
- Sin mantener el modelo `ae2:crafting_cube` de AE2 directamente: las unidades MEGA usan su propio tipo `megacells:crafting_cube`.
- `tickers` de los `BlockEntityType` siguen en `null, null` como en 1.21.1.
