package dev.matswuuu.simulator.beeswarm.shop;

import dev.matswuuu.simulator.beeswarm.equipment.tool.Tool;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import dev.matswuuu.simulator.element.EntryLayout;
import dev.matswuuu.simulator.element.StatsLayout;
import dev.matswuuu.simulator.element.block.BlockElement;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.shop.ShopInfoElement;
import dev.matswuuu.simulator.shop.ShopProduct;
import dev.matswuuu.simulator.util.TimeUtils;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class ToolShopInfoElement extends ShopInfoElement {

    private static final int FIELD_SIZE = 15;
    private static final int FIELD_CENTER = FIELD_SIZE / 2;
    private static final Color COLLECTED_COLOR = Palette.YELLOW;
    private static final Color SKIPPED_COLOR = AbstractMenu.SURFACE_DIM;
    private static final double CELL_SIZE = 14;
    private static final double CELL_SPACING = 2;
    private static final long UPDATE_INTERVAL = 1000;

    private final Text descriptionText;
    private final StatsLayout statsLayout;
    private final EntryLayout characteristicsLayout;
    private final Rectangle[][] patternCells = new Rectangle[FIELD_SIZE][FIELD_SIZE];
    private final BlockElement<?> patternBlock;

    private Tool tool;
    private long nextUpdate;

    public ToolShopInfoElement() {
        double maxWidth = getSizeX();

        this.descriptionText = new Text()
                .setClientAutoSkip(maxWidth / 2);

        this.statsLayout = new StatsLayout();
        statsLayout.setMaxWidth(maxWidth);

        this.characteristicsLayout = new EntryLayout()
                .setTitle("Характеристики");
        characteristicsLayout.setMaxWidth(maxWidth);

        GridLayout patternGrid = new GridLayout(LayoutPriority.HORIZONTAL)
                .setColumns(FIELD_SIZE)
                .setRows(FIELD_SIZE)
                .setSpacing(CELL_SPACING)
                .setOriginAndAlign(Relative.CENTER);
        for (int z = 0; z < FIELD_SIZE; z++) {
            for (int x = 0; x < FIELD_SIZE; x++) {
                Rectangle cell = new Rectangle()
                        .setSize(new V3(CELL_SIZE, CELL_SIZE))
                        .setColor(SKIPPED_COLOR);
                patternCells[z][x] = cell;
                patternGrid.addChild(cell);
            }
        }

        Container gridContainer = new Container()
                .setSize(new V3(maxWidth, patternGrid.getSizeY()))
                .addChild(patternGrid);
        this.patternBlock = AbstractMenu.getBlock("Область сбора", maxWidth, gridContainer);

        VerticalLayout layout = new VerticalLayout()
                .setSpacing(14)
                .addChild(descriptionText, statsLayout, characteristicsLayout, patternBlock);

        addChild(layout);

        registerEvent(PreTickEvent.class, event -> {
            long now = System.currentTimeMillis();
            if (nextUpdate > now) return;
            this.nextUpdate = now + UPDATE_INTERVAL;

            updatePattern();
        });
    }

    @Override
    public void select(ShopProduct product) {
        super.select(product);
        this.tool = product.getGameObject();

        descriptionText.setValue(tool.getDescription());
        statsLayout.setStats(tool.getStats());
        characteristicsLayout.clearEntries()
                .addEntry("Перезарядка копания", TimeUtils.formatDurationAs(tool.getCooldown(), TimeUnit.MILLISECONDS));

        updatePattern();
    }

    private void updatePattern() {
        CollectPattern digPattern = tool.getDigPattern();
        boolean[][] collected = getCollectedCells(digPattern.getBlockOffsets());
        for (int z = 0; z < FIELD_SIZE; z++) {
            for (int x = 0; x < FIELD_SIZE; x++) {
                patternCells[z][x].setColor(collected[z][x] ? COLLECTED_COLOR : SKIPPED_COLOR);
            }
        }
    }

    /**
     * Marks the blocks of the pattern on a {@link #FIELD_SIZE} square field, with the player's block
     * in the middle and the top row in front of the player. Offsets are truncated to blocks the same
     * way {@code ToolService} does on the server.
     */
    private static boolean[][] getCollectedCells(Set<double[]> offsets) {
        boolean[][] collected = new boolean[FIELD_SIZE][FIELD_SIZE];
        for (double[] offset : offsets) {
            int x = FIELD_CENTER + (int) offset[0];
            int z = FIELD_CENTER + (int) offset[1];
            if (x >= 0 && x < FIELD_SIZE && z >= 0 && z < FIELD_SIZE) {
                collected[z][x] = true;
            }
        }
        return collected;
    }

}
