package dev.matswuuu.beeswarm.mod.reward;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.val;
import org.lwjgl.util.glu.GLU;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.event.element.LayoutRescaleEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.gl.GLUtils;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RewardScreen extends AnimatedGuiScreen<VerticalLayout> {

    public RewardScreen(String title, long honey, Map<String, Long> reward) {
        val scroll = new HorizontalScrollView<>(HorizontalLayout.class);
        val scrollLayout = scroll.getLayout()
                .setSpacing(14);
        scroll.getBar().setColor(Palette.WHITE_0);
        scroll.getHandle().setColor(Palette.WHITE_0);
        scrollLayout.registerEvent(LayoutRescaleEvent.class, event ->
                scroll.setSize(event.getElement().getSize()));

        if (honey > 0) {
            scroll.addChild(getItemElement("honey", honey, new ArrayList<>()));
        }
        for (val e : reward.entrySet()) {
            val itemName = e.getKey();
            val itemAmount = e.getValue();
            val item = BeanInjector.getInstance().get(ItemService.class).getItem(itemName);
            val itemElement = getItemElement(itemName, itemAmount, item.getCharacteristics());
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
