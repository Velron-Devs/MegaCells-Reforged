package velrondevs.megacells.datagen;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import velrondevs.megacells.definition.MEGABlocks;

public class MEGALootProvider extends LootTableProvider {
    public MEGALootProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Set.of(), List.of(new SubProviderEntry(BlockLoot::new, LootContextParamSets.BLOCK)), registries);
    }

    private static class BlockLoot extends BlockLootSubProvider {
        protected BlockLoot(HolderLookup.Provider registries) {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
        }

        @Override
        protected void generate() {
            // Every MEGA Cells block drops itself (unless destroyed by an explosion)
            for (var block : MEGABlocks.getBlocks()) {
                dropSelf(block.block());
            }
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return MEGABlocks.getBlocks().stream().map(block -> (Block) block.block())::iterator;
        }
    }
}
