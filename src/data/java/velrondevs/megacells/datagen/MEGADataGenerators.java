package velrondevs.megacells.datagen;

import java.util.List;

import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.neoforge.data.loading.DatagenModLoader;

import appeng.datagen.providers.models.AE2ModelProvider;

import velrondevs.megacells.MEGACells;
import velrondevs.megacells.datagen.integration.DummyObjects;

@Mod(MEGACells.MODID)
public class MEGADataGenerators {
    public MEGADataGenerators(IEventBus eventBus) {
        if (DatagenModLoader.isRunningDataGen()) {
            DummyObjects.init(eventBus);
            eventBus.addListener(MEGADataGenerators::onGatherRegistryEntries);
            eventBus.addListener(MEGADataGenerators::onGatherClientData);
            eventBus.addListener(MEGADataGenerators::onGatherServerData);
        }
    }

    /** In 26.3 recipes and loot tables are datapack registries: they are bootstrapped instead of using providers. */
    public static void onGatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        event.recipe(MEGARecipeProvider::new)
                .lootTable(new LootTableProvider.SubProviderEntry(MEGALootProvider::new, LootContextParamSets.BLOCK));
    }

    public static void onGatherClientData(GatherDataEvent.Client event) {
        event.createProvider(MEGALanguageProvider::new);
        event.createProvider(
                output -> new AE2ModelProvider(output, MEGACells.MODID, List.of(MEGAModelProvider::new)));

        // Optional "classic cell colours" resource pack
        var packOutput = event.getGenerator().getPackOutput("optional_cell_colours");
        event.addProvider(new OverrideModelProvider(packOutput));
    }

    public static void onGatherServerData(GatherDataEvent.Server event) {
        event.createProvider(MEGADataMapProvider::new);
        event.createBlockAndItemTags(MEGATagProvider.Blocks::new, MEGATagProvider.Items::new);
    }
}
