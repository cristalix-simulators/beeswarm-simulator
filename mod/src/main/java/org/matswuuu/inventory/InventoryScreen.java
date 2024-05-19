package org.matswuuu.inventory;


import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.elements.Confirmation;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.notification.Notification;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.*;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryScreen extends GuiScreen {

    public static final int key = Keyboard.KEY_E;

    AbstractElement useItemLabel = new Text("beeswarm.inventory.use")
            .setScale(new V3(1.1, 1.1))
            .setPos(new V3(0, 30))
            .setOriginAndAlign(Relative.BOTTOM_LEFT)
            .setEnabled(false);
    AbstractElement repeatItemLabel = new Text("beeswarm.inventory.autouse")
            .setScale(new V3(1.1, 1.1))
            .setPos(new V3(0, 50))
            .setOriginAndAlign(Relative.BOTTOM_LEFT)
            .setEnabled(false);
    Flex itemFlex = new Flex(LayoutPriority.HORIZONTAL, 600, 10);
    AbstractElement notificationLayout = new VerticalLayout(10);
    AbstractElement bgRectangle = new CarvedRectangle(2)
            .setSize(new V3(635, 420))
            .setColor(Palette.GREY_DARK.alpha(0.3))
            .setOriginAndAlign(Relative.CENTER);

    public InventoryScreen() {
        val label = new Text("beeswarm.inventory.name")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val itemScroll = new VerticalScrollView<>()
                .setDisableBarOnInactive(true)
                .setSize(new V3(600, 400))
                .setPos(new V3(10, 10))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.TOP)
                .addChild(itemFlex);

        val notificationScroll = new VerticalScrollView<>()
                .setDisableBarOnInactive(true)
                .setSize(new V3(310, 600))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(notificationLayout);
        val notificationText = new Text("beeswarm.inventory.notificationtoggle")
                .setOriginAndAlign(Relative.LEFT);
        val notificationToggle = new Toggle();
        notificationToggle.setSize(new V3(40, 30))
                .setOriginAndAlign(Relative.RIGHT);
        notificationToggle.onToggle((e, state) -> {
            if (state) {
                val clip = Animation.play(notificationScroll, "play", 0.3, EasingFunc.EASE_IN_BACK, (e1, p) ->
                        e1.getPos().setX(450 * p));
                clip.onComplete(e1 -> e1.setEnabled(false));
            } else {
                notificationScroll.setEnabled(true);
                Animation.play(notificationScroll, "play", 0.3, EasingFunc.EASE_OUT_BACK, (e1, progress) ->
                        e1.getPos().setX(450 * (1 - progress)));
            }
        });
        val notificationToggleContainer = new Container()
                .setSize(new V3(310, 100))
                .setPos(new V3(-10, -80))
                .setOriginAndAlign(Relative.TOP)
                .addChild(notificationText, notificationToggle);;
        val container = new Container()
                .setScale(new V3(1.3, 1.3))
                .setSize(new V3(310, 600))
                .setPos(new V3(-10, 30))
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(notificationToggleContainer, notificationScroll);

        bgRectangle.addChild(label, useItemLabel, repeatItemLabel, itemScroll);
        addChild(bgRectangle, container);
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if ((code == 1) || (code == key)) {
            close();
        } else {
            val focusedElement = Enginex.getHoverController().getFocusedElement();
            if (focusedElement != null) focusedElement.keyPress(code);
        }
    }

    public void open(List<InventoryItem> items, List<Notification> notifications) {
        itemFlex.clearChilds();
        for (val item : items)
            itemFlex.addChild(createItemRect(item));

        notificationLayout.clearChilds();
        for (val notification : notifications)
            notificationLayout.addChild(notification);

        super.open();
        Animation.play(bgRectangle, "show", 0.2, (e1, progress) -> {
            val scale = 0.75 + 0.25 * progress;

            bgRectangle.setAlpha(progress).getScale().set(scale);
        });
    }

    private AbstractElement createItemRect(InventoryItem item) {
        val text = new Text(Utils.formatNumber(item.getAmount()))
                .setOriginAndAlign(Relative.CENTER);

        val textRectangle = new CarvedRectangle(2, 0)
                .setSize(new V3(110, 30))
                .setColor(Palette.BLACK.alpha(0.55))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(text);

        val tooltip = TooltipData.builder()
                .title(item.getLocalizedName())
                .linesArray(item.getDescription())
                .autoSkip(400)
                .build();

        val name = item.getName();
        val image = (Image) new Image("mcpatcher/cit/" + name + ".png")
                .setSize(new V3(80, 80))
                .setPos(new V3(0, 7))
                .setOriginAndAlign(Relative.TOP)
                .setTooltip(tooltip);

        val itemRectangle = (CarvedRectangle) new CarvedRectangle(4, 0)
                .setOutlineColor(Palette.GREY_LIGHT)
                .setSize(new V3(110, 125))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(image, textRectangle);

        image.onHover((e, state) -> itemRectangle.setOutline(state ? 2 : 0));

        if (item.isUsable()) {
            image.onLeftClick(e ->
                new Confirmation(a -> new AdvancedModTransfer()
                        .writeString(name)
                        .send("bss:usable_activate"),
                        "beeswarm.inventory.use2").open()
            );

            image.onHover((e, state) -> {
                useItemLabel.setEnabled(state);

                Animation.play(useItemLabel, "show", 0.2, (e1, progress) -> {
                    val scale = 0.75 + 0.25 * progress;

                    useItemLabel.setAlpha(progress).getScale().set(scale);
                });
            });
        }
        if (item.isRepeatable()) {
            itemRectangle.setOutline(2);
            itemRectangle.setOutlineColor(item.isEnabled() ?
                    Palette.GREEN_LIGHT.alpha(0.62) : Palette.RED.alpha(0.62));

            image.onRightClick(e -> {
                item.setEnabled(!item.isEnabled());

                new AdvancedModTransfer()
                        .writeString(name)
                        .send("bss:repeatable_item");

                close();
            });

            image.onHover((e, state) -> {
                useItemLabel.setEnabled(state);
                repeatItemLabel.setEnabled(state);

                Animation.play(useItemLabel, "show", 0.2, (e1, progress) -> {
                    val scale = 0.75 + 0.25 * progress;

                    useItemLabel.setAlpha(progress).getScale().set(scale);
                    repeatItemLabel.setAlpha(progress).getScale().set(scale);
                });
            });
        }

        return itemRectangle;
    }

    @Override
    public void close() {
        val clip = Animation.play(bgRectangle, "close", 0.15, (e, progress) -> {
            val alpha = 1 - progress;
            val scale = 1 - 0.3 * progress;

            e.setAlpha(alpha).getScale().set(scale);
        });

        clip.onComplete(element -> super.close());
    }

}
