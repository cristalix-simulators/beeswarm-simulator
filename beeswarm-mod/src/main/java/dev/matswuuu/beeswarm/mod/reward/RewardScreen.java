package dev.matswuuu.beeswarm.mod.reward;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.MaterialButton;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.type.HorizontalScrollView;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Rectangle;

public class RewardScreen extends AnimatedGuiScreen<VerticalLayout> {

    public RewardScreen(String title, Map<String, GivenReward> items) {
        val scroll = new HorizontalScrollView<>(HorizontalLayout.class);
        val scrollLayout = scroll.getLayout()
                .setSpacing(14);
        scroll.getBar().setColor(Palette.WHITE_0);
        scroll.getHandle().setColor(Palette.WHITE_0);
        scrollLayout.registerEvent(LayoutRescaleEvent.class, event ->
                scroll.setSize(event.getElement().getSize()));

        val honey = items.get("HONEY");
        if (honey != null) {
            scroll.addChild(getItemElement("honey", honey.getAmount(), new ArrayList<>()));
        }
        val itemService = BeanInjector.getInstance().get(ItemService.class);
        for (val e : items.entrySet()) {
            val itemName = e.getKey();
            val givenItem = e.getValue();
            val item = itemService.getItem(itemName);
            if (item == null) continue;

            val itemElement = getItemElement(itemName, givenItem.getAmount(), item.getCharacteristics());
            scroll.addChild(itemElement);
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

    private Button getItemElement(String itemName, long itemAmount, List<String> characteristics) {
        val amountText = new Text(String.format("num(%s)", itemAmount));
        amountText.setOriginAndAlign(Relative.CENTER)
                .addFormatter(NumberTextFormatter.numberFormatter(amountText));

        val textRectangle = new CarvedRectangle()
                .setOutline(0)
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(106, 36))
                .setPos(new V3(0, -2))
                .setColor(Palette.BLACK_28)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(amountText)
                .setInteractive(false);

        val image = new Image(itemName)
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP)
                .setInteractive(false);

        val button = new Button()
                .setButtonColor(ButtonColor.GREY_62)
                .setSize(new V3(110, 118))
                .addChild(image, textRectangle);

        val tooltip = ItemTooltip.of(
                itemName,
                characteristics,
                String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, itemName)
        );
        button.registerEvent(PreRenderEvent.class, event -> {
            if (button.isHover()) {
                tooltip.updateTooltipPosition(GLUtils.getMousePos());
            }
        });

        return button;
    }

}
