package velrondevs.megacells.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;

import net.minecraft.client.color.item.Constant;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

import appeng.client.item.StorageCellStateTintSource;
import appeng.core.AppEng;

import velrondevs.megacells.integration.Addons;

/**
 * Generates the "Classic Cell Colours" resource pack: item definitions and models of the storage cells of AE2 and its
 * addons that go back to the old look (housing, LED, and a coloured tier band).
 */
public class OverrideModelProvider implements DataProvider {
    private static final List<String> TIERS = List.of("1k", "4k", "16k", "64k", "256k");

    private final PackOutput output;

    public OverrideModelProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        var futures = new ArrayList<CompletableFuture<?>>();

        cells(cache, futures, "item", null);
        cells(cache, futures, "fluid", null);

        cells(cache, futures, "chemical", Addons.APPMEK);
        cells(cache, futures, "mana", Addons.APPBOT);
        cells(cache, futures, "source", Addons.ARSENG);
        cells(cache, futures, "experience", Addons.APPEX);
        cells(cache, futures, "soul", Addons.APPLIEDSOUL);

        var diskHousing = Identifier.fromNamespaceAndPath("ae2things", "item/disk_housing");
        for (var tier : TIERS) {
            cell(cache, futures, Identifier.fromNamespaceAndPath("ae2things", "disk_drive_" + tier), diskHousing, tier);
        }

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private void cells(CachedOutput cache, List<CompletableFuture<?>> futures, String keyType, Addons addon) {
        var namespace = addon == null ? AppEng.MOD_ID : addon.getModId();

        for (var tier : TIERS) {
            var cell = Identifier.fromNamespaceAndPath(namespace, keyType + "_storage_cell_" + tier);
            var housing = Identifier.fromNamespaceAndPath(namespace, "item/" + keyType + "_cell_housing");
            cell(cache, futures, cell, housing, tier);
        }
    }

    private void cell(
            CachedOutput cache, List<CompletableFuture<?>> futures, Identifier item, Identifier housing, String tier) {
        var modelId = item.withPrefix("item/");

        var textures = new JsonObject();
        textures.addProperty("layer0", housing.toString());
        textures.addProperty("layer1", AppEng.makeId("item/storage_cell_led").toString());
        textures.addProperty("layer2", AppEng.makeId("item/storage_cell_side_" + tier).toString());
        var model = new JsonObject();
        model.addProperty("parent", "minecraft:item/generated");
        model.add("textures", textures);
        futures.add(DataProvider.saveStable(
                cache, model, output.getOutputFolder().resolve("assets/" + modelId.getNamespace() + "/models/" + modelId.getPath() + ".json")));

        var definition = new ClientItem(
                ItemModelUtils.tintedModel(
                        modelId,
                        new ItemTintSource[] {new Constant(-1), new StorageCellStateTintSource(), new Constant(-1)}),
                ClientItem.Properties.DEFAULT);
        JsonElement json = ClientItem.CODEC
                .encodeStart(JsonOps.INSTANCE, definition)
                .getOrThrow(message -> new IllegalStateException("Could not encode item definition of " + item + ": " + message));
        futures.add(DataProvider.saveStable(
                cache, json, output.getOutputFolder().resolve("assets/" + item.getNamespace() + "/items/" + item.getPath() + ".json")));
    }

    @Override
    public String getName() {
        return "Item Models (Classic Cell Colours)";
    }
}
