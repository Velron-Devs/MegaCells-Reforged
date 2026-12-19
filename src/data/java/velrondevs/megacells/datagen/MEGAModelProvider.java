package velrondevs.megacells.datagen;

import java.util.ArrayList;
import java.util.Optional;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.client.color.item.Constant;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import appeng.api.orientation.BlockOrientation;
import appeng.api.util.AEColor;
import appeng.api.util.AEColorVariant;
import appeng.block.crafting.AbstractCraftingUnitBlock;
import appeng.block.crafting.PatternProviderBlock;
import appeng.block.networking.EnergyCellBlock;
import appeng.client.api.model.parts.StaticPartModel;
import appeng.client.item.EnergyFillLevelProperty;
import appeng.client.item.PortableCellColorTintSource;
import appeng.client.item.StorageCellStateTintSource;
import appeng.client.model.StatusIndicatorPartModel;
import appeng.client.render.AEColorItemTintSource;
import appeng.core.AppEng;
import appeng.core.definitions.ItemDefinition;
import appeng.datagen.providers.models.ModelSubProvider;
import appeng.datagen.providers.models.PartModelOutput;

import velrondevs.megacells.MEGACells;
import velrondevs.megacells.block.MEGACraftingUnitType;
import velrondevs.megacells.client.part.CellDockChassisModel;
import velrondevs.megacells.client.render.MEGACraftingCubeModel;
import velrondevs.megacells.definition.MEGABlocks;
import velrondevs.megacells.definition.MEGAItems;

/**
 * Blockstates, block models, item model definitions and AE2 part models of MEGA Cells.
 */
public class MEGAModelProvider extends ModelSubProvider {
    private static final TextureSlot SIDES = TextureSlot.create("sides");
    private static final TextureSlot SIDES_STATUS = TextureSlot.create("sidesStatus");
    private static final TextureSlot FRONT = TextureSlot.create("front");
    private static final TextureSlot BACK = TextureSlot.create("back");
    private static final TextureSlot LAYER3 = TextureSlot.create("layer3");

    private static final ModelTemplate PART_TEMPLATE = new ModelTemplate(
            Optional.of(AppEng.makeId("part/interface_base")),
            Optional.empty(),
            SIDES,
            SIDES_STATUS,
            FRONT,
            BACK,
            TextureSlot.PARTICLE);
    private static final ModelTemplate PART_ITEM_TEMPLATE = new ModelTemplate(
            Optional.of(AppEng.makeId("item/cable_interface")), Optional.empty(), SIDES, FRONT, BACK);
    private static final ModelTemplate FOUR_LAYERED_ITEM = ModelTemplates.createItem(
            "generated", TextureSlot.LAYER0, TextureSlot.LAYER1, TextureSlot.LAYER2, LAYER3);

    public MEGAModelProvider(
            BlockModelGenerators blockModels, ItemModelGenerators itemModels, PartModelOutput partModels) {
        super(blockModels, itemModels, partModels);
    }

