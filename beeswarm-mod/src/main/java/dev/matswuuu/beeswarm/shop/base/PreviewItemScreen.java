package dev.matswuuu.beeswarm.shop.base;

import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import dev.matswuuu.sprukkit.shop.base.data.PreviewShopItem;
import dev.matswuuu.sprukkit.shop.base.data.Shop;
import dev.matswuuu.sprukkit.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PreviewItemScreen extends GuiScreen {

    int limit = 5;

    List<CarvedRectangle> itemRenders = new ArrayList<>();
    HorizontalLayout itemLayout = new HorizontalLayout(85)
            .setSize(new V3(1_000, 1_000))
            .setOriginAndAlign(Relative.CENTER);
    Shop shop;

    @NonFinal
    int currentItemIndex;

    public PreviewItemScreen(Shop shop) {
        this.shop = shop;

        val iterator = shop.getItems().listIterator();
        while (iterator.hasNext())
            addItem(iterator.next(), iterator.nextIndex() - 1);

        itemLayout.onMouseWheel((e, i) -> scroll(i));

        addChild(itemLayout);
        onMouseWheel((e, i) -> scroll(i));

        updatePreviewItems();
    }

    public void addItem(PreviewShopItem item, int index) {
        val localizedName = item.getLocalizedName();
        val itemNameText = (Text) new Text(localizedName)
                .setLineHeight(35)
                .setScale(new V3(1.1, 1.1))
                .setPos(new V3(0, 20))
                .setOriginAndAlign(Relative.TOP);
        val price = item.getPrice();
        if (price > 0) itemNameText.setValue(localizedName + "\n§6" + Utils.formatNumber(price));

        val itemRender = new ItemRender(item.getItemStack(), true, true)
                .setScale(new V3(3, 3))
                .setPos(new V3(0, 20))
                .setSize(new V3(80, 80))
                .setOriginAndAlign(Relative.CENTER);
        itemRender.onMouseWheel((e, i) -> scroll(i));
        itemRender.onLeftClick(e -> preOpenItemScreen(index));

        val carvedContainer = new CarvedRectangle(5, 2)
                .setColor(Palette.GREY_DARK.alpha(0.2))
                .setSize(new V3(300, 400))
                .addChild(itemNameText, itemRender);
        carvedContainer.onMouseWheel((e, i) -> scroll(i));
        carvedContainer.onLeftClick(e -> preOpenItemScreen(index));

        val childIndex = itemRenders.size();
        itemRender.onHover((e, state) -> updateColor(state, carvedContainer, childIndex));
        carvedContainer.onHover((e, state) -> updateColor(state, carvedContainer, childIndex));

        itemRenders.add(carvedContainer);
    }

    private void updateColor(boolean state, CarvedRectangle rectangle, int index) {
        if (index != currentItemIndex) return;
        resetColor(state, rectangle);
    }

    private void resetColor(boolean state, CarvedRectangle rectangle) {
        if (state) rectangle.smoothChangeColor(Palette.GREY.alpha(0.2), 0.15);
        else rectangle.smoothChangeColor(Palette.GREY_DARK.alpha(0.2), 0.15);
    }

    private void preOpenItemScreen(int index) {
        if (currentItemIndex == index) shop.preOpenItemScreen(index);
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == 1) {
            close();
            return;
        } else if (code == Keyboard.KEY_LEFT) {
            scroll(1);
            return;
        } else if (code == Keyboard.KEY_RIGHT) {
            scroll(-1);
            return;
        }

        val focusedElement = Enginex.getHoverController().getFocusedElement();
        if (focusedElement != null)
            focusedElement.keyPress(code);
    }

    private void scroll(int i) {
        val lastIndex = itemRenders.size() - 1;

        if (i < 0)
            currentItemIndex = Math.min(currentItemIndex + 1, lastIndex);
        else
            currentItemIndex = Math.max(currentItemIndex - 1, 0);

        updatePreviewItems();
    }

    private void updatePreviewItems() {
        itemLayout.clearChilds();

        val lastIndex = itemRenders.size() - 1;
        val part = limit / 2;

        int currentIndexList = 0;
        for (int i = currentItemIndex - part, j = 0; i <= currentItemIndex + part; i++) {
            if ((i < 0) || (i > lastIndex)) continue;

            val item = itemRenders.get(i);
            itemLayout.addChild(item);

            if (i == currentItemIndex)
                currentIndexList = j;

            j++;
        }

        resizeItems(currentIndexList);
    }

    private void resizeItems(int currentIndexList) {
        val children = itemLayout.getChilds();
        val size = children.size();

        val m = currentItemIndex > itemRenders.size() / 2 ? -1 : 1;
        itemLayout.setOffset(new V3((size - limit) * -195 * m, 0));

        for (int i = 0; i < size; i++) {
            val pos = Math.abs(i - currentIndexList);
            val child = children.get(i);

            child.getScale().set(pos * -0.15 + 1);
            resetColor(false, (CarvedRectangle) child);
        }
    }

    @Override
    public void open() {
        super.open();

        Animation.play(itemLayout, "show", 0.2, (e, progress) -> {
            val scale = 0.75 + 0.25 * progress;

            e.getScale().set(scale);
        });
    }

    @Override
    public void close() {
        val clip = Animation.play(itemLayout, "close", 0.15, (e, progress) -> {
            val scale = 1 - 0.3 * progress;

            e.getScale().set(scale);
        });

        clip.onComplete(element -> super.close());
    }

}
