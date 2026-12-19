package velrondevs.megacells.datagen;

import java.util.List;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.loading.DatagenModLoader;

import appeng.datagen.providers.models.AE2ModelProvider;

import velrondevs.megacells.MEGACells;
import velrondevs.megacells.datagen.integration.DummyObjects;

@Mod(value = MEGACells.MODID, dist = Dist.CLIENT)
public class MEGADataGenerators {
    public MEGADataGenerators(IEventBus eventBus) {
        if (DatagenModLoader.isRunningDataGen()) {
            DummyObjects.init(eventBus);
            eventBus.addListener(MEGADataGenerators::onGatherData);
        }
    }

    public static void onGatherData(GatherDataEvent.Client event) {
        // Assets
        event.createProvider(MEGALanguageProvider::new);
        event.createProvider(
                output -> new AE2ModelProvider(output, MEGACells.MODID, List.of(MEGAModelProvider::new)));

        // Data
        event.createProvider(MEGARecipeProvider.Runner::new);
        event.createProvider(MEGALootProvider::new);
        event.createProvider(MEGADataMapProvider::new);
        event.createBlockAndItemTags(MEGATagProvider.Blocks::new, MEGATagProvider.Items::new);

        // Optional "classic cell colours" resource pack
        var packOutput = event.getGenerator().getPackOutput("optional_cell_colours");
        event.addProvider(new OverrideModelProvider(packOutput));
    }
}