    @Override
    protected void register() {
        basicItem(MEGAItems.SKY_STEEL_INGOT);
        basicItem(MEGAItems.SKY_BRONZE_INGOT);
        basicItem(MEGAItems.SKY_OSMIUM_INGOT);

        basicItem(MEGAItems.ACCUMULATION_PROCESSOR);
        basicItem(MEGAItems.ACCUMULATION_PROCESSOR_PRINT);
        basicItem(MEGAItems.ACCUMULATION_PROCESSOR_PRESS);

        basicItem(MEGAItems.MEGA_ITEM_CELL_HOUSING);
        basicItem(MEGAItems.MEGA_FLUID_CELL_HOUSING);
        basicItem(MEGAItems.MEGA_CHEMICAL_CELL_HOUSING);
        basicItem(MEGAItems.MEGA_MANA_CELL_HOUSING);
        basicItem(MEGAItems.MEGA_SOURCE_CELL_HOUSING);
        basicItem(MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING);
        basicItem(MEGAItems.MEGA_SOUL_CELL_HOUSING);

        basicItem(MEGAItems.CELL_COMPONENT_1M);
        basicItem(MEGAItems.CELL_COMPONENT_4M);
        basicItem(MEGAItems.CELL_COMPONENT_16M);
        basicItem(MEGAItems.CELL_COMPONENT_64M);
        basicItem(MEGAItems.CELL_COMPONENT_256M);
        basicItem(MEGAItems.BULK_CELL_COMPONENT);
        basicItem(MEGAItems.RADIOACTIVE_CELL_COMPONENT);

        basicItem(MEGAItems.GREATER_ENERGY_CARD);
        basicItem(MEGAItems.COMPRESSION_CARD);
        basicItem(MEGAItems.PORTABLE_CELL_WORKBENCH);

        for (var cell : MEGAItems.getTieredCells()) {
            if (cell.portable()) {
                portable(cell.item(), cell.keyType());
            } else {
                cell(cell.item(), cell.keyType());
            }
        }

        cell(MEGAItems.BULK_ITEM_CELL);
        cell(MEGAItems.RADIOACTIVE_CHEMICAL_CELL);

        MEGAItems.getTieredCells().forEach(this::driveCell);
        driveCell(MEGAItems.BULK_ITEM_CELL, 0);
        driveCell(MEGAItems.RADIOACTIVE_CHEMICAL_CELL, 2);

        simpleBlockAndItem(MEGABlocks.SKY_STEEL_BLOCK);
        simpleBlockAndItem(MEGABlocks.SKY_BRONZE_BLOCK);
        simpleBlockAndItem(MEGABlocks.SKY_OSMIUM_BLOCK);
        simpleBlockAndItem(MEGABlocks.MEGA_INTERFACE);
        simpleBlockAndItem(MEGABlocks.MEGA_EMC_INTERFACE);

        interfaceOrProviderPart(MEGAItems.MEGA_INTERFACE, true);
        interfaceOrProviderPart(MEGAItems.MEGA_PATTERN_PROVIDER, true);
        // The transmutation interface part is only a placeholder item (AppliedE has no release for this version).
        interfaceOrProviderPart(MEGAItems.MEGA_EMC_INTERFACE, false);

        // Parts with their own hand-written models
        itemModels.itemModelOutput.accept(
                MEGAItems.CELL_DOCK.asItem(), ItemModelUtils.plainModel(MEGACells.makeId("item/cell_dock")));
        partModels.composite(
                MEGAItems.CELL_DOCK,
                new StaticPartModel.Unbaked(MEGACells.makeId("part/cell_dock")),
                new CellDockChassisModel.Unbaked());
        itemModels.itemModelOutput.accept(
                MEGAItems.DECOMPRESSION_MODULE.asItem(),
                ItemModelUtils.plainModel(MEGACells.makeId("item/decompression_module")));
        partModels.staticModel(MEGAItems.DECOMPRESSION_MODULE, MEGACells.makeId("part/decompression_module"));

        craftingUnits();
        craftingMonitor();
        energyCell();
        patternProvider();
    }

    private void basicItem(ItemDefinition<?> item) {
        itemModels.generateFlatItem(item.asItem(), ModelTemplates.FLAT_ITEM);
    }

    // CRAFTING UNITS

    private void craftingUnits() {
        for (var type : MEGACraftingUnitType.values()) {
            if (type == MEGACraftingUnitType.MONITOR) {
                continue;
            }

            var craftingBlock = type.getDefinition();
            var name = type.getAffix();
            var unformed = ModelTemplates.CUBE_ALL.create(
                    MEGACells.makeId("block/crafting/" + name),
                    TextureMapping.cube(new Material(MEGACells.makeId("block/crafting/" + name))),
                    modelOutput);
            blockStateOutput.accept(MultiVariantGenerator.dispatch(craftingBlock.block())
                    .with(PropertyDispatch.initial(AbstractCraftingUnitBlock.FORMED)
                            .select(false, BlockModelGenerators.plainVariant(unformed))
                            .select(true, customBlockStateModel(new MEGACraftingCubeModel(type)))));
            blockModels.registerSimpleItemModel(craftingBlock.asItem(), unformed);
        }
    }

