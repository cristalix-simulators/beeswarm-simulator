package dev.matswuuu.beeswarm.mod.element.reward;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemRewardScreen extends GuiScreenResize<CarvedRectangle> {

    Text titleText;
    VerticalScrollView<GridLayout> scrollView;

    public ItemRewardScreen() {
        super(new CarvedRectangle());
        titleText = new Text()
                .setPos(new V3(0, -24));

        scrollView = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(330, 202))
                .setPos(new V3(14, 14));
        scrollView.getHandle()
                .setColor(Palette.GREY_62);
        scrollView.getBar()
                .setColor(Palette.GREY_DARK_62)
                .setPosY(2); //todo: remove costyl
        scrollView.getLayout()
                .setSpacing(14)
                .setColumns(4);

        getRootElement()
                .setSize(new V3(372, 228))
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER);

        setOpenAnimation(true);
        setCloseAnimation(true);
        rootAddChild(titleText, scrollView);
    }

    public ItemRewardScreen setTitle(String title) {
        titleText.setValue(title);
        return this;
    }

    public ItemRewardScreen addItem(AbstractElement<?> element) {
        element.setPos(new V3(-1, 2)); // todo: remove costyl
        scrollView.addChild(element);
        return this;
    }

    public ItemRewardScreen addItems(Collection<? extends RewardItem> elements) {
        val e = elements.stream()
                .sorted(Comparator.comparing(RewardItem::getProbability))
                .collect(Collectors.toList());
        Collections.reverse(e);

        for (val element : e)
            addItem(element);
        return this;
    }

}
