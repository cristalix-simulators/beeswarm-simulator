package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.egg.BeeEgg;
import dev.matswuuu.simulator.beeswarm.egg.RandomBeeEgg;
import dev.matswuuu.simulator.beeswarm.egg.SpecificBeeEgg;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJelly;
import dev.matswuuu.simulator.beeswarm.treat.Treat;
import dev.matswuuu.simulator.element.CompoundDisplay;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.inventory.InventoryLoadStrategy;
import dev.matswuuu.simulator.player.inventory.InventoryModal;
import dev.matswuuu.simulator.util.NumberUtils;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

public class HiveSlotMenu extends AbstractMenu {

    private static final double X = 622 - 28;

    private final InventoryModal inventoryModal;

    private CompoundDisplay display;
    private Text nameText;
    private Text levelText;
    private Text xpPercentText;
    private ProgressBar xpProgressBar;
    private VerticalLayout characteristicsLayout;

    @Getter
    private int slotId;
    @Getter
    private Bee occupantBee;

    public HiveSlotMenu() {
        AbstractElement<?> topBlock = topBlock();
        AbstractElement<?> characteristicsBlock = characteristicsBlock();
        AbstractElement<?> applyItemButton = applyItemButton();
        VerticalLayout layout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(AbstractMenu.BACKGROUND_COLOR)
                .addChild(topBlock, characteristicsBlock, applyItemButton);

        TreatModal treatModal = new TreatModal();
        RoyalJellyModal royalJellyModal = new RoyalJellyModal();
        InventoryModal inventoryModal = new InventoryModal()
                .setTitle("Применить предмет")
                .setLoadStrategy(InventoryLoadStrategy.ofTypes(
                        Treat.TYPE,
                        RoyalJelly.TYPE,
                        RandomBeeEgg.TYPE,
                        SpecificBeeEgg.TYPE
                ))
                .setOnItemClick(item -> {
                    if (item instanceof Treat) {
                        treatModal.setTreat(slotId, (Treat) item);
                        treatModal.open();
                    } else if (item instanceof RoyalJelly) {
                        royalJellyModal.setRoyalJelly(slotId, (RoyalJelly) item);
                        royalJellyModal.open();
                    } else if (item instanceof BeeEgg) {
                        confirmApplyEgg((BeeEgg) item);
                    }
                });
        treatModal.setOnConfirm(inventoryModal::refresh);
        royalJellyModal.setOnConfirm(inventoryModal::refresh);
        this.inventoryModal = inventoryModal;
        addModals(inventoryModal, treatModal, royalJellyModal);

        getRootElement()
                .addChild(layout);
        setHeader("Слот улья");
    }

    private void confirmApplyEgg(BeeEgg egg) {
        int targetSlotId = slotId;
        String message = String.format("Применить %s§r? §cТекущая пчела в слоте будет заменена, и ее уровень пропадет!",
                egg.getDisplayNameColor() + egg.getDisplayName());
        confirm(message, confirmed -> {
            if (!confirmed) return;

            MessageService.get().sendJson(ApplyEggPayload.CHANNEL,
                    new ApplyEggPayload(targetSlotId, egg.getName()));
            inventoryModal.refresh();
        });
    }

    private AbstractElement<?> applyItemButton() {
        Button button = new Button("Применить предмет")
                .setButtonColor(AbstractMenu.PRIMARY_BUTTON)
                .setSize(new V3(X, 38));
        button.registerEvent(ButtonLeftActionEvent.class, event -> inventoryModal.open());
        return button;
    }

    private AbstractElement<?> topBlock() {
        this.display = new CompoundDisplay()
                .setSize(new V3(128, 128));
        this.nameText = new Text()
                .setFont(Font.MINECRAFT_FIVE)
                .setClientAutoSkip(80)
                .setScale(2);

        this.levelText = new Text()
                .setOriginAndAlign(Relative.LEFT);
        this.xpPercentText = new Text()
                .setOriginAndAlign(Relative.RIGHT);
        Container textContainer = new Container()
                .setSize(new V3(X - display.getSizeX() - 28, 16))
                .addChild(levelText, xpPercentText);

        this.xpProgressBar = new ProgressBar()
                .setCarveSize(2)
                .setSize(new V3(textContainer.getSizeX(), 24));

        VerticalLayout xpLayout = new VerticalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(textContainer, xpProgressBar);

        VerticalLayout right = new VerticalLayout()
                .setSpacing(28)
                .addChild(nameText, xpLayout);

        return new HorizontalLayout()
                .setSpacing(28)
                .addChild(display, right);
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
                .setSize(new V3(X, 32))
                .setColor(index % 2 == 0 ? AbstractMenu.ROW_BACKGROUND : AbstractMenu.ROW_BACKGROUND_ALTERNATE)
                .addChild(keyText, valueText);
        characteristicsLayout.addChild(row);
    }

    public void setSlot(OpenHiveSlotMenuPayload payload) {
        this.slotId = payload.getSlotId();
        this.occupantBee = payload.getOccupantBee();

        display.apply(occupantBee);
        nameText.setValue(occupantBee.getDisplayName());

        BigNumber xp = occupantBee.getXp();
        BigNumber nextLevelXp = payload.getNextLevelXp();
        double xpProgress = xp.divide(nextLevelXp).toDouble();
        levelText.setValue(String.format("Уровень %s", occupantBee.getLevel()));
        xpPercentText.setValue(NumberUtils.formatPercent(xpProgress) + "%");
        xpProgressBar.setProgressInstant(xpProgress);
        xpProgressBar.setText(String.format("%s / %s",
                xp.getFormatted(),
                nextLevelXp.getFormatted()
        ));
        xpProgressBar.setTooltip(String.format("%s / %s",
                xp.getFormattedWithDots(),
                nextLevelXp.getFormattedWithDots()
        ));

        characteristicsLayout.clearChildren();
        addCharacteristics("\uE34C Редкость", occupantBee.getRarity().getDisplayName());
        addCharacteristics("\uE3C7 Добыча", occupantBee.getGatherAmount().getFormatted());
        addCharacteristics("\uE0BE Конвертация", occupantBee.getConversionAmount().getFormatted());
        addCharacteristics("\uE145 Урон", occupantBee.getDamage().getFormatted());
    }

}
