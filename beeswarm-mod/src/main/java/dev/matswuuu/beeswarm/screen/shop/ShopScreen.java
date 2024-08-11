package dev.matswuuu.beeswarm.screen.shop;

import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.input.KeyPressEvent;
import ru.cristalix.enginex.event.input.MouseWheelEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.List;

import static dev.matswuuu.beeswarm.screen.shop.ShopManager.LOCALIZED_NAME_TEMPLATE;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@SuppressWarnings({"rawtypes", "unchecked"})
public class ShopScreen extends GuiScreen {

    HorizontalLayout previewLayout;

    @NonFinal
    int index;

    public ShopScreen() {
        val a = ShopItemElement.builder()
                .itemId(269)
                .nbt("porcelaindipper")
                .name("test")
                .localizedName("§lФАРФОРОВЫЙ КОВШ")
//                .characteristics(new ArrayList<>())
                .itemCost(new HashMap<>())
                .characteristics(CollectionUtils.listOf(
                        "Пыльца §a+10%",
                        "Красная пыльца §a+10%",
                        "Синяя пыльца §a+10%",
                        "Урон §a+25%",
                        "Емкость §a+125%"
                ))
//                .itemCost(CollectionUtils.linkedMapOf(
//                        "pineapple", 25,
//                        "blueberry", 30,
//                        "strawberry", 30,
//                        "treat", 500
//                ))
                .build();



        previewLayout = new HorizontalLayout(72)
                .setOriginAndAlign(Relative.CENTER);

        for (int i = 0; i < 5; i++) {
            val b = ShopPreviewItemElement.builder()
                    .itemId(269)
                    .nbt("porcelaindipper")
                    .name("porcelain-dipper")
                    .localizedName("porcelain-dipper " + i)
                    .build();

            previewLayout.addChild(b.setEnabled(false));
        }


        val backgroundElement = new CarvedRectangle()
                .setSize(new V3(1920, 1080))
                .setColor(Palette.BLACK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(previewLayout);

        val backgroundImage = new Image("shop")
                .setSize(new V3(1920, 1080))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(backgroundElement);

        addChild(backgroundImage);


        move(0);
        registerEvent(MouseWheelEvent.class, event -> move(event.getDWheel()));
        previewLayout.registerEvent(MouseWheelEvent.class, event -> move(event.getDWheel()));
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == Keyboard.KEY_LEFT) move(1);
        else if (code == Keyboard.KEY_RIGHT) move(-1);
        else super.keyTyped(screen, c, code);
    }

    private void move(int side) {
        val children = previewLayout.getChilds();
        val lastIndex = children.size() - 1;

        if (side < 0) index = Math.min(index + 1, lastIndex);
        else index = Math.max(index - 1, 0);

        updatePreviewItems();
    }

    private void updatePreviewItems() {
        val children = previewLayout.getChilds();
        children.forEach(e -> e.setEnabled(false));

        val limit = 3;
        val maxScale = 1.15;

        // selected
        children.get(index)
                .setScale(maxScale)
                .setEnabled(true);

        val size = children.stream().filter(AbstractElement::isEnabled).count();
        val m = index > children.size() / 2 ? -1 : 1;
        previewLayout.setOffsetX((size - limit) *
                -(children.get(0).getSize().getX() + previewLayout.getSpacing()) / 2 * m
        );

        for (int i = 1; i < limit / 2 + 1; i++) {
            // left
            val scale = maxScale * i / 20 + 1;
            if (index - i >= 0)
                children.get(index - i)
                    .setScale(scale)
                    .setEnabled(true);
            // right
            if (index + i <= children.size() - 1)
                children.get(index + i)
                        .setScale(scale)
                        .setEnabled(true);
        }
    }

    private void scale(AbstractElement element, double scale) {
        Animation.play(element, "scale", 0.1, (e, progress) -> {
            element.setScale(scale * progress + 1);
        });
    }

    private void appear(List<?> elements, int index) {
        val element = (AbstractElement) elements.get(index);
        element.setEnabled(true);
        Animation.play(element, "fade-appear", 0.1, (e, progress) -> {
            element.setAlpha(progress);
        });
    }

    private void fade(List<?> elements, int index) {
        val element = (AbstractElement) elements.get(index);
        Animation.play(element, "fade-appear", 0.1, (e, progress) -> {
            element.setAlpha(1 - progress);
        }).onComplete(e -> element.setEnabled(false));
    }

}
