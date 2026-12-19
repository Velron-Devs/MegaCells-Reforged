package velrondevs.megacells.client.render;

import com.mojang.math.Transformation;

import net.minecraft.client.renderer.block.dispatch.ModelState;

/**
 * A {@link ModelState} that just applies a transformation, without UV lock.
 */
public record OrientedModelState(Transformation transformation) implements ModelState {}
