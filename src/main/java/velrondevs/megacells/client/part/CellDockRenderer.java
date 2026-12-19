package velrondevs.megacells.client.part;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.item.Items;
import org.joml.Vector3f;

import appeng.api.orientation.BlockOrientation;
import appeng.block.orientation.SpinMapping;
import appeng.client.api.renderer.parts.PartDynamicRenderState;
import appeng.client.api.renderer.parts.PartRenderer;
import appeng.client.render.AERenderTypes;
import appeng.client.renderer.blockentity.CellLedRenderer;
import appeng.client.renderer.blockentity.ChestOrDriveRenderState;

import velrondevs.megacells.item.part.CellDockPart;

/**
 * Renders the status LEDs of the ME Cell Dock. The cell chassis itself is a regular part model, see
 * {@link CellDockChassisModel}.
 */
public class CellDockRenderer implements PartRenderer<CellDockPart, CellDockRenderer.State> {
    @Override
    public State createState() {
        return new State();
    }

    @Override
    public Class<State> stateClass() {
        return State.class;
    }

    @Override
    public void extract(CellDockPart part, State state, float partialTicks) {
        var side = part.getSide();
        var spin = part.getSpin() & 3;

        state.side = side;
        state.chassisOrientation = BlockOrientation.get(SpinMapping.getUpFromSpin(side, spin), side);
        state.dockOrientation = BlockOrientation.get(side, spin);
        state.cell.extract(state.dockOrientation, part, partialTicks);
        state.hasCell = part.getClientCell() != Items.AIR;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector nodes, CameraRenderState cameraState) {
        var color = state.cell.cellColors[0];

        if (!state.hasCell || color == null) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(state.chassisOrientation.getQuaternion());
        poseStack.translate(-3F / 16, 5F / 16, -4F / 16);
        submitLed(color, poseStack, nodes);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(state.dockOrientation.getQuaternion());
        poseStack.translate(-8F / 16, -3F / 16, -8F / 16);
        submitLed(color, poseStack, nodes);
        poseStack.popPose();
    }

    private static void submitLed(Vector3f color, PoseStack poseStack, SubmitNodeCollector nodes) {
        nodes.submitCustomGeometry(
                poseStack,
                AERenderTypes.STORAGE_CELL_LEDS,
                (pose, buffer) -> CellLedRenderer.renderLed(color, buffer, pose));
    }

    public static class State extends PartDynamicRenderState {
        private final ChestOrDriveRenderState cell = new ChestOrDriveRenderState();
        private BlockOrientation chassisOrientation = BlockOrientation.NORTH_UP;
        private BlockOrientation dockOrientation = BlockOrientation.NORTH_UP;
        private boolean hasCell;
    }
}
