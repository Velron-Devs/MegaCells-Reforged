package velrondevs.megacells.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;

import appeng.client.api.AEKeyRendering;
import appeng.items.storage.StorageCellTooltipComponent;

import velrondevs.megacells.definition.MEGATranslations;
import velrondevs.megacells.item.cell.PortableCellWorkbenchTooltipComponent;

public record PortableCellWorkbenchClientTooltipComponent(PortableCellWorkbenchTooltipComponent tooltipComponent)
        implements ClientTooltipComponent {
    private static final Component CELL_LABEL = MEGATranslations.WorkbenchCell.text();
    private static final Component CONFIG_LABEL = MEGATranslations.WorkbenchConfig.text();

    @Override
    public int getHeight(Font font) {
        var height = 0;

        if (!tooltipComponent.config().isEmpty()) {
            height += 17;
        }

        var cellOpt = tooltipComponent.cell().getTooltipImage();

        if (cellOpt.isPresent() && cellOpt.get() instanceof StorageCellTooltipComponent) {
            height += 17;
        }
        return height;
    }

    @Override
    public int getWidth(Font font) {
        var width = 0;

        if (!tooltipComponent.config().isEmpty()) {
            var configWidth = tooltipComponent.config().size() * 17;

            if (tooltipComponent.hasMoreConfig()) {
                configWidth += 10;
            }

            width = font.width(CONFIG_LABEL) + 2 + Math.max(width, configWidth);
        }

        var cellOpt = tooltipComponent.cell().getTooltipImage();

        if (cellOpt.isPresent() && cellOpt.get() instanceof StorageCellTooltipComponent cellComponent) {
            width = Math.max(
                    width,
                    font.width(CELL_LABEL) + 2 + 17 * (cellComponent.upgrades().size() + 1));
        }

        return width;
    }

    @Override
    public void extractText(GuiGraphicsExtractor graphics, Font font, int x, int y) {
        y += (16 - font.lineHeight) / 2;

        if (!tooltipComponent.config().isEmpty()) {
            graphics.text(font, CONFIG_LABEL, x, y, 0xFF7E7E7E, false);

            if (tooltipComponent.hasMoreConfig()) {
                graphics.text(
                        font,
                        "…",
                        x + font.width(CONFIG_LABEL) + 4 + tooltipComponent.config().size() * 17,
                        y + 2,
                        -1,
                        false);
            }

            y += 17;
        }

        if (!tooltipComponent.cell().isEmpty()) {
            graphics.text(font, CELL_LABEL, x, y, 0xFF7E7E7E, false);
        }
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        var config = tooltipComponent.config();

        if (!config.isEmpty()) {
            var xOff = font.width(CONFIG_LABEL) + 2;

            for (var stack : config) {
                AEKeyRendering.drawInGui(Minecraft.getInstance(), graphics, x + xOff, y, stack.what());
                xOff += 17;
            }

            y += 17;
        }

        var cellOpt = tooltipComponent.cell().getTooltipImage();

        if (cellOpt.isPresent() && cellOpt.get() instanceof StorageCellTooltipComponent cellComponent) {
            var xOff = font.width(CELL_LABEL) + 2;
            graphics.item(tooltipComponent.cell(), x + xOff, y);

            var upgrades = cellComponent.upgrades();

            if (!upgrades.isEmpty()) {
                xOff += 17;

                for (var upgrade : upgrades) {
                    graphics.item(upgrade, x + xOff, y);
                    xOff += 17;
                }
            }
        }
    }
}
