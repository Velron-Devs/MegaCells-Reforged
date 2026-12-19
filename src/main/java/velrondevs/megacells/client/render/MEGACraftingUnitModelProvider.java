package velrondevs.megacells.client.render;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.resources.Identifier;

import appeng.client.render.crafting.AbstractCraftingUnitModelProvider;
import appeng.client.render.crafting.LightBakedModel;
import appeng.client.render.crafting.MonitorBakedModel;
import appeng.client.render.crafting.UnitBakedModel;
import appeng.core.AppEng;

import velrondevs.megacells.MEGACells;
import velrondevs.megacells.block.MEGACraftingUnitType;

public class MEGACraftingUnitModelProvider extends AbstractCraftingUnitModelProvider<MEGACraftingUnitType>
        implements ModelDebugName {
    protected static final Material RING_CORNER = texture("ring_corner");
    protected static final Material RING_SIDE_HOR = texture("ring_side_hor");
    protected static final Material RING_SIDE_VER = texture("ring_side_ver");
    protected static final Material UNIT_BASE = texture("unit_base");
    protected static final Material LIGHT_BASE = texture("light_base");
    protected static final Material ACCELERATOR_LIGHT = texture("accelerator_light");
    protected static final Material STORAGE_1M_LIGHT = texture("1m_storage_light");
    protected static final Material STORAGE_4M_LIGHT = texture("4m_storage_light");
    protected static final Material STORAGE_16M_LIGHT = texture("16m_storage_light");
    protected static final Material STORAGE_64M_LIGHT = texture("64m_storage_light");
    protected static final Material STORAGE_256M_LIGHT = texture("256m_storage_light");
    protected static final Material MONITOR_BASE = texture("monitor_base");
    protected static final Material MONITOR_LIGHT_DARK = monitorLight("dark");
    protected static final Material MONITOR_LIGHT_MEDIUM = monitorLight("medium");
    protected static final Material MONITOR_LIGHT_BRIGHT = monitorLight("bright");

    public MEGACraftingUnitModelProvider(MEGACraftingUnitType type) {
        super(type);
    }

    public Material.Baked getLightMaterial(MaterialBaker baker) {
        return switch (type) {
            case ACCELERATOR -> baker.get(ACCELERATOR_LIGHT, this);
            case STORAGE_1M -> baker.get(STORAGE_1M_LIGHT, this);
            case STORAGE_4M -> baker.get(STORAGE_4M_LIGHT, this);
            case STORAGE_16M -> baker.get(STORAGE_16M_LIGHT, this);
            case STORAGE_64M -> baker.get(STORAGE_64M_LIGHT, this);
            case STORAGE_256M -> baker.get(STORAGE_256M_LIGHT, this);
            default -> throw new IllegalArgumentException(
                    "Crafting unit type " + type + " does not use a light texture.");
        };
    }

    @Override
    public BlockStateModel bake(MaterialBaker baker) {
        var ringCorner = baker.get(RING_CORNER, this);
        var ringSideHor = baker.get(RING_SIDE_HOR, this);
        var ringSideVer = baker.get(RING_SIDE_VER, this);

        return switch (type) {
            case UNIT -> new UnitBakedModel(ringCorner, ringSideHor, ringSideVer, baker.get(UNIT_BASE, this));
            case ACCELERATOR, STORAGE_1M, STORAGE_4M, STORAGE_16M, STORAGE_64M, STORAGE_256M -> new LightBakedModel(
                    ringCorner, ringSideHor, ringSideVer, baker.get(LIGHT_BASE, this), getLightMaterial(baker));
            case MONITOR -> new MonitorBakedModel(
                    ringCorner,
                    ringSideHor,
                    ringSideVer,
                    baker.get(UNIT_BASE, this),
                    baker.get(MONITOR_BASE, this),
                    baker.get(MONITOR_LIGHT_DARK, this),
                    baker.get(MONITOR_LIGHT_MEDIUM, this),
                    baker.get(MONITOR_LIGHT_BRIGHT, this));
        };
    }

    @Override
    public String debugName() {
        return getClass().toString();
    }

    private static Material texture(String name) {
        return new Material(MEGACells.makeId("block/crafting/" + name));
    }

    private static Material monitorLight(String suffix) {
        return new Material(AppEng.makeId("block/crafting/monitor_light_" + suffix));
    }
}