    private void craftingMonitor() {
        var unit = new Material(MEGACells.makeId("block/crafting/unit"));
        var monitor = new Material(MEGACells.makeId("block/crafting/monitor"));
        var unformed = ModelTemplates.CUBE.create(
                MEGACells.makeId("block/crafting/monitor"),
                new TextureMapping()
                        .put(TextureSlot.PARTICLE, monitor)
                        .put(TextureSlot.DOWN, unit)
                        .put(TextureSlot.UP, unit)
                        .put(TextureSlot.NORTH, monitor)
                        .put(TextureSlot.EAST, unit)
                        .put(TextureSlot.SOUTH, unit)
                        .put(TextureSlot.WEST, unit),
                modelOutput);
        blockStateOutput.accept(MultiVariantGenerator.dispatch(MEGABlocks.CRAFTING_MONITOR.block())
                .with(PropertyDispatch.initial(AbstractCraftingUnitBlock.FORMED, BlockStateProperties.FACING)
                        .generate((formed, facing) -> formed
                                ? customBlockStateModel(new MEGACraftingCubeModel(MEGACraftingUnitType.MONITOR))
                                : variant(applyOrientation(BlockModelGenerators.plainModel(unformed), facing)))));
        blockModels.registerSimpleItemModel(MEGABlocks.CRAFTING_MONITOR.asItem(), unformed);
    }

    // ENERGY CELL

    private void energyCell() {
        var block = MEGABlocks.MEGA_ENERGY_CELL.block();
        var path = MEGABlocks.MEGA_ENERGY_CELL.id().getPath();
        var dispatch = PropertyDispatch.initial(EnergyCellBlock.ENERGY_STORAGE);
        var models = new ArrayList<Identifier>();

        for (var i = 0; i < 5; i++) {
            var model = ModelTemplates.CUBE_ALL.create(
                    MEGACells.makeId("block/" + path + "_" + i),
                    TextureMapping.cube(new Material(MEGACells.makeId("block/" + path + "_" + i))),
                    modelOutput);
            models.add(model);
            dispatch.select(i, BlockModelGenerators.plainVariant(model));
        }

        blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(dispatch));

