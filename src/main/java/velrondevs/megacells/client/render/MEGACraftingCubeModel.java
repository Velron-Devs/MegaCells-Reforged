package velrondevs.megacells.client.render;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import velrondevs.megacells.MEGACells;
import velrondevs.megacells.block.MEGACraftingUnitType;

/**
 * Unbaked blockstate model for the formed MEGA crafting units. Counterpart of AE2's {@code ae2:crafting_cube} model
 * type, using {@link MEGACraftingUnitType} instead of AE2's own unit types.
 */
public record MEGACraftingCubeModel(MEGACraftingUnitType type) implements CustomUnbakedBlockStateModel {
    public static final Identifier ID = MEGACells.makeId("crafting_cube");
    public static final MapCodec<MEGACraftingCubeModel> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(MEGACraftingUnitType.CODEC.fieldOf("unit_type").forGetter(MEGACraftingCubeModel::type))
            .apply(instance, MEGACraftingCubeModel::new));

    @Override
    public BlockStateModel bake(ModelBaker baker) {
        return new MEGACraftingUnitModelProvider(type).bake(baker.materials());
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {}

    @Override
    public MapCodec<MEGACraftingCubeModel> codec() {
        return MAP_CODEC;
    }
}
