package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.event.screen.shop.large.PreOpenFullItemEvent;
import dev.matswuuu.beeswarm.screen.shop.large.PreviewShopItemElement;
import dev.matswuuu.beeswarm.utils.ElementUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.element.VerticalScrollView;
import ru.cristalix.enginex.event.input.MouseWheelEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.Relative;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class VerticalScalableScroll extends Container {

    final VerticalLayout mainLayout = new VerticalLayout(8);
    final List<Text> elements;

    Text currentElement;
    boolean selected;
    double elementsAlpha = 1;

    public VerticalScalableScroll(List<Integer> amounts) {
        elements = amounts.stream()
                .map(num -> new Text(String.valueOf(num)).setOriginAndAlign(Relative.CENTER))
                .collect(Collectors.toList());

        mainLayout.addChild(ElementUtil.collectionToArray(elements));
        mainLayout.registerEvent(PreTransformEvent.class, event -> {
            var layoutOffsetY = mainLayout.getOffset().getY();
            for (val child : mainLayout.getChilds()) {
                if (Animation.hasAnimation(child, "play") ||
                        (selected && child == currentElement)) continue;
                val offsetY = Math.abs(child.getOffset().getY() + layoutOffsetY);
                val progress = Math.max(1 - (offsetY / 1450D), 0);
                child.setScale(0.25 + 0.75 * progress).setAlpha(progress * elementsAlpha);
            }
        });

        registerEvent(MouseWheelEvent.class, event -> {
            if (!selected) scroll(event.getDWheel() <= 0 ? 1 : -1);
        });

        scroll(elements.get(0));
        setHoverLayer(2);
        addChild(mainLayout);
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
        } else {
        }

        mainLayout.rescale();
    }

    private void scroll(int side) {
        val selectedIndex = Math.min(Math.max(elements.indexOf(currentElement) + side, 0), elements.size() - 1);
        scroll(elements.get(selectedIndex));
    }

    public void scroll(Text element) {
        this.currentElement = element;
        val layoutOffsetY = mainLayout.getOffset().getY();
        val needOffsetY = -element.getOffset().getY();
        val offsetDif = needOffsetY - layoutOffsetY;

        Animation.play(mainLayout, "scroll", 0.2, (e, progress) ->
                mainLayout.setOffsetY(layoutOffsetY + offsetDif * progress));
    }

}
