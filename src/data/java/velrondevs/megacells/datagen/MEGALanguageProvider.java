package velrondevs.megacells.datagen;

import org.jetbrains.annotations.NotNull;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

import velrondevs.megacells.MEGACells;
import velrondevs.megacells.definition.MEGABlocks;
import velrondevs.megacells.definition.MEGAItems;
import velrondevs.megacells.definition.MEGATranslations;

public class MEGALanguageProvider extends LanguageProvider {
    public MEGALanguageProvider(PackOutput output) {
        super(output, MEGACells.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        for (var item : MEGAItems.getItems()) {
            add(item.asItem(), item.getEnglishName());
        }

        for (var block : MEGABlocks.getBlocks()) {
            add(block.block(), block.getEnglishName());
        }

        for (var translation : MEGATranslations.values()) {
            add(translation.getTranslationKey(), translation.getEnglishText());
        }
    }

    @NotNull
    @Override
    public String getName() {
        return "Language";
    }
}
