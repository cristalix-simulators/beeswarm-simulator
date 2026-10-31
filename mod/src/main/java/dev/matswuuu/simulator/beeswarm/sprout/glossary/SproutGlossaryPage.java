package dev.matswuuu.simulator.beeswarm.sprout.glossary;

import dev.matswuuu.simulator.element.CompoundDisplay;
import dev.matswuuu.simulator.element.StatsLayout;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload.ObjectData;
import dev.matswuuu.simulator.glossary.GlossaryPage;
import dev.matswuuu.simulator.number.BigNumber;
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
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class SproutGlossaryPage extends GlossaryPage {

    private final Text spawnProbabilityText = new Text();
    private final Text healthText = new Text();
    private final Text lifetimeText = new Text();
    private final VerticalLayout rewardsGrid = new VerticalLayout();
    private final AbstractElement<?> rewardsBlock;
    private final VerticalLayout fieldRewardsGrid = new VerticalLayout();
    private final AbstractElement<?> fieldRewardsBlock;

    public SproutGlossaryPage(String pageId) {
        super(pageId);

        VerticalLayout layout = rightScroll.getLayout();
        for (AbstractElement<?> child : new ArrayList<>(layout.getChildren())) {
            if (child instanceof StatsLayout) {
                layout.removeChild(child);
            }
        }

        rightScroll.addChild(createCharacteristicsBlock());
        rewardsBlock = createRewardsBlock();
        rewardsBlock.setEnabled(false);
        rightScroll.addChild(rewardsBlock);
        fieldRewardsBlock = createFieldRewardsBlock();
        fieldRewardsBlock.setEnabled(false);
        rightScroll.addChild(fieldRewardsBlock);
    }

    private AbstractElement<?> createCharacteristicsBlock() {
        VerticalLayout layout = new VerticalLayout()
                .addChild(
                        createRow(0, "\uE1CF Шанс появления", spawnProbabilityText),
                        createRow(1, "\uE1A6 Здоровье", healthText),
                        createRow(2, "\uE0C3 Время жизни", lifetimeText)
                );

        Mask mask = new Mask()
                .setOutlineColor(AbstractMenu.outlineColor(AbstractMenu.BACKGROUND_COLOR))
                .setSize(layout.getSize())
                .addChild(layout);

        layout.registerEvent(
                LayoutRescaleEvent.class,
                event -> mask.setSize(layout.getSize())
        );

        return AbstractMenu.getBlock("Характеристики", 766 - 28, mask)
                .setInset(14)
                .setColor(AbstractMenu.BACKGROUND_COLOR);
    }

    private AbstractElement<?> createRewardsBlock() {
        Mask mask = new Mask()
                .setOutlineColor(AbstractMenu.outlineColor(AbstractMenu.BACKGROUND_COLOR))
                .setSize(rewardsGrid.getSize())
                .addChild(rewardsGrid);

        rewardsGrid.registerEvent(
                LayoutRescaleEvent.class,
                event -> mask.setSize(rewardsGrid.getSize())
        );

        return AbstractMenu.getBlock("Награды", 766 - 28, mask)
                .setInset(14)
                .setColor(AbstractMenu.BACKGROUND_COLOR);
    }

    private AbstractElement<?> createFieldRewardsBlock() {
        Mask mask = new Mask()
                .setOutlineColor(AbstractMenu.outlineColor(AbstractMenu.BACKGROUND_COLOR))
                .setSize(fieldRewardsGrid.getSize())
                .addChild(fieldRewardsGrid);

        fieldRewardsGrid.registerEvent(
                LayoutRescaleEvent.class,
                event -> mask.setSize(fieldRewardsGrid.getSize())
        );

        return AbstractMenu.getBlock("Дополнительные награды на полях", 766 - 28, mask)
                .setInset(14)
                .setColor(AbstractMenu.BACKGROUND_COLOR);
    }

    private void updateRewards(Set<SproutGlossaryMenuPayload.SproutRewardData> rewards) {
        rewardsGrid.clearChildren();

        if (rewards == null || rewards.isEmpty()) {
            rewardsBlock.setEnabled(false);
            return;
        }

        List<SproutGlossaryMenuPayload.SproutRewardData> list = new ArrayList<>(rewards);
        for (int i = 0; i < list.size(); i += 2) {
            HorizontalLayout row = new HorizontalLayout().setSpacing(14);
            row.addChild(createRewardCell(list.get(i)));
            if (i + 1 < list.size()) {
                row.addChild(createRewardCell(list.get(i + 1)));
            } else {
                row.addChild(new Container().setSize(new V3(370, 64)));
            }
            rewardsGrid.addChild(row);
        }

        rewardsBlock.setEnabled(true);
    }

    private void updateFieldRewards(Map<String, Set<SproutGlossaryMenuPayload.SproutRewardData>> fieldRewards) {
        fieldRewardsGrid.clearChildren();

        if (fieldRewards == null || fieldRewards.isEmpty()) {
            fieldRewardsBlock.setEnabled(false);
            return;
        }

        for (Map.Entry<String, Set<SproutGlossaryMenuPayload.SproutRewardData>> entry : fieldRewards.entrySet()) {
            Text header = new Text(entry.getKey())
                    .setFont(Font.MINECRAFT_FIVE)
                    .setScale(1.0);
            fieldRewardsGrid.addChild(header);

            List<SproutGlossaryMenuPayload.SproutRewardData> list = new ArrayList<>(entry.getValue());
            for (int i = 0; i < list.size(); i += 2) {
                HorizontalLayout row = new HorizontalLayout().setSpacing(14);
                row.addChild(createRewardCell(list.get(i)));
                if (i + 1 < list.size()) {
                    row.addChild(createRewardCell(list.get(i + 1)));
                } else {
                    row.addChild(new Container().setSize(new V3(370, 64)));
                }
                fieldRewardsGrid.addChild(row);
            }
        }

        fieldRewardsBlock.setEnabled(true);
    }

    private AbstractElement<?> createRewardCell(SproutGlossaryMenuPayload.SproutRewardData reward) {
        CompoundDisplay display = new CompoundDisplay()
                .setSize(new V3(48, 48));
        display.apply(reward.getItem());
        display.setTooltip(reward.getItem().getDisplayName());

        Text nameText = new Text(reward.getItem().getDisplayName())
                .setFont(Font.MINECRAFT_FIVE);
        Text quantityText = new Text("x" + BigNumber.format(reward.getQuantity().getMin())
                + "-" + BigNumber.format(reward.getQuantity().getMax()))
                .setScale(0.85);
        Text probabilityText = new Text(NumberUtils.formatPercent(reward.getProbability()) + "%")
                .setOriginAndAlign(Relative.RIGHT);

        VerticalLayout infoLayout = new VerticalLayout()
                .setSpacing(2)
                .addChild(nameText, quantityText);

        Rectangle cell = new Rectangle()
                .setSize(new V3(370, 64))
                .setColor(AbstractMenu.ROW_BACKGROUND);
        display.setPos(new V3(8, 8));
        infoLayout.setPos(new V3(64, 10));
        probabilityText.setPos(new V3(362, 24)).setOriginAndAlign(Relative.RIGHT);
        cell.addChild(display, infoLayout, probabilityText);
        return cell;
    }

    private Rectangle createRow(int index, String title, Text value) {
        Text titleText = new Text(title)
                .setPos(new V3(14, 0))
                .setOriginAndAlign(Relative.LEFT);

        value.setPos(new V3(-14, 0))
                .setOriginAndAlign(Relative.RIGHT);

        return new Rectangle()
                .setSize(new V3(766 - 28, 48))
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
        healthText.setValue(range(sprout.getHealth().getMin(), sprout.getHealth().getMax()));
        lifetimeText.setValue(TimeUtils.formatDuration(TimeUnit.MILLISECONDS, sprout.getLifetimeMillis()));
        updateRewards(sprout.getRewards());
        updateFieldRewards(sprout.getFieldRewards());
    }

    private static String range(BigNumber min, BigNumber max) {
        return String.format(
                "от %s§r до %s§r",
                BigNumber.format(min), BigNumber.format(max)
        );
    }

}


