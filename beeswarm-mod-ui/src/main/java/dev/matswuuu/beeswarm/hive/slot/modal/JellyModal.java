package dev.matswuuu.beeswarm.hive.slot.modal;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.element.AmountInput;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotMenu;
import dev.matswuuu.beeswarm.tutorial.TutorialHintElement;
import dev.matswuuu.beeswarm.tutorial.TutorialModal;
import dev.matswuuu.beeswarm.tutorial.TutorialSequence;
import dev.matswuuu.beeswarm.tutorial.TutorialService;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.element.selector.Toggle;
import gg.cristalix.enginex.event.element.ButtonActionEvent;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Arrays;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class JellyModal extends TutorialModal {

    private static final String HINT_ID = "jelly-modal";
    private static final Rarity[] POSSIBLE_RARITIES = {
            Rarity.RARE,
            Rarity.EPIC,
            Rarity.LEGENDARY,
            Rarity.MYTHIC
    };

    TutorialSequence tutorialSequence = new TutorialSequence(HINT_ID);

    AmountInput amountInput;
    DropDownList rarityDropList;
    Toggle giftednessToggle;

    String itemName;
    int beeIndex;

    public JellyModal(HiveSlotMenu menu) {
        val settingsLayout = setupSettingsLayout();
        val inputLayout = setupInputLayout();
        val buttonLayout = setupButtonLayout();

        val root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(settingsLayout, inputLayout, buttonLayout);
        addChild(root);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                root.setScale(menu.getScaleModal() * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                root.setScale(menu.getScaleModal() * (1 - 0.5 * progress)));
        init();
    }

    @Override
    public TutorialSequence getTutorialSequence() {
        return tutorialSequence;
    }

    private VerticalLayout setupSettingsLayout() {
        val rarityText = new Text(I18N.BEESWARM_HIVE_SLOT_MENU_SELECTED_RARITY)
                .setOriginAndAlign(Relative.LEFT);
        val names = Arrays.stream(POSSIBLE_RARITIES)
                .map(Rarity::getLocalizedName)
                .toArray(String[]::new);
        rarityDropList = new DropDownList(names)
                .setIgnoreSelectedElement(true)
                .setOriginAndAlign(Relative.RIGHT);
        rarityDropList.registerEvent(DropDownListSelectEvent.class, event -> {
            val rarity = POSSIBLE_RARITIES[event.getIndex()];
            val rarityTooltip = TooltipData.builder()
                    .linesArray(I18n.of(I18N.BEESWARM_HIVE_SLOT_MENU_USE_UNTIL_RARITY, rarity.getLocalizedName()))
                    .autoSkip(400)
                    .build();
            rarityText.setTooltip(rarityTooltip);
        });
        rarityDropList.setSelected(0, true);
        val rarityContainer = new Container()
                .setSize(new V3(390, 38))
                .addChild(rarityText, rarityDropList);
        val rarityTutorial = new TutorialHintElement(rarityContainer)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_JELLY_HINT_RARITY)
                .setTextOriginAndAlign(Relative.LEFT, Relative.RIGHT);
        tutorialSequence.addHint(rarityTutorial);

        val giftednessTooltip = TooltipData.builder()
                .linesArray(I18N.BEESWARM_HIVE_SLOT_MENU_USE_UNTIL_GIFTED)
                .autoSkip(400)
                .build();
        val giftednessText = new Text(I18N.BEESWARM_HIVE_SLOT_MENU_GIFTED)
                .setOriginAndAlign(Relative.LEFT)
                .setTooltip(giftednessTooltip);
        giftednessToggle = new Toggle()
                .setOriginAndAlign(Relative.RIGHT);
        val giftednessContainer = new Container()
                .setSize(new V3(390, 38))
                .addChild(giftednessText, giftednessToggle);
        val giftednessTutorial = new TutorialHintElement(giftednessContainer)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_JELLY_HINT_GIFTEDNESS)
                .setTextOriginAndAlign(Relative.LEFT, Relative.RIGHT);
        tutorialSequence.addHint(giftednessTutorial);

        val settingsText = new Text(I18N.BEESWARM_HIVE_SLOT_MENU_SETTINGS);
        val layout = new VerticalLayout()
                .setInset(14)
                .setSpacing(8)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(rarityTutorial, giftednessTutorial);
        return new VerticalLayout()
                .setSpacing(10)
                .addChild(settingsText, layout);
    }

    private VerticalLayout setupInputLayout() {
        amountInput = new AmountInput();
        amountInput.setSize(new V3(390 - 38 * 2, 38))
                .setOriginAndAlign(Relative.CENTER);
        val amountText = new Text(I18N.BEESWARM_HIVE_SLOT_MENU_AMOUNT);
        val layout = new CarvedRectangle()
                .setSize(new V3(390 + 28, 38 + 14 * 2))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(amountInput);

        val amountTutorial = new TutorialHintElement(layout)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_JELLY_HINT_AMOUNT)
                .setTextOriginAndAlign(Relative.LEFT, Relative.RIGHT);
        tutorialSequence.addHint(amountTutorial);

        return new VerticalLayout()
                .setSpacing(10)
                .addChild(amountText, amountTutorial);
    }

    private HorizontalLayout setupButtonLayout() {
        val confirmButton = new Button(I18N.BEESWARM_HIVE_SLOT_MENU_CONFIRM)
                .setButtonColor(ButtonColor.GREEN)
                .setSize(new V3(188, 38));
        confirmButton.registerEvent(ButtonActionEvent.class, event -> {
            val amount = amountInput.getAmount();
            if (amount < 1) {
                amountInput.playFailAnimation();
                return;
            }

            val rarity = POSSIBLE_RARITIES[rarityDropList.getSelected().getIndex()];
            val giftedness = giftednessToggle.getStatus() == Toggle.Status.ON ||
                    giftednessToggle.getStatus() == Toggle.Status.MIDDLE;
            ModTransferManager.get().send(MessageChannel.HIVE_SLOT_ITEM_USE,
                    beeIndex,
                    itemName,
                    amount,
                    rarity.name(),
                    giftedness
            );
            close();
        });
        val cancelButton = new Button(I18N.BEESWARM_HIVE_SLOT_MENU_CANCEL)
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(188, 38));
        cancelButton.registerEvent(ButtonActionEvent.class, event -> close());

        val confirmTutorial = new TutorialHintElement(confirmButton)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_JELLY_HINT_BUTTON)
                .setTextOriginAndAlign(Relative.TOP, Relative.BOTTOM);
        tutorialSequence.addHint(confirmTutorial);

        return new HorizontalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(confirmTutorial, cancelButton);
    }

    public void open(String itemName, int beeIndex, long totalItems, boolean certainlyGifted) {
        this.itemName = itemName;
        this.beeIndex = beeIndex;

        amountInput.setMax(totalItems);
        amountInput.setAmount(Math.min(totalItems, amountInput.getAmount()));

        if (certainlyGifted) {
            giftednessToggle.setActive(false)
                    .setEnableMiddleStatus(true)
                    .setStatusInstant(Toggle.Status.MIDDLE);
        } else {
            giftednessToggle.setActive(true)
                    .setEnableMiddleStatus(false);
            if (giftednessToggle.getStatus() == Toggle.Status.MIDDLE) {
                giftednessToggle.setStatus(Toggle.Status.OFF);
            }
        }

        if (!TutorialService.get().hasRead(HINT_ID)) {
            tutorialSequence.next();
        }

        open();
    }

}
