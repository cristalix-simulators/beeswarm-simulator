package dev.matswuuu.simulator.beeswarm.bee.glossary;

import dev.matswuuu.simulator.beeswarm.bee.BeeColor;
import dev.matswuuu.simulator.beeswarm.bee.glossary.BeeGlossaryMenuPayload.AbilityData;
import dev.matswuuu.simulator.beeswarm.bee.glossary.BeeGlossaryMenuPayload.BeeObjectData;
import dev.matswuuu.simulator.element.CompoundDisplay;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload.ObjectData;
import dev.matswuuu.simulator.glossary.GlossaryPage;
import dev.matswuuu.simulator.util.NumberUtils;
import dev.matswuuu.simulator.util.TimeUtils;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class BeeGlossaryPage extends GlossaryPage {

    private static final int INSET = 14;
    private static final int CONTENT_WIDTH = 766 - 2 * INSET;
    private static final int ABILITY_CELL_HEIGHT = 64;

    private final Text colorText = new Text();
    private final Text gatherAmountText = new Text();
    private final Text conversionAmountText = new Text();
    private final Text damageText = new Text();
    private final GridLayout abilitiesGrid = new GridLayout(LayoutPriority.HORIZONTAL, -1, 2, 10);

    public BeeGlossaryPage(String pageId) {
        super(pageId);

        VerticalLayout characteristics = new VerticalLayout()
                .addChild(
                        createRow(0, "\uE1C0 Цвет", colorText),
                        createRow(1, "\uE3C7 Добыча", gatherAmountText),
                        createRow(2, "\uE0BE Конвертация", conversionAmountText),
                        createRow(3, "\uE145 Урон", damageText)
                );

        rightScroll.addChild(createBlock("Характеристики", characteristics));
        rightScroll.addChild(AbstractMenu.getBlock("Способности", CONTENT_WIDTH, abilitiesGrid)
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

    private void updateAbilities(List<AbilityData> abilities) {
        abilitiesGrid.clearChildren();
        if (abilities != null) {
            abilities.forEach(ability -> abilitiesGrid.addChild(createAbilityCell(ability)));
        }
        abilitiesGrid.setEnabled(abilitiesGrid.hasChildren());
    }

    private static AbstractElement<?> createAbilityCell(AbilityData ability) {
        CompoundDisplay display = new CompoundDisplay()
                .setSize(new V3(48, 48))
                .setPos(new V3(8, 0))
                .setOriginAndAlign(Relative.LEFT)
                .apply(ability.getModelDisplay());

        Text nameText = new Text(ability.getDisplayName())
                .setFont(Font.MINECRAFT_FIVE);
        Text cooldownText = new Text("\uE0C4 " + TimeUtils.formatDuration(
                TimeUnit.MILLISECONDS, ability.getSpawnCooldownMillis()));
        Text probabilityText = new Text(NumberUtils.formatPercent(ability.getProbability()) + "%")
                .setPos(new V3(-8, 0))
                .setOriginAndAlign(Relative.RIGHT);

        VerticalLayout infoLayout = new VerticalLayout()
                .setSpacing(8)
                .setPos(new V3(64, 8))
                .addChild(nameText, cooldownText);

        return new CarvedRectangle()
                .setSize(new V3((CONTENT_WIDTH - 10) / 2D, ABILITY_CELL_HEIGHT))
                .setColor(AbstractMenu.ROW_BACKGROUND)
                .addChild(display, infoLayout, probabilityText);
    }

    private static String colorName(BeeColor color) {
        if (color == null) {
            return "";
        }
        switch (color) {
            case RED:
                return "§cКрасный";
            case BLUE:
                return "§9Синий";
            case COLORLESS:
                return "§fБесцветный";
            default:
                return color.name();
        }
    }

    @Override
    protected GlossaryMenuPayload createRequest() {
        return new BeeGlossaryMenuPayload();
    }

    @Override
    protected Class<? extends GlossaryMenuPayload> responseType() {
        return BeeGlossaryMenuPayload.class;
    }

    @Override
    protected String requestChannel() {
        return BeeGlossaryMenuPayload.REQUEST_BEE_GLOSSARY;
    }

    @Override
    protected String responseChannel() {
        return BeeGlossaryMenuPayload.RESPONSE_BEE_GLOSSARY;
    }

    @Override
    protected List<ObjectData> extractObjects(GlossaryMenuPayload response) {
        BeeGlossaryMenuPayload payload = (BeeGlossaryMenuPayload) response;
        return new ArrayList<>(payload.getBeeObjects());
    }

    @Override
    protected void onSelect(ObjectData objectData) {
        if (!(objectData instanceof BeeObjectData)) {
            return;
        }

        BeeObjectData bee = (BeeObjectData) objectData;
        colorText.setValue(colorName(bee.getColor()));
        gatherAmountText.setValue(bee.getGatherAmount().getFormatted());
        conversionAmountText.setValue(bee.getConversionAmount().getFormatted());
        damageText.setValue(bee.getDamage().getFormatted());
        updateAbilities(bee.getAbilities());
    }

}
