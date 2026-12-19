package velrondevs.megacells.client.part;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;

import org.joml.Vector3f;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.model.ComposedModelState;
import net.neoforged.neoforge.model.data.ModelData;

import appeng.api.client.StorageCellModels;
import appeng.api.orientation.BlockOrientation;
import appeng.block.orientation.SpinMapping;
import appeng.client.api.model.parts.PartModel;
import appeng.client.model.FacingModelState;

import velrondevs.megacells.MEGACells;
import velrondevs.megacells.client.render.OrientedModelState;
import velrondevs.megacells.item.part.CellDockPart;

/**
 * Part model that displays the cell chassis inside the ME Cell Dock. Chassis models are pre-baked for each of the four
 * spins of the dock, so that no dynamic geometry is needed.
 */
public class CellDockChassisModel implements PartModel {
    private final Material.Baked particle;
    private final Map<Item, BlockStateModelPart[]> cellModels;
    private final BlockStateModelPart[] defaultModels;

    private CellDockChassisModel(
            Material.Baked particle, Map<Item, BlockStateModelPart[]> cellModels, BlockStateModelPart[] defaultModels) {
        this.particle = particle;
        this.cellModels = cellModels;
        this.defaultModels = defaultModels;
    }

    @Override
    public void collectParts(
            BlockAndTintGetter level,
            BlockPos pos,
            ModelData partModelData,
            RandomSource random,
            List<BlockStateModelPart> parts) {
        var cell = partModelData.get(CellDockPart.CELL_ITEM);

        if (cell == null || cell == Items.AIR) {
            return;
        }

        var spin = partModelData.get(CellDockPart.SPIN);
        var spinIndex = spin != null ? spin & 3 : 0;
        var models = cellModels.getOrDefault(cell, defaultModels);
        parts.add(models[spinIndex]);
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    public record Unbaked() implements PartModel.Unbaked {
        public static final Identifier ID = MEGACells.makeId("cell_dock_chassis");
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        // Offset of the cell chassis in the dock, in block coordinates before rotating
        private static final Transformation OFFSET =
                new Transformation(new Vector3f(5F / 16, 13F / 16, 4F / 16), null, null, null);

        @Override
        public MapCodec<? extends PartModel.Unbaked> codec() {
            return MAP_CODEC;
        }

        @Override
        public PartModel bake(ModelBaker baker, ModelState modelState) {
            var side = findSide(modelState);
            var cellModels = new IdentityHashMap<Item, BlockStateModelPart[]>();

            for (var entry : StorageCellModels.models().entrySet()) {
                cellModels.put(entry.getKey(), bakeSpins(baker, side, entry.getValue()));
            }

            var defaults = bakeSpins(baker, side, StorageCellModels.getDefaultModel());
            return new CellDockChassisModel(defaults[0].particleMaterial(), cellModels, defaults);
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(StorageCellModels.getDefaultModel());
            StorageCellModels.models().values().forEach(resolver::markDependency);
        }

        private static Direction findSide(ModelState modelState) {
            for (var side : Direction.values()) {
                if (FacingModelState.fromFacing(side) == modelState) {
                    return side;
                }
            }

            return Direction.NORTH;
        }

        private static BlockStateModelPart[] bakeSpins(ModelBaker baker, Direction side, Identifier model) {
            var result = new BlockStateModelPart[4];

            for (int spin = 0; spin < 4; spin++) {
                var front = SpinMapping.getUpFromSpin(side, spin);
                var orientation = BlockOrientation.get(front, side);
                var state = new ComposedModelState(new OrientedModelState(orientation.getTransformation()), OFFSET);
                result[spin] = SimpleModelWrapper.bake(baker, model, state);
            }

            return result;
        }
    }
}
