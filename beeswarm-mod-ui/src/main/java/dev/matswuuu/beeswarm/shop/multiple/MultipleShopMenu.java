package dev.matswuuu.beeswarm.shop.multiple;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.OutlineButton;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.shop.ProductElement;
import dev.matswuuu.beeswarm.shop.ShopMenu;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import dev.xdark.clientapi.gui.Screen;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.event.input.MouseWheelEvent;
import gg.cristalix.enginex.event.tick.PreTransformEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.Color;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class MultipleShopMenu extends GuiScreen {

    private static final String ALL = "all";
    private static final Set<Integer> OPEN_KEYS = CollectionUtils.setOf(
        Keyboard.KEY_SPACE,
        Keyboard.KEY_RETURN
    );
    private static final Set<Integer> RIGHT_KEYS = CollectionUtils.setOf(
            Keyboard.KEY_W,
            Keyboard.KEY_D,
            Keyboard.KEY_UP,
            Keyboard.KEY_RIGHT
    );
    private static final Set<Integer> LEFT_KEYS = CollectionUtils.setOf(
            Keyboard.KEY_A,
            Keyboard.KEY_S,
            Keyboard.KEY_DOWN,
            Keyboard.KEY_LEFT
    );
    private static final ButtonColor YELLOW_TRANSPARENT = ButtonColor.createColor(
            "YELLOW_TRANSPARENT",
            new Color("#FFA900"),
            new Color("#D69100"),
            new Color("#FFA900"),
            new Color("#b07700")
    );

    final List<PreviewProductElement> previewElements = new ArrayList<>();

    final HorizontalLayout itemLayout;
    final Button backButton;
    final HorizontalLayout typeLayout;

    PreviewProductElement currentElement;
    boolean selected;
    boolean fullOpened;
    double elementsAlpha = 1;
    String selectedType = ALL;

    public MultipleShopMenu(List<ShopProduct> products) {
        itemLayout = new HorizontalLayout()
                .setSpacing(10)
                .setAlign(Relative.CENTER)
                .setOrigin(Relative.LEFT);

        val types = new LinkedHashSet<String>();
        for (val product : products) {
            val previewElement = new PreviewProductElement(product);
            previewElements.add(previewElement);

            itemLayout.addChild(previewElement);
            types.add(previewElement.getProduct().getCategory());

            previewElement.registerEvent(HoverEvent.class, event -> {
                if (!currentElement.equals(previewElement)) return;
                previewElement.smoothChangeColor(
                        (event.isHover() ? new Color("#451d13") : new Color("#3A170F")), 0.15);
            });
            previewElement.registerEvent(MouseLeftClickEvent.class, event -> {
                if (previewElement.equals(currentElement)) setSelected(true, 0.2);
                else if (previewElement.getAlpha() > 0.05) scroll(previewElement);
            });
        }

        val allTypeButton = getTypeButton(ALL);
        typeLayout = new HorizontalLayout()
                .setPos(new V3(0, 72))
                .setSpacing(14)
                .setOriginAndAlign(Relative.TOP)
                .addChild(allTypeButton);
        for (val type : types) {
            if (type != null && !type.isEmpty()) {
                typeLayout.addChild(getTypeButton(type));
            }
        }
        typeLayout.setEnabled(typeLayout.getChildCount() > 2);
        allTypeButton.mouseRelease(0);

        itemLayout.registerEvent(PreTransformEvent.class, event -> {
            val layoutOffsetX = itemLayout.getOffset().getX();
            for (val child : itemLayout.getChildren()) {
                if (Animation.hasAnimation(child, "play") ||
                        (selected && child.equals(currentElement)) || !child.isEnabled()) continue;
                val offsetX = Math.abs(child.getOffset().getX() + layoutOffsetX);
                val progress = Math.max(1 - (offsetX / 1450D), 0);
                child.setScale(0.25 + 0.75 * progress).setAlpha(progress * elementsAlpha);
            }
        });

        registerEvent(MouseWheelEvent.class, event -> {
            if (!selected) scroll(event.getDWheel() <= 0 ? 1 : -1);
        });

        scroll(previewElements.get(0));

        backButton = new Button(I18N.BEESWARM_SHOP_BUTTON_BACK_TEXT)
                .setButtonColor(ButtonColor.ORANGE)
                .setShadowSize(30)
                .setPos(new V3(0, -36))
                .setOriginAndAlign(Relative.BOTTOM)
                .setEnabled(false)
                .setHoverLayer(Long.MAX_VALUE);
        backButton.registerEvent(ButtonLeftActionEvent.class, event -> setSelected(false, 0.2));

        setHoverLayer(2);
        addChild(itemLayout, typeLayout, backButton);
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == Keyboard.KEY_ESCAPE && !selected) close();
        else if (code == Keyboard.KEY_ESCAPE) setSelected(false, 0.2);
        else if (OPEN_KEYS.contains(code)) setSelected(true, 0.2);
        else if (RIGHT_KEYS.contains(code) && !selected) scroll(1);
        else if (LEFT_KEYS.contains(code) && !selected) scroll(-1);
        else super.keyTyped(screen, c, code);
    }

    private Button getTypeButton(String type) {
        val typeTooltip = TooltipData.builder()
                .autoSkip(400)
                .title(String.format(I18NPattern.ITEM_TYPE_TITLE_PATTERN, type))
                .linesArray(String.format(I18NPattern.ITEM_TYPE_DESCRIPTION_PATTERN, type))
                .build();
        val typeImage = new Image()
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        ImageUtil.setTexture(typeImage, type);
        val typeButton = new OutlineButton(YELLOW_TRANSPARENT)
                .setId(type + "-item-type")
                .setSize(new V3(64, 64))
                .setOutlineColor(new Color("#FFA900"))
                .addChild(typeImage)
                .setTooltip(typeTooltip);

        typeButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            getElementById(selectedType + "-item-type", AbstractButton.class).setActive(true);
            selectedType = type;
            getElementById(selectedType + "-item-type", AbstractButton.class).setActive(false);

            for (val previewElement : previewElements) {
                previewElement.setEnabled(selectedType.equals(ALL) ||
                        previewElement.getProduct().getCategory().equals(selectedType));
            }

            scroll(0);
        });

        return typeButton;
    }

    private void setSelected(boolean select, double duration) {
        if (selected == select ||
                Animation.hasAnimation(currentElement, "play") ||
                Animation.hasAnimation(itemLayout, "play") ||
                Animation.hasAnimation(itemLayout, "scroll") ||
                Animation.hasAnimation(this, "open-close")
        ) return;

        itemLayout.rescale();

        selected = select;
        if (selected && !fullOpened) {
            fullOpened = true;

//            if (currentElement.isFullLoaded())
//                new PreOpenFullItemEvent(shop, currentElement).call();
//            else ModTransferManager.get().send(
//                    MessageChannel.LARGE_SHOP_REQUEST_FULL, shop.getName(), currentElement.getName());
        } else {
            typeLayout.setEnabled(typeLayout.getChildCount() > 2);
            backButton.setEnabled(false);
            closeFull(currentElement.getFullShopItemElement(), duration);
        }
    }

    private void scroll(int side) {
        val elements = previewElements.stream()
                .filter(AbstractElement::isEnabled)
                .collect(Collectors.toList());
        val selectedIndex = Math.min(Math.max(elements.indexOf(currentElement) + side, 0), elements.size() - 1);
        scroll(elements.get(selectedIndex));
    }

    public void scroll(PreviewProductElement element) {
        if (fullOpened) return;
        this.currentElement = element;

        val layoutOffsetX = itemLayout.getOffset().getX();
        val needOffsetX = -element.getOffset().getX();
        val offsetDif = needOffsetX - layoutOffsetX;

        itemLayout.setOffsetX(layoutOffsetX + offsetDif);
//        Animation.play(itemLayout, "scroll", 0.2, (e, progress) ->
//                itemLayout.setOffsetX(layoutOffsetX + offsetDif * progress));
    }

    public void openPreview() {
        setSelected(false, 0);
        elementsAlpha = 1;
        super.open();
    }

    public void openFull(ProductElement item) {
        addChild(item);
        Animation.play(item, "appear-hide", 0.2, (__, progress) -> item.setScale(progress));

        typeLayout.setEnabled(false);

        Animation.play(currentElement, "play", 0.2, (__, progress) -> {
            progress = 1 - progress;
            currentElement.setAlpha(progress);
            elementsAlpha = progress;
        }).onStop(__ -> {
            backButton.setEnabled(true);
            itemLayout.getChildren().forEach(e -> e.setEnabled(false));
        });
    }

    private void closeFull(FullShopItemElement item, double duration) {
        if (item != null) item.clearEventListeners(MouseLeftReleaseEvent.class);

        for (val previewElement : previewElements) {
            previewElement.setEnabled(selectedType.equals(ALL) ||
                    previewElement.getProduct().getCategory().equals(selectedType));
        }

        Animation.play(currentElement, "play", duration, (__, progress) -> {
            if (item != null) item.setScale(1 - progress);

            currentElement.setAlpha(progress);
            elementsAlpha = progress;
        }).onStop(__ -> {
            fullOpened = false;
            removeChild(item);
        });
    }

}
