package dev.matswuuu.simulator.beeswarm.mob.glossary;

import dev.matswuuu.simulator.beeswarm.glossary.GlossaryRewardLayout;
import dev.matswuuu.simulator.beeswarm.mob.glossary.MobGlossaryMenuPayload.MobObjectData;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload.ObjectData;
import dev.matswuuu.simulator.glossary.GlossaryPage;
import dev.matswuuu.simulator.util.TimeUtils;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MobGlossaryPage extends GlossaryPage {

    private static final int INSET = 14;
    private static final int CONTENT_WIDTH = 766 - 2 * INSET;

    private final Text levelText = new Text();
    private final Text healthText = new Text();
    private final Text damageText = new Text();
    private final Text respawnIntervalText = new Text();
    private final GlossaryRewardLayout rewardsLayout = new GlossaryRewardLayout(CONTENT_WIDTH);

    public MobGlossaryPage(String pageId) {
        super(pageId);

        VerticalLayout characteristics = new VerticalLayout()
                .addChild(
                        createRow(0, "\uE1C0 Уровень", levelText),
                        createRow(1, "\uE19A Здоровье", healthText),
                        createRow(2, "\uE145 Урон", damageText),
                        createRow(3, "\uE0C4 Время возрождения", respawnIntervalText)
                );

        rightScroll.addChild(createBlock("Характеристики", characteristics));
        rightScroll.addChild(AbstractMenu.getBlock("Награды", CONTENT_WIDTH, rewardsLayout)
                .setInset(INSET)
                .setColor(AbstractMenu.BACKGROUND_COLOR));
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
        return new MobGlossaryMenuPayload();
    }

    @Override
    protected Class<? extends GlossaryMenuPayload> responseType() {
        return MobGlossaryMenuPayload.class;
    }

    @Override
    protected String requestChannel() {
        return MobGlossaryMenuPayload.REQUEST_MOB_GLOSSARY;
    }

    @Override
    protected String responseChannel() {
        return MobGlossaryMenuPayload.RESPONSE_MOB_GLOSSARY;
    }

    @Override
    protected List<ObjectData> extractObjects(GlossaryMenuPayload response) {
        MobGlossaryMenuPayload payload = (MobGlossaryMenuPayload) response;
        return new ArrayList<>(payload.getMobObjects());
    }

    @Override
    protected void onSelect(ObjectData objectData) {
        if (!(objectData instanceof MobObjectData)) {
            return;
        }

        MobObjectData mob = (MobObjectData) objectData;
        levelText.setValue(String.valueOf(mob.getLevel()));
        healthText.setValue(mob.getMaxHealth().getFormatted());
        damageText.setValue(mob.getDamage().getFormatted());
        respawnIntervalText.setValue(TimeUtils.formatDuration(TimeUnit.MILLISECONDS, mob.getRespawnIntervalMillis()));
        rewardsLayout.setRewards(mob.getRewards());
    }

}