        var entries = new ArrayList<RangeSelectItemModel.Entry>();
        for (var i = 1; i < models.size(); i++) {
            // The threshold matches "greater than", so for fill-level > 0 the first non-empty texture is used
            entries.add(new RangeSelectItemModel.Entry(
                    i / (float) models.size(), ItemModelUtils.plainModel(models.get(i))));
        }
        itemModels.itemModelOutput.accept(
                MEGABlocks.MEGA_ENERGY_CELL.asItem(),
                ItemModelUtils.rangeSelect(
                        new EnergyFillLevelProperty(), ItemModelUtils.plainModel(models.getFirst()), entries));
    }

    // PATTERN PROVIDER

    private void patternProvider() {
        var def = MEGABlocks.MEGA_PATTERN_PROVIDER;
        var normal = TexturedModel.CUBE.create(def.block(), modelOutput);
        var arrow = new Material(MEGACells.makeId("block/mega_pattern_provider_alternate_arrow"));
        var oriented = ModelTemplates.CUBE_BOTTOM_TOP.create(
                MEGACells.makeId("block/mega_pattern_provider_oriented"),
                new TextureMapping()
                        .put(TextureSlot.SIDE, arrow)
                        .put(
                                TextureSlot.BOTTOM,
                                new Material(MEGACells.makeId("block/mega_pattern_provider_alternate")))
                        .put(
                                TextureSlot.TOP,
                                new Material(MEGACells.makeId("block/mega_pattern_provider_alternate_front")))
                        .put(TextureSlot.PARTICLE, arrow),
                modelOutput);
        blockStateOutput.accept(MultiVariantGenerator.dispatch(def.block())
                .with(PropertyDispatch.initial(PatternProviderBlock.PUSH_DIRECTION)
                        .generate(pushDirection -> {
                            var forward = pushDirection.getDirection();
                            if (forward == null) {
                                return BlockModelGenerators.plainVariant(normal);
                            }

                            var orientation = BlockOrientation.get(forward);
                            // + 90 because the default model is oriented UP, while block orientation assumes NORTH
                            return BlockModelGenerators.plainVariant(oriented)
                                    .with(applyRotation(orientation.getAngleX() + 90, orientation.getAngleY()));
                        })));
        blockModels.registerSimpleItemModel(def.asItem(), normal);
    }

    // CELLS

    private void cell(ItemDefinition<?> cell, String housingType) {
        var id = cell.id().getPath();
        var tierSuffix = id.substring(id.lastIndexOf('_'));

        var model = ModelTemplates.THREE_LAYERED_ITEM.create(
                cell.asItem(),
                TextureMapping.layered(
                        new Material(MEGACells.makeId("item/mega_" + housingType + "_cell_housing")),
                        new Material(AppEng.makeId("item/storage_cell_led")),
                        new Material(MEGACells.makeId("item/storage_cell_side" + tierSuffix))),
                modelOutput);
        itemModels.itemModelOutput.accept(
                cell.asItem(),
                ItemModelUtils.tintedModel(
                        model,
                        new ItemTintSource[] {new Constant(-1), new StorageCellStateTintSource(), new Constant(-1)}));
    }

    private void cell(ItemDefinition<?> cell) {
        var id = cell.id().getPath();
        var model = itemModels.generateLayeredItem(
                cell.asItem(),
                new Material(MEGACells.makeId("item/" + id)),
                new Material(AppEng.makeId("item/storage_cell_led")));
        itemModels.itemModelOutput.accept(
                cell.asItem(),
                ItemModelUtils.tintedModel(
                        model, new ItemTintSource[] {new Constant(-1), new StorageCellStateTintSource()}));
    }

    private void portable(ItemDefinition<?> portable, String housingType) {
        var id = portable.id().getPath();
        var tierSuffix = id.substring(id.lastIndexOf('_'));

        var model = FOUR_LAYERED_ITEM.create(
                portable.asItem(),
                TextureMapping.layered(
                                new Material(MEGACells.makeId("item/portable_cell_" + housingType + "_housing")),
                                new Material(AppEng.makeId("item/portable_cell_led")),
                                new Material(AppEng.makeId("item/portable_cell_screen")))
                        .put(LAYER3, new Material(MEGACells.makeId("item/portable_cell_side" + tierSuffix))),
                modelOutput);
        itemModels.itemModelOutput.accept(
                portable.asItem(),
                ItemModelUtils.tintedModel(
                        model,
                        new ItemTintSource[] {
                            new Constant(-1), new StorageCellStateTintSource(), new PortableCellColorTintSource()
                        }));
    }

    private void driveCell(MEGAItems.CellDefinition cell) {
        if (cell.portable()) {
            return;
        }

        var typeOffset =
                switch (cell.keyType()) {
                    case "item" -> 0;
                    case "fluid" -> 2;
                    case "chemical" -> 4;
                    case "mana" -> 6;
                    case "source" -> 8;
                    case "experience" -> 10;
                    case "soul" -> 12;
                    default -> throw new IllegalArgumentException();
                };

        var tierOffset = (cell.tier().index() - 6) * 2;
        var texturePrefix = "block/drive/cells/";
        driveCellModel(
                cell.tier().namePrefix() + "_" + cell.keyType() + "_cell",
                texturePrefix + "standard_cell",
                typeOffset,
                texturePrefix + "standard_cell_tiers",
                tierOffset);
    }

    private void driveCell(ItemDefinition<?> cell, int offset) {
        var texturePrefix = "block/drive/cells/";
        driveCellModel(cell.id().getPath(), texturePrefix + "misc_cell", offset, null, 0);
    }

    /**
     * Writes the model AE2 renders for a cell inside a ME Drive: a 6x2x2 element whose north/up/down faces sample the
     * given texture at the given vertical offset, plus an optional second element for the tier overlay.
     */
    private void driveCellModel(String cellId, String texture, int offset, String tierTexture, int tierOffset) {
        var textures = new JsonObject();
        textures.addProperty("cell", MEGACells.makeId(texture).toString());
        textures.addProperty("particle", MEGACells.makeId(texture).toString());
        if (tierTexture != null) {
            textures.addProperty("tier", MEGACells.makeId(tierTexture).toString());
        }

        var elements = new JsonArray();
        elements.add(driveCellElement("#cell", offset));
        if (tierTexture != null) {
            elements.add(driveCellElement("#tier", tierOffset));
        }

        var model = new JsonObject();
        model.addProperty("ambientocclusion", false);
        model.add("textures", textures);
        model.add("elements", elements);

        modelOutput.accept(MEGACells.makeId("block/drive/cells/" + cellId), () -> model);
    }

    private static JsonObject driveCellElement(String texture, int offset) {
        var element = new JsonObject();
        element.add("from", intArray(0, 0, 0));
        element.add("to", intArray(6, 2, 2));

        var faces = new JsonObject();
        faces.add("north", driveCellFace(texture, 0, offset, 6, offset + 2));
        faces.add("up", driveCellFace(texture, 6, offset, 0, offset + 2));
        faces.add("down", driveCellFace(texture, 6, offset, 0, offset + 2));
        element.add("faces", faces);
        return element;
    }

    private static JsonObject driveCellFace(String texture, int u1, int v1, int u2, int v2) {
        var face = new JsonObject();
        face.add("uv", intArray(u1, v1, u2, v2));
        face.addProperty("texture", texture);
        face.addProperty("cullface", Direction.NORTH.getSerializedName());
        return face;
    }

    private static JsonArray intArray(int... values) {
        var array = new JsonArray();
        for (var value : values) {
            array.add(value);
        }
        return array;
    }

    // INTERFACE AND PATTERN PROVIDER PARTS

    private void interfaceOrProviderPart(ItemDefinition<?> part, boolean registerPartModel) {
        var id = part.id().getPath();
        var partName = id.substring(id.indexOf('_') + 1);
        var front = new Material(MEGACells.makeId("part/" + partName));
        var back = new Material(MEGACells.makeId("part/" + partName + "_back"));
        var sides = new Material(MEGACells.makeId("part/mega_monitor_sides"));

        var partModel = PART_TEMPLATE.create(
                MEGACells.makeId("part/" + partName),
                new TextureMapping()
                        .put(SIDES, sides)
                        .put(SIDES_STATUS, new Material(MEGACells.makeId("part/mega_monitor_sides_status")))
                        .put(FRONT, front)
                        .put(BACK, back)
                        .put(TextureSlot.PARTICLE, back),
                modelOutput);
        var itemModel = PART_ITEM_TEMPLATE.create(
                MEGACells.makeId("item/" + id),
                new TextureMapping().put(SIDES, sides).put(FRONT, front).put(BACK, back),
                modelOutput);

        var color = AEColor.TRANSPARENT;
        itemModels.itemModelOutput.accept(
                part.asItem(),
                ItemModelUtils.tintedModel(
                        itemModel,
                        new ItemTintSource[] {
                            new Constant(-1),
                            new AEColorItemTintSource(color, AEColorVariant.DARK),
                            new AEColorItemTintSource(color, AEColorVariant.MEDIUM),
                            new AEColorItemTintSource(color, AEColorVariant.BRIGHT),
                            new AEColorItemTintSource(color, AEColorVariant.MEDIUM_BRIGHT)
                        }));

        if (registerPartModel) {
            partModels.composite(
                    part,
                    new StaticPartModel.Unbaked(partModel),
                    new StatusIndicatorPartModel.Unbaked(
                            AppEng.makeId("part/interface_has_channel"),
                            AppEng.makeId("part/interface_on"),
                            AppEng.makeId("part/interface_off")));
        }
    }
}
