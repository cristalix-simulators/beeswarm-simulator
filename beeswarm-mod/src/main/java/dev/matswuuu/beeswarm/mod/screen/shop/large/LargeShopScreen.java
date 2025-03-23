package dev.matswuuu.beeswarm.mod.screen.shop.large;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.event.screen.shop.large.PreOpenFullItemEvent;
import dev.matswuuu.beeswarm.mod.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.mod.screen.shop.ShopScreen;
import dev.matswuuu.beeswarm.mod.utils.ScreenUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.event.input.MouseWheelEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.math.V3;

import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class LargeShopScreen extends ShopScreen {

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

    final LargeShop shop;
    final Button backButton;
    final HorizontalLayout mainLayout;

    PreviewShopItemElement currentElement;
    boolean selected;
    boolean fullOpened;
    double elementsAlpha = 1;

    public LargeShopScreen(LargeShop shop) {
        this.shop = shop;

        mainLayout = new HorizontalLayout(10)
                .setAlign(Relative.CENTER)
                .setOrigin(Relative.LEFT);

        val elements = shop.getPreviewItems();
        for (val element : elements) {
            mainLayout.addChild(element);
            element.registerEvent(HoverEvent.class, event -> {
                if (!currentElement.equals(element)) return;
                element.smoothChangeColor(
                        (event.isHover() ? new Color("#451d13") : new Color("#3A170F")), 0.15);
            });
            element.registerEvent(MouseLeftClickEvent.class, event -> {
                if (element.equals(currentElement)) setSelected(true, 0.2);
                else if (element.getAlpha() > 0.05) scroll(element);
            });
        }

        mainLayout.registerEvent(PreTransformEvent.class, event -> {
            val layoutOffsetX = mainLayout.getOffset().getX();
            for (val child : mainLayout.getChilds()) {
                if (Animation.hasAnimation(child, "play") ||
                        (selected && child == currentElement)) continue;
                val offsetX = Math.abs(child.getOffset().getX() + layoutOffsetX);
                val progress = Math.max(1 - (offsetX / 1450D), 0);
                child.setScale(0.25 + 0.75 * progress).setAlpha(progress * elementsAlpha);
            }
        });

        registerEvent(MouseWheelEvent.class, event -> {
            if (!selected) scroll(event.getDWheel() <= 0 ? 1 : -1);
        });

        scroll(elements.get(0));

        rootElement = mainLayout;

        backButton = new Button(I18N.BEESWARM_SHOP_BUTTON_BACK_TEXT)
                .setButtonColor(ButtonColor.ORANGE)
                .setShadowSize(30)
                .setPos(new V3(0, -36))
                .setOriginAndAlign(Relative.BOTTOM)
                .setEnabled(false)
                .setHoverLayer(Long.MAX_VALUE);
        backButton.registerEvent(ButtonLeftActionEvent.class, event -> setSelected(false, 0.2));

        setHoverLayer(2);
        addChild(mainLayout, backButton);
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

    private void setSelected(boolean select, double duration) {
        if (selected == select ||
                Animation.hasAnimation(currentElement, "play") ||
                Animation.hasAnimation(mainLayout, "play") ||
                Animation.hasAnimation(mainLayout, "scroll") ||
                Animation.hasAnimation(this, "open-close")
        ) return;

        mainLayout.rescale();

        selected = select;
        if (selected && !fullOpened) {
            fullOpened = true;

            if (currentElement.isFullLoaded())
                new PreOpenFullItemEvent(shop, currentElement).call();
            else ModTransferManager.get().send(
                    ModTransferChannel.LARGE_SHOP_REQUEST_FULL, shop.getName(), currentElement.getName());
        } else {
            backButton.setEnabled(false);
            closeFull(currentElement.getFullShopItemElement(), duration);
        }
    }

    private void scroll(int side) {
        val elements = shop.getPreviewItems();
        val selectedIndex = Math.min(Math.max(
                elements.indexOf(currentElement) + side, 0), elements.size() - 1);
        scroll(elements.get(selectedIndex));
    }

    public void scroll(PreviewShopItemElement element) {
        if (fullOpened) return;
        this.currentElement = element;

        val layoutOffsetX = mainLayout.getOffset().getX();
        val needOffsetX = -element.getOffset().getX();
        val offsetDif = needOffsetX - layoutOffsetX;

        Animation.play(mainLayout, "scroll", 0.2, (e, progress) ->
                mainLayout.setOffsetX(layoutOffsetX + offsetDif * progress));
    }

    public void openPreview() {
        setSelected(false, 0);
        elementsAlpha = 1;
        super.open();
    }

    public void openFull(AbstractItemElement item) {
        addChild(item);
        Animation.play(item, "appear-hide", 0.2, (__, progress) -> item.setScale(progress));

        Animation.play(currentElement, "play", 0.2, (__, progress) -> {
            progress = 1 - progress;
            currentElement.setAlpha(progress);
            elementsAlpha = progress;
        }).onStop(__ -> {
            backButton.setEnabled(true);
            mainLayout.getChilds().forEach(e -> e.setEnabled(false));
        });
    }

    private void closeFull(FullShopItemElement item, double duration) {
        if (item != null) item.clearEventListeners(MouseLeftReleaseEvent.class);

        mainLayout.getChilds().forEach(e -> e.setEnabled(true));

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
