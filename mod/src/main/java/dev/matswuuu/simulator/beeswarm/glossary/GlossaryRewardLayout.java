package dev.matswuuu.simulator.beeswarm.glossary;

import dev.matswuuu.simulator.element.CompoundDisplay;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.element.tooltip.Tooltip;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.random.BigNumberRange;
import dev.matswuuu.simulator.util.NumberUtils;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.Collection;
import java.util.Comparator;

/**
 * Two-column grid of glossary rewards, most likely first. Disabled while it has no rewards.
 */
public class GlossaryRewardLayout extends GridLayout {

    private static final int SPACING = 10;
    private static final int CELL_HEIGHT = 64;

    private final double cellWidth;

    public GlossaryRewardLayout(double width) {
        super(LayoutPriority.HORIZONTAL, -1, 2, SPACING);
        this.cellWidth = (width - SPACING) / 2D;
    }

    public void setRewards(Collection<GlossaryRewardData> rewards) {
        clearChildren();
        if (rewards != null) {
            rewards.stream()
                    .sorted(Comparator.comparingDouble(GlossaryRewardData::getProbability).reversed())
                    .forEach(reward -> addChild(createCell(reward)));
        }
        setEnabled(hasChildren());
    }

    private AbstractElement<?> createCell(GlossaryRewardData reward) {
        CompoundDisplay display = new CompoundDisplay()
                .setSize(new V3(48, 48))
                .setPos(new V3(8, 0))
                .setOriginAndAlign(Relative.LEFT)
                .apply(reward.getItem());

        Text nameText = new Text(reward.getItem().getDisplayName())
                .setFont(Font.MINECRAFT_FIVE);
        Text quantityText = new Text(formatRange(reward.getQuantity()) + "шт");
        Text probabilityText = new Text(NumberUtils.formatPercent(reward.getProbability()) + "%")
                .setPos(new V3(-8, 0))
                .setOriginAndAlign(Relative.RIGHT);

        VerticalLayout infoLayout = new VerticalLayout()
                .setSpacing(8)
                .setPos(new V3(64, 8))
                .addChild(nameText, quantityText);

        CarvedRectangle cell = new CarvedRectangle()
                .setSize(new V3(cellWidth, CELL_HEIGHT))
                .setColor(AbstractMenu.ROW_BACKGROUND)
                .addChild(display, infoLayout, probabilityText);
        Tooltip.add(cell, () -> Tooltip.update(reward.getItem()));
        return cell;
    }

    public static String formatRange(BigNumberRange range) {
        BigNumber min = range.getMin();
        BigNumber max = range.getMax();
        if (min.equals(max)) {
            return String.format("%s§r", min.getFormatted());
        } else {
            return String.format(
                    "от %s§r до %s§r",
                    min.getFormatted(), max.getFormatted()
            );
        }
    }

}
