package dev.matswuuu.simulator.beeswarm.sprout.glossary;

import dev.matswuuu.simulator.beeswarm.glossary.GlossaryRewardData;
import dev.matswuuu.simulator.beeswarm.glossary.GlossaryRewardLayout;
import dev.matswuuu.simulator.beeswarm.sprout.glossary.SproutGlossaryMenuPayload.FieldData;
import dev.matswuuu.simulator.element.CompoundDisplay;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload.ObjectData;
import dev.matswuuu.simulator.glossary.GlossaryPage;
import dev.matswuuu.simulator.util.NumberUtils;
import dev.matswuuu.simulator.util.TimeUtils;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class SproutGlossaryPage extends GlossaryPage {

    private static final int INSET = 14;
    private static final int CONTENT_WIDTH = 766 - 2 * INSET;

    private final Text spawnProbabilityText = new Text();
    private final Text healthText = new Text();
    private final Text lifetimeText = new Text();
    private final GlossaryRewardLayout rewardsLayout = new GlossaryRewardLayout(CONTENT_WIDTH);
    private final VerticalLayout fieldRewardsGrid = new VerticalLayout(14);

    private Map<String, FieldData> fields;

    public SproutGlossaryPage(String pageId) {
        super(pageId);

        VerticalLayout characteristics = new VerticalLayout()
                .addChild(
                        createRow(0, "\uE1C0 Шанс появления", spawnProbabilityText),
                        createRow(1, "\uE19A Здоровье", healthText),
                        createRow(2, "\uE0C4 Время жизни", lifetimeText)
                );

        rightScroll.addChild(createBlock("Характеристики", characteristics));
        addHiddenBlock("Награды", rewardsLayout);
        addHiddenBlock("Дополнительные награды на полях", fieldRewardsGrid);
    }

    private void addHiddenBlock(String title, AbstractElement<?> content) {
        AbstractElement<?> block = AbstractMenu.getBlock(title, CONTENT_WIDTH, content)
                .setInset(14)
                .setColor(AbstractMenu.BACKGROUND_COLOR);
        rightScroll.addChild(block);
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

    private void updateFieldRewards(Map<String, Set<GlossaryRewardData>> fieldRewards) {
        fieldRewardsGrid.clearChildren();

        for (Map.Entry<String, Set<GlossaryRewardData>> entry : fieldRewards.entrySet()) {
            FieldData field = fields.get(entry.getKey());

            CompoundDisplay fieldDisplayElement = new CompoundDisplay()
                    .setSize(new V3(32, 32))
                    .apply(field.getDisplay());
            Text fieldNameText = new Text(field.getDisplayName())
                    .setFont(Font.MINECRAFT_FIVE)
                    .setScale(1.16)
                    .setPos(new V3(fieldDisplayElement.getPosX() + fieldDisplayElement.getSizeX() + 10, 0));
            Container fieldHeader = new Container()
                    .setSize(new V3(CONTENT_WIDTH, 32))
                    .setOriginAndAlign(Relative.CENTER)
                    .addChild(fieldDisplayElement, fieldNameText);

            GlossaryRewardLayout rewardsLayout = new GlossaryRewardLayout(CONTENT_WIDTH);
            rewardsLayout.setRewards(entry.getValue());
            fieldRewardsGrid.addChild(new VerticalLayout()
                    .setSpacing(10)
                    .addChild(fieldHeader, rewardsLayout));
        }

        fieldRewardsGrid.setEnabled(fieldRewardsGrid.hasChildren());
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
        SproutGlossaryMenuPayload payload = (SproutGlossaryMenuPayload) response;
        this.fields = payload.getFields();
        return new ArrayList<>(payload.getSproutObjects());
    }

    @Override
    protected void onSelect(ObjectData objectData) {
        if (!(objectData instanceof SproutGlossaryMenuPayload.SproutObjectData)) {
            return;
        }

        SproutGlossaryMenuPayload.SproutObjectData sprout = (SproutGlossaryMenuPayload.SproutObjectData) objectData;
        spawnProbabilityText.setValue(NumberUtils.formatPercent(sprout.getSpawnProbability()) + "%");
        healthText.setValue(GlossaryRewardLayout.formatRange(sprout.getHealth()));
        lifetimeText.setValue(TimeUtils.formatDuration(TimeUnit.MILLISECONDS, sprout.getLifetimeMillis()));
        rewardsLayout.setRewards(sprout.getRewards());
        updateFieldRewards(sprout.getFieldRewards());
    }

}


