package velrondevs.megacells.datagen;

import java.util.Set;

import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import velrondevs.megacells.definition.MEGABlocks;

/**
 * Block loot of MEGA Cells: every block drops itself (unless destroyed by an explosion). In 26.3 loot tables are a
 * datapack registry, so this sub provider is registered through {@code GatherDataRegistryEntriesEvent}.
 */
public class MEGALootProvider extends BlockLootSubProvider {
    public MEGALootProvider(LootTableSubProvider.Context context) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), context);
    }

    @Override
    protected void generate() {
        for (var block : MEGABlocks.getBlocks()) {
            dropSelf(block.block());
        }
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return MEGABlocks.getBlocks().stream().map(block -> (Block) block.block())::iterator;
    }
}
