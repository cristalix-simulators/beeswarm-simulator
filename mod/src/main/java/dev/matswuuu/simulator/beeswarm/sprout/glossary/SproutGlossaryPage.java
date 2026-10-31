package dev.matswuuu.simulator.beeswarm.sprout.glossary;

import dev.matswuuu.simulator.beeswarm.sprout.glossary.SproutGlossaryMenuPayload.SproutRewardData;
import dev.matswuuu.simulator.element.CompoundDisplay;
import dev.matswuuu.simulator.element.StatsLayout;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.element.tooltip.Tooltip;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload.ObjectData;
import dev.matswuuu.simulator.glossary.GlossaryPage;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.random.BigNumberRange;
import dev.matswuuu.simulator.util.NumberUtils;
import dev.matswuuu.simulator.util.TimeUtils;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class SproutGlossaryPage extends GlossaryPage {

    private static final int INSET = 14;
    private static final int CONTENT_WIDTH = 766 - 2 * INSET;
    private static final int REWARD_CELL_WIDTH = 370;
    private static final int REWARD_CELL_HEIGHT = 64;

    private final Text spawnProbabilityText = new Text();
    private final Text healthText = new Text();
    private final Text lifetimeText = new Text();
    private final VerticalLayout rewardsGrid = new VerticalLayout();
    private final AbstractElement<?> rewardsBlock;
    private final VerticalLayout fieldRewardsGrid = new VerticalLayout();
    private final AbstractElement<?> fieldRewardsBlock;

    public SproutGlossaryPage(String pageId) {
        super(pageId);

        VerticalLayout characteristics = new VerticalLayout()
                .addChild(
                        createRow(0, "\uE1CF Шанс появления", spawnProbabilityText),
                        createRow(1, "\uE1A6 Здоровье", healthText),
                        createRow(2, "\uE0C3 Время жизни", lifetimeText)
                );

        rightScroll.addChild(createBlock("Характеристики", characteristics));
        rewardsBlock = addHiddenBlock("Награды", rewardsGrid);
        fieldRewardsBlock = addHiddenBlock("Дополнительные награды на полях", fieldRewardsGrid);
    }

    private AbstractElement<?> addHiddenBlock(String title, VerticalLayout content) {
        AbstractElement<?> block = createBlock(title, content);
        block.setEnabled(false);
        rightScroll.addChild(block);
        return block;
    }

    private static AbstractElement<?> createBlock(String title, VerticalLayout content) {
        Mask mask = new Mask()
                .setOutlineColor(AbstractMenu.outlineColor(AbstractMenu.BACKGROUND_COLOR))
                .setSize(content.getSize())
                .addChild(content);

        content.registerEvent(
                LayoutRescaleEvent.class,
                event -> mask.setSize(content.getSize())
        );

        return AbstractMenu.getBlock(title, CONTENT_WIDTH, mask)
                .setInset(INSET)
                .setColor(AbstractMenu.BACKGROUND_COLOR);
    }

    private void updateRewards(Set<SproutRewardData> rewards) {
        rewardsGrid.clearChildren();

        boolean hasRewards = rewards != null && !rewards.isEmpty();
        if (hasRewards) {
            addRewardRows(rewardsGrid, rewards);
        }

        rewardsBlock.setEnabled(hasRewards);
    }

    private void updateFieldRewards(Map<String, Set<SproutRewardData>> fieldRewards) {
        fieldRewardsGrid.clearChildren();

        boolean hasRewards = fieldRewards != null && !fieldRewards.isEmpty();
        if (hasRewards) {
            for (Map.Entry<String, Set<SproutRewardData>> entry : fieldRewards.entrySet()) {
                fieldRewardsGrid.addChild(new Text(entry.getKey())
                        .setFont(Font.MINECRAFT_FIVE)
                        .setScale(1.0));
                addRewardRows(fieldRewardsGrid, entry.getValue());
            }
        }

        fieldRewardsBlock.setEnabled(hasRewards);
    }

    private static void addRewardRows(VerticalLayout grid, Collection<SproutRewardData> rewards) {
        List<SproutRewardData> list = new ArrayList<>(rewards);
        for (int i = 0; i < list.size(); i += 2) {
            AbstractElement<?> second = i + 1 < list.size()
                    ? createRewardCell(list.get(i + 1))
                    : new Container().setSize(new V3(REWARD_CELL_WIDTH, REWARD_CELL_HEIGHT));

            grid.addChild(new HorizontalLayout()
                    .setSpacing(INSET)
                    .addChild(createRewardCell(list.get(i)), second));
        }
    }

    private static AbstractElement<?> createRewardCell(SproutRewardData reward) {
        CompoundDisplay display = new CompoundDisplay()
                .setSize(new V3(48, 48))
                .setPos(new V3(8, 8))
                .apply(reward.getItem());

        Text nameText = new Text(reward.getItem().getDisplayName())
                .setFont(Font.MINECRAFT_FIVE);
        Text quantityText = new Text(range(reward.getQuantity()));
        Text probabilityText = new Text(NumberUtils.formatPercent(reward.getProbability()) + "%")
                .setPos(new V3(-8, 0))
                .setOriginAndAlign(Relative.RIGHT);

        VerticalLayout infoLayout = new VerticalLayout()
                .setSpacing(8)
                .setPos(new V3(64, 8))
                .addChild(nameText, quantityText);

        Rectangle ceil = new Rectangle()
                .setSize(new V3(REWARD_CELL_WIDTH, REWARD_CELL_HEIGHT))
                .setColor(AbstractMenu.ROW_BACKGROUND)
                .addChild(display, infoLayout, probabilityText);
        Tooltip.add(ceil, () -> Tooltip.update(reward.getItem()));
        return ceil;
    }

    private static Rectangle createRow(int index, String title, Text value) {
        Text titleText = new Text(title)
                .setPos(new V3(INSET, 0))
                .setOriginAndAlign(Relative.LEFT);

        value.setPos(new V3(-INSET, 0))
                .setOriginAndAlign(Relative.RIGHT);

        return new Rectangle()
                .setSize(new V3(CONTENT_WIDTH, 48))
                .setColor(index % 2 == 0 ? AbstractMenu.ROW_BACKGROUND : AbstractMenu.ROW_BACKGROUND_ALTERNATE)
                .addChild(titleText, value);
    }

    @Override
    protected boolean isRarityHighlightEnabled() {
        return false;
    }

    @Override
    protected GlossaryMenuPayload createRequest() {
        return new SproutGlossaryMenuPayload();
    }

    @Override
    protected Class<? extends GlossaryMenuPayload> responseType() {
        return SproutGlossaryMenuPayload.class;
    }

    @Override
    protected String requestChannel() {
        return SproutGlossaryMenuPayload.REQUEST_SPROUT_GLOSSARY;
    }

    @Override
    protected String responseChannel() {
        return SproutGlossaryMenuPayload.RESPONSE_SPROUT_GLOSSARY;
    }

    @Override
    protected List<ObjectData> extractObjects(GlossaryMenuPayload response) {
        List<SproutGlossaryMenuPayload.SproutObjectData> items = ((SproutGlossaryMenuPayload) response).getSproutObjects();
        return items == null ? null : new ArrayList<>(items);
    }

    @Override
    protected void onSelect(ObjectData objectData) {
        if (!(objectData instanceof SproutGlossaryMenuPayload.SproutObjectData)) {
            return;
        }

        SproutGlossaryMenuPayload.SproutObjectData sprout = (SproutGlossaryMenuPayload.SproutObjectData) objectData;

        spawnProbabilityText.setValue(NumberUtils.formatPercent(sprout.getSpawnProbability()) + "%");
        healthText.setValue(range(sprout.getHealth()));
        lifetimeText.setValue(TimeUtils.formatDuration(TimeUnit.MILLISECONDS, sprout.getLifetimeMillis()));
        updateRewards(sprout.getRewards());
        updateFieldRewards(sprout.getFieldRewards());
    }

    private static String range(BigNumberRange range) {
        return String.format(
                "от %s§r до %s§r",
                range.getMin().getFormatted(), range.getMax().getFormatted()
        );
    }

}


