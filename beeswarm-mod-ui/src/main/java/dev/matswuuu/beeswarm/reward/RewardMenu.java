package dev.matswuuu.beeswarm.reward;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.rare.Rarifiable;
import dev.matswuuu.beeswarm.data.reward.GivenReward;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.beeswarm.data.Describable;
import dev.matswuuu.beeswarm.item.inventory.InventoryItemElement;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.List;

import gg.cristalix.enginex.element.button.MaterialButton;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.type.HorizontalScrollView;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;

public class RewardMenu extends AnimatedGuiScreen<VerticalLayout> {

    public RewardMenu(String title, List<GivenReward> rewards) {
        val scroll = new HorizontalScrollView<>(HorizontalLayout.class);
        val scrollLayout = scroll.getLayout()
                .setSpacing(14);
        scroll.getBar().setColor(Palette.WHITE_0);
        scroll.getHandle().setColor(Palette.WHITE_0);
        scrollLayout.registerEvent(LayoutRescaleEvent.class, event ->
                scroll.setSize(event.getElement().getSize()));

        for (val reward : rewards) {
            val element = getRewardElement(reward);
            scroll.addChild(element);
        }

        val titleText = new Text(title)
                .setScale(1.36)
                .setOriginAndAlign(Relative.TOP);
        rootElement = new VerticalLayout()
                .setSpacing(48)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleText, scroll);

        val closeButton = new MaterialButton(I18N.BEESWARM_ELEMENT_SCREEN_REWARD_RECEIVED_CLOSE_BUTTON)
                .setButtonColor(ButtonColor.RED)
                .setPos(new V3(0, -48))
                .setOriginAndAlign(Relative.BOTTOM)
                .setHoverLayer(2);
        closeButton.registerEvent(ButtonLeftActionEvent.class, event -> close());

        addChild(rootElement, closeButton);
    }

    private String getTexture(GivenReward reward) {
        val data = reward.getData();
        if (data instanceof AbstractItem) {
            return ((AbstractItem) data).getTexture();
        }

        return reward.getName();
    }

    private Button getRewardElement(GivenReward reward) {
        val amountText = NumberTextFormatter.newText(String.format("num(%s)", reward.getAmount()))
                .setOriginAndAlign(Relative.CENTER);

        val textRectangle = new CarvedRectangle()
                .setOutline(0)
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(106, 36))
                .setPos(new V3(0, -2))
                .setColor(Palette.BLACK_28)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(amountText)
                .setInteractive(false);

        val image = new Image()
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP)
                .setInteractive(false);
        ImageUtil.setTexture(image, getTexture(reward));

        val button = new Button()
                .setButtonColor(ButtonColor.GREY_62)
                .setSize(new V3(110, 118))
                .addChild(image, textRectangle);

        val data = reward.getData();
        if (data instanceof Describable) {
            val describable = (Describable) data;
            button.registerEvent(PreRenderEvent.class, event -> {
                val localizedName = describable.getLocalizedName();
                val description = describable.getDescription();
                val characteristics =  describable.getCharacteristics();
                if (button.isHover()) {
                    ItemTooltip._update(localizedName, characteristics, description);
                }
            });
        }
        if (data instanceof Rarifiable) {
            val rarifiable = (Rarifiable) data;
            val outlineColor = InventoryItemElement.getRarityColor(rarifiable._getRarity());
            button.setOutlineGradientColor(outlineColor)
                    .setOutlineGradientHeight(0.4);
        }

        return button;
    }

}
