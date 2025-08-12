package dev.matswuuu.beeswarm.hive.slot.modal;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.bee.BeeData;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotMenu;
import dev.matswuuu.beeswarm.hive.slot.payload.BeeFeedModalLoadPayload;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.beeswarm.util.VipUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.InputTextUpdateEvent;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

import java.text.DecimalFormat;

import gg.cristalix.enginex.element.button.MaterialButton;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.input.Input;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeFeedModal extends GuiModal {

    private static final DecimalFormat FORMAT = new DecimalFormat("#,###.##");

    VerticalLayout rootElement;

    BeeData beeData;
    boolean vip;
    int treatBond;
    long giftedRequired;

    long selected = 1;

    public BeeFeedModal(HiveSlotMenu menu) {
        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                rootElement.setScale(menu.getScaleModal() * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                rootElement.setScale(menu.getScaleModal() * (1 - 0.5 * progress)));
    }

    private String getAmountSelected() {
        return I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_BEE_LEVEL_UP_AMOUNT_SELECTED, selected);
    }

    private String getBondPerTreat() {
        return I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_BEE_LEVEL_UP_BOND_PER_TREAT, treatBond);
    }

    private String getLevelUp() {
        val level = BeeUtil.BOND_PER_LEVEL.floorEntry(beeData.getBond() + treatBond * selected).getValue();
        val up = VipUtil.get(vip, level - beeData.getLevel());
        return I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_BEE_LEVEL_UP_BEE_LEVEL_UP, up);
    }

    private String getBondUp() {
        val bond = beeData.getBond();
        val beeBond = VipUtil.get(vip, bond);
        val up = VipUtil.get(vip, bond + treatBond * selected);
        return I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_BEE_LEVEL_UP_BEE_BOND_UP, beeBond, up);
    }

    private String getGiftedChance() {
        double chance;
        if (giftedRequired == -1) {
            chance = 0;
        } else {
            chance = Math.min(100, selected / (double) giftedRequired * 100);
        }

        val formattedChance = VipUtil.get(vip, FORMAT.format(chance) + "%");
        return I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_BEE_LEVEL_UP_BEE_GIFTED_CHANCE, formattedChance);
    }

    private void update(VerticalLayout textLayout) {
        val free = CollectionUtils.listOf(
                getAmountSelected(),
                getBondPerTreat()
        );
        val vip = CollectionUtils.listOf(
                getLevelUp(),
                getBondUp()
        );
        if (!beeData.isGifted()) vip.add(getGiftedChance());

        textLayout.clearChildren();
        for (val text : free) {
            val textElement = NumberTextFormatter.newText(text);
            textLayout.addChild(textElement);
        }

        for (val text : vip) {
            val textElement = NumberTextFormatter.newText(text);
            VipUtil.setVipTooltip(textElement);
            textLayout.addChild(textElement);
        }
    }

    public V3 getMax(V3 first, V3 second) {
        return first.getX() > second.getX() ? first : second;
    }

    public void load(BeeFeedModalLoadPayload payload) {
        this.beeData = payload.getBeeData();
        this.vip = payload.isVip();
        this.treatBond = payload.getTreatBond();
        this.giftedRequired = payload.getGiftedRequired();
        this.selected = 1;

        clearChildren();

        val textLayout = new VerticalLayout()
                .setSpacing(8);

        val input = new Input()
                .setPlaceholder(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_BEE_LEVEL_UP_AMOUNT_INPUT)
                .setFilter(Input.NUMBERS_FILTER)
                .setSize(new V3(344, 34));

        val total = payload.getTotalItem();
        input.registerEvent(InputTextUpdateEvent.class, event -> {
            val text = event.getText();
            if (text.startsWith("0")) event.setText("1");

            selected = Math.max(1, text.isEmpty() ? 1 : Long.parseLong(text));
            if (selected > total) {
                input.playFailAnimation();
                selected = total;
                event.setText(String.valueOf(selected));
            }

            update(textLayout);
        });

        input.setText(String.valueOf(1));

        val layout = new VerticalLayout()
                .setSpacing(14)
                .addChild(textLayout, input);

        val confirmButton = new MaterialButton(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_BEE_LEVEL_UP_CONFIRM)
                .setButtonColor(ButtonColor.GREEN);
        confirmButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            close();
            ModTransferManager.get().send(
                    MessageChannel.HIVE_SLOT_ITEM_USE, payload.getBeeIndex(), payload.getItemName(), selected);
        });
        val backButton = new MaterialButton(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_MODAL_BEE_LEVEL_UP_BACK)
                .setButtonColor(ButtonColor.RED);
        backButton.registerEvent(ButtonLeftActionEvent.class, event -> close());

        val buttonSize = getMax(confirmButton.getSize(), backButton.getSize());
        confirmButton.setSize(buttonSize);
        backButton.setSize(buttonSize);

        val buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(confirmButton, backButton);

        rootElement = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setSize(layout.getSize())
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(layout, buttonLayout);

        addChild(rootElement);

        update(textLayout);
        open();
    }

}
