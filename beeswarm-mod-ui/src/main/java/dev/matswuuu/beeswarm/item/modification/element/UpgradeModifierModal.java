package dev.matswuuu.beeswarm.item.modification.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.StatsMask;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.element.CloseText;
import dev.matswuuu.beeswarm.item.element.ItemElement;
import dev.matswuuu.beeswarm.payload.item.modifier.OpenItemModifierUpgradeModalPayload;
import dev.matswuuu.beeswarm.payload.item.modifier.RequestOpenItemModifierUpgradeModalPayload;
import dev.matswuuu.beeswarm.payload.item.modifier.UpgradeItemModifierPayload;
import dev.matswuuu.beeswarm.util.I18n;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import static dev.matswuuu.beeswarm.item.modification.element.ItemModificationInventoryModal.wrap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UpgradeModifierModal extends GuiModal {

    ModifierLevelElement levelElement;
    StatsMask statsMask;
    HorizontalLayout itemLayout;
    Button upgradeButton;

    @NonFinal
    ItemModifier itemModifier;
    @NonFinal
    boolean pendingLoad;

    public UpgradeModifierModal(AbstractGuiScreen screen) {
        this.levelElement = new ModifierLevelElement();

        this.statsMask = new StatsMask();
        val statsBlock = wrap(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_UPGRADE_MODAL_STATS, statsMask);

        this.itemLayout = new HorizontalLayout()
                .setSpacing(10);
        val itemBlock = wrap(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_UPGRADE_MODAL_ITEMS, itemLayout);

        this.upgradeButton = new Button()
                .setButtonColor(ButtonColor.GREEN)
                .setSize(new V3(422, 38));
        NumberTextFormatter.addFormatter(upgradeButton.getTextElement());
        upgradeButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            upgradeButton.setActiveInstant(false);
            val payload = new UpgradeItemModifierPayload(itemModifier.getName());
            MessageService.get().sendJson(MessageChannel.UPGRADE_ITEM_MODIFIER, payload);
        });

        val contentLayout = new VerticalLayout()
                .setSpacing(14)
                .addChild(levelElement, statsBlock, itemBlock, upgradeButton);

        // Header
        val title = new Text(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_UPGRADE_MODAL_TITLE);
        val closeText = new CloseText(this);
        val header = new Container()
                .setSize(new V3(422, 16))
                .addChild(title, closeText);

        val rootElement = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(header, contentLayout);
        addChild(rootElement);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(screen) * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(screen) * (1 - 0.5 * progress)));
    }

    private double getScaleModal(AbstractGuiScreen screen) {
        return screen instanceof GuiScreenResize ? ((GuiScreenResize<?>) screen).getScaleModal() : 1;
    }

    public void load(OpenItemModifierUpgradeModalPayload payload) {
        val enoughItems = payload.getEnoughItems();
        itemLayout.clearChildren();
        for (val item : payload.getUpgradeItems()) {
            val element = new ItemElement(item);
            element.setEnough(enoughItems.contains(item.getName()));
            itemLayout.addChild(element);
        }

        val upgradeHoney = payload.getUpgradeHoney();
        upgradeButton.setText(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_UPGRADE_MODAL_UPGRADE, upgradeHoney));
        upgradeButton.setActiveInstant(payload.isCanUpgrade());

        open();
    }

    public void update(ItemModifier modifier) {
        this.itemModifier = modifier;
        if (itemModifier.getLevel() == itemModifier.getMaxLevel()) {
            close();
        }

        levelElement.setLevel(modifier.getLevel(), modifier.getMaxLevel());
        levelElement.setRarity(modifier.getRarity());
        statsMask.setStats(((StatItemModifier) modifier).getStats(), ItemModifier.STAT_MULTIPLIER);
    }

    public void preOpen(ItemModifier modifier) {
        if (pendingLoad) return;
        update(modifier);
        pendingLoad = true;

        upgradeButton.setActiveInstant(false);

        val payload = new RequestOpenItemModifierUpgradeModalPayload(modifier.getName());
        MessageService.get().sendJson(MessageChannel.REQUEST_OPEN_MODIFIER_UPGRADE_MODAL, payload);
    }

    @Override
    public void open() {
        pendingLoad = false;
        if (!isActive()) {
            super.open();
        }
    }

}
