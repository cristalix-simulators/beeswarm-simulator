package dev.matswuuu.beeswarm.reward;

import dev.matswuuu.beeswarm.I18N;
import gg.cristalix.enginex.element.Text;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.*;

import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PossibleRewardMenu extends GuiScreenResize<CarvedRectangle> {

    AbstractLayout<?> layout;
    VerticalScrollView<GridLayout> scrollView;

    public PossibleRewardMenu(List<? extends PossibleRewardElement> value) {
        super(new CarvedRectangle());

        value.sort(Comparator.comparing(e -> ((PossibleRewardElement) e)).reversed());

        val titleText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_REWARD_PREVIEW_TITLE)
                .setPos(new V3(0, -28));

        scrollView = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(330, 202))
                .addChild(value.toArray(new PossibleRewardElement[0]));
        scrollView.getHandle()
                .setColor(Palette.GREY_62);
        scrollView.getBar()
                .setColor(Palette.GREY_DARK_62);
        scrollView.getLayout()
                .setSpacing(14)
                .setColumns(4);
        layout = new VerticalLayout()
                .setSpacing(14)
                .setPos(new V3(14, 14))
                .addChild(scrollView);

        getRootElement()
                .setColor(Palette.GREY_DARK_62)
                .setSize(layout.getSize().add(new V3(42, 28)))
                .addChild(titleText, layout);

        setOpenAnimation(true);
        setCloseAnimation(true);
    }

}
