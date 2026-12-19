package velrondevs.megacells.datagen;

import java.util.concurrent.CompletableFuture;

import org.jetbrains.annotations.NotNull;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagCopyingItemTagProvider;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

import appeng.api.features.P2PTunnelAttunement;

import velrondevs.megacells.MEGACells;
import velrondevs.megacells.definition.MEGABlocks;
import velrondevs.megacells.definition.MEGAItems;
import velrondevs.megacells.definition.MEGATags;

public class MEGATagProvider {
    private static ResourceKey<Block> blockKey(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
    }

    private static ResourceKey<Item> itemKey(Item item) {
        return BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow();
    }

    public static class Blocks extends BlockTagsProvider {
        public Blocks(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries, MEGACells.MODID);
        }

        @Override
        protected void addTags(@NotNull HolderLookup.Provider provider) {
            for (var block : MEGABlocks.getBlocks()) {
                tag(BlockTags.MINEABLE_WITH_PICKAXE).add(blockKey(block.block()));
            }

            tag(MEGATags.SKY_STEEL_BLOCK).add(blockKey(MEGABlocks.SKY_STEEL_BLOCK.block()));
            tag(MEGATags.SKY_BRONZE_BLOCK).add(blockKey(MEGABlocks.SKY_BRONZE_BLOCK.block()));
            tag(MEGATags.SKY_OSMIUM_BLOCK).add(blockKey(MEGABlocks.SKY_OSMIUM_BLOCK.block()));

            tag(Tags.Blocks.STORAGE_BLOCKS)
                    .addTag(MEGATags.SKY_STEEL_BLOCK)
                    .addTag(MEGATags.SKY_BRONZE_BLOCK)
                    .addTag(MEGATags.SKY_OSMIUM_BLOCK);
        }

        @NotNull
        @Override
        public String getName() {
            return "Tags (Block)";
        }
    }

    public static class Items extends BlockTagCopyingItemTagProvider {
        public Items(
                PackOutput output,
                CompletableFuture<HolderLookup.Provider> registries,
                CompletableFuture<TagsProvider.TagLookup<Block>> blockTags) {
            super(output, registries, blockTags, MEGACells.MODID);
        }

        @Override
        protected void addTags(@NotNull HolderLookup.Provider provider) {
            copy(MEGATags.SKY_STEEL_BLOCK);
            copy(MEGATags.SKY_BRONZE_BLOCK);
            copy(MEGATags.SKY_OSMIUM_BLOCK);

            tag(MEGATags.SKY_STEEL_INGOT).add(itemKey(MEGAItems.SKY_STEEL_INGOT.asItem()));
            tag(MEGATags.SKY_BRONZE_INGOT).add(itemKey(MEGAItems.SKY_BRONZE_INGOT.asItem()));
            tag(MEGATags.SKY_OSMIUM_INGOT).add(itemKey(MEGAItems.SKY_OSMIUM_INGOT.asItem()));

            tag(P2PTunnelAttunement.getAttunementTag(P2PTunnelAttunement.ENERGY_TUNNEL))
                    .add(itemKey(MEGABlocks.MEGA_ENERGY_CELL.asItem()));

            tag(MEGATags.MEGA_INTERFACE).add(itemKey(MEGABlocks.MEGA_INTERFACE.asItem()), itemKey(MEGAItems.MEGA_INTERFACE.asItem()));
            tag(MEGATags.MEGA_PATTERN_PROVIDER)
                    .add(
                            itemKey(MEGABlocks.MEGA_PATTERN_PROVIDER.asItem()),
                            itemKey(MEGAItems.MEGA_PATTERN_PROVIDER.asItem()));

            tag(Tags.Items.INGOTS)
                    .addTag(MEGATags.SKY_STEEL_INGOT)
                    .addTag(MEGATags.SKY_BRONZE_INGOT)
                    .addTag(MEGATags.SKY_OSMIUM_INGOT);
            copy(Tags.Blocks.STORAGE_BLOCKS, Tags.Items.STORAGE_BLOCKS);
        }

        private void copy(TagKey<Block> blockTag) {
            copy(blockTag, TagKey.create(Registries.ITEM, blockTag.location()));
        }

        @NotNull
        @Override
        public String getName() {
            return "Tags (Item)";
        }
    }
}
