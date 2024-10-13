package dev.matswuuu.beeswarm.mod.screen.shop.large;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.event.screen.shop.large.PreOpenFullItemEvent;
import dev.matswuuu.beeswarm.mod.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.mod.utils.ScreenUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.GuiScreen;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.event.input.MouseWheelEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;

import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class LargeShopScreen extends GuiScreen {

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
    final HorizontalLayout mainLayout;

    PreviewShopItemElement currentElement;
    boolean selected;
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
                        (event.isHover() ? Palette.GREY_MIDDLE : Palette.GREY_DARK).alpha(0.28), 0.15);
            });
            element.registerEvent(MouseLeftClickEvent.class, event -> {
                if (element.equals(currentElement)) setSelected(true);
                else if (element.getAlpha() > 0.05) scroll(element);
            });
        }

        mainLayout.registerEvent(PreTransformEvent.class, event -> {
            var layoutOffsetX = mainLayout.getOffset().getX();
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

        val backgroundImage = new Image("shop")
                .setId("background-image")
                .setSize(ScreenUtil.getScreenSize())
                .setOriginAndAlign(Relative.CENTER)
                .addChild(mainLayout);

        setHoverLayer(2);
        addChild(backgroundImage);
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == Keyboard.KEY_ESCAPE && !selected) close();
        else if (code == Keyboard.KEY_ESCAPE) setSelected(false);
        else if (OPEN_KEYS.contains(code)) setSelected(true);
        else if (RIGHT_KEYS.contains(code) && !selected) scroll(1);
        else if (LEFT_KEYS.contains(code) && !selected) scroll(-1);
        else super.keyTyped(screen, c, code);
    }

    private void setSelected(boolean select) {
        if (selected == select ||
                Animation.hasAnimation(currentElement, "play") ||
                Animation.hasAnimation(mainLayout, "play") ||
                Animation.hasAnimation(mainLayout, "scroll") ||
                Animation.hasAnimation(this, "open-close")
        ) return;

        selected = select;
        if (selected) {
            if (currentElement.isFullLoaded())
                new PreOpenFullItemEvent(shop, currentElement).call();
            else ModTransferManager.get().send(
                    ModTransferChannel.LARGE_SHOP_REQUEST_FULL, shop.getName(), currentElement.getName());
        } else {
            closeFull(currentElement.getFullShopItemElement());
        }

        mainLayout.rescale();
    }

    private void scroll(int side) {
        val elements = shop.getPreviewItems();
        val selectedIndex = Math.min(Math.max(elements.indexOf(currentElement) + side, 0), elements.size() - 1);
        scroll(elements.get(selectedIndex));
    }

    public void scroll(PreviewShopItemElement element) {
        this.currentElement = element;
        val layoutOffsetX = mainLayout.getOffset().getX();
        val needOffsetX = -element.getOffset().getX();
        val offsetDif = needOffsetX - layoutOffsetX;

        Animation.play(mainLayout, "scroll", 0.2, (e, progress) ->
                mainLayout.setOffsetX(layoutOffsetX + offsetDif * progress));
    }

    public void openPreview() {
        setSelected(false);
        super.open();
        if (!Animation.hasAnimation(this, "open-close")) {
            Animation.play(this, "open-close", 0.2, (element, progress) -> setAlpha(progress));
        }
    }

    public void openFull(AbstractItemElement item) {
        getElementById("background-image").addChild(item);
        Animation.play(item, "appear-hide", 0.2, (__, progress) -> item.setScale(progress));

        var back = item.getElementById("back-button", Text.class);
        back.registerEvent(MouseLeftReleaseEvent.class, __ -> setSelected(false));

        Animation.play(currentElement, "play", 0.2, (__, progress) -> {
            progress = 1 - progress;
            currentElement.setAlpha(progress);
            elementsAlpha = progress;
        });
    }

    private void closeFull(FullShopItemElement item) {
        Animation.play(item, "appear-hide", 0.2, (__, progress) -> {
            if (item != null) item.setScale(1 - progress);
        }).onComplete(__ -> getElementById("background-image").removeChild(item));
        if (item != null) item.clearEventListeners(MouseLeftReleaseEvent.class);

        Animation.play(currentElement, "play", 0.2, (__, progress) -> {
            currentElement.setAlpha(progress);
            elementsAlpha = progress;
        });
    }

    @Override
    public void close() {
        if (!Animation.hasAnimation(this, "open-close")) {
            Animation.play(this, "open-close", 0.2, (element, progress) ->
                    setAlpha(1 - progress)
            ).onComplete(element -> super.close());
        }
    }

}
