package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.element.CompoundDisplay;
import dev.matswuuu.simulator.element.StatsLayout;
import dev.matswuuu.simulator.element.block.BlockElement;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.number.BigNumber;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

public class HiveSlotMenu extends AbstractMenu {

    private static final double X = 500;

    private CompoundDisplay display;
    private Text nameText;
    private Text levelText;
    private Text xpText;
    private ProgressBar xpProgressBar;
    private VerticalLayout characteristicsLayout;

    @Getter
    private int slotId;
    @Getter
    private Bee occupantBee;

    public HiveSlotMenu() {
        AbstractElement<?> topBlock = topBlock();
        AbstractElement<?> xpBlock = xpBlock();
        AbstractElement<?> characteristicsBlock = characteristicsBlock();
        VerticalLayout layout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(AbstractMenu.BACKGROUND_COLOR)
                .addChild(topBlock, xpBlock, characteristicsBlock);

        getRootElement()
                .addChild(layout);
        setHeader("Слот улья");
    }

    private AbstractElement<?> topBlock() {
        this.display = new CompoundDisplay()
                .setSize(new V3(128, 128));
        this.nameText = new Text()
                .setFont(Font.MINECRAFT_FIVE)
                .setClientAutoSkip(80)
                .setScale(2);
        return new HorizontalLayout()
                .setSpacing(28)
                .addChild(display, nameText);
    }

    private AbstractElement<?> xpBlock() {
        this.levelText = new Text()
                .setOriginAndAlign(Relative.LEFT);
        this.xpText = new Text()
                .setOriginAndAlign(Relative.RIGHT);
        Container textContainer = new Container()
                .setSize(new V3(X, 16))
                .addChild(levelText, xpText);

        this.xpProgressBar = new ProgressBar()
                .setCarveSize(2)
                .setColor(AbstractMenu.BACKGROUND_COLOR)
                .setSize(new V3(X, 10));
        xpProgressBar.getBar()
                .setSizeY(8)
                .setColor(AbstractMenu.SUCCESS);

        return new VerticalLayout()
                .setSpacing(8)
                .addChild(textContainer, xpProgressBar);
    }

    private AbstractElement<?> characteristicsBlock() {
        this.characteristicsLayout = new VerticalLayout();

        Mask mask = new Mask()
                .setOutlineColor(AbstractMenu.outlineColor(AbstractMenu.BACKGROUND_COLOR))
                .addChild(characteristicsLayout);
        characteristicsLayout.registerEvent(LayoutRescaleEvent.class,
                event -> mask.setSize(characteristicsLayout.getSize()));

        return AbstractMenu.getBlock("Характеристики", X, mask);
    }

    private void addCharacteristics(String displayName, String displayValue) {
        int index = characteristicsLayout.getChildCount();

        Text keyText = new Text(displayName)
                .setPos(new V3(8, 0))
                .setOriginAndAlign(Relative.LEFT);
        Text valueText = new Text(displayValue)
                .setPos(new V3(-8, 0))
                .setOriginAndAlign(Relative.RIGHT);
        Rectangle row = new Rectangle()
                .setSize(new V3(characteristicsLayout.getSizeX(), 32))
                .setColor(index % 2 == 0 ? AbstractMenu.ROW_BACKGROUND : AbstractMenu.ROW_BACKGROUND_ALTERNATE)
                .addChild(keyText, valueText);
        characteristicsLayout.addChild(row);
    }

    public void setSlot(OpenHiveSlotMenuPayload payload) {
        this.slotId = payload.getSlotId();
        this.occupantBee = payload.getOccupantBee();

        display.apply(occupantBee);
        nameText.setValue(occupantBee.getDisplayName());
        levelText.setValue(String.format("Уровень %s", occupantBee.getLevel()));

        BigNumber xp = occupantBee.getXp();
        BigNumber nextLevelXp = payload.getNextLevelXp();
        xpText.setValue(String.format("%s/%s",
                xp.getFormatted(),
                nextLevelXp.getFormatted())
        );
        xpText.setTooltip(String.format("%s/%s",
                xp.getFormattedWithDots(),
                nextLevelXp.getFormattedWithDots())
        );
        xpProgressBar.setProgressInstant(xp.divide(nextLevelXp).toDouble());

        characteristicsLayout.clearChildren();
        addCharacteristics("Редкость", occupantBee.getRarity().getDisplayName());
        addCharacteristics("Добыча", occupantBee.getGatherAmount().getFormatted());
        addCharacteristics("Конвертация", occupantBee.getConversionAmount().getFormatted());
        addCharacteristics("Урон", occupantBee.getDamage().getFormatted());
    }

}
