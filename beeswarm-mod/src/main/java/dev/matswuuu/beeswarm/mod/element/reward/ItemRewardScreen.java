package dev.matswuuu.beeswarm.mod.element.reward;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.loading.LoadingElement;
import dev.matswuuu.beeswarm.mod.element.text.CloseText;
import dev.matswuuu.beeswarm.mod.utils.ScreenAnimationUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.AnimationClip;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.Rectangle;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemRewardScreen extends GuiScreenResize<CarvedRectangle>
        implements LoadingElement {

    public static final String ID = "reward-screen";

    AbstractLayout<?> layout;
    VerticalScrollView<GridLayout> scrollView;

    public ItemRewardScreen() {
        super(new CarvedRectangle());

        val titleText = new CloseText(I18N.BEESWARM_ELEMENT_SCREEN_REWARD_PREVIEW_TITLE, this::close)
                .setPos(new V3(0, -28));

        scrollView = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(330, 202));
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
                .setSize(new V3(373, 230))
                .addChild(titleText, layout);

        setOpenAnimation(true);
        setCloseAnimation(true);
    }

    @Override
    protected void animationOpen() {
        val rootElement = getRootElement();
        val currentScale = rootElement.divideScale(2, 2, 1).getScale();
        val clip = new AnimationClip<>(
                rootElement,
                ScreenAnimationUtil.OPEN_CLOSE_ID,
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_OUT_ANIMATION,
                (e, progress) -> {
                    val scaleGui = getScaleGui();
                    val newV3 = new V3(scaleGui, scaleGui);
                    e.setScale(MathUtil.calculateDifference(currentScale, newV3, 0.5 + 0.5 * progress));
                    e.setAlpha(progress);
                }
        );
        ScreenAnimationUtil.openAnimated(this, rootElement, clip);
    }

    @Override
    protected void animationClose() {
        val rootElement = getRootElement();
        val currentScale = rootElement.getScale();
        val clip = new AnimationClip<>(
                rootElement,
                ScreenAnimationUtil.OPEN_CLOSE_ID,
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_IN_ANIMATION,
                (e, progress) -> {
                    val scaleGui = getScaleGui() / 2;
                    val newV3 = new V3(scaleGui, scaleGui);
                    e.setScale(MathUtil.calculateDifference(currentScale, newV3, 0.5 * progress));
                    e.setAlpha(1 - progress);
                }
        );
        ScreenAnimationUtil.closeAnimated(this, rootElement, clip);
    }

    @Override
    public String getUniqueId() {
        return ID;
    }

    public void load(Collection<? extends RewardItem> value) {
        val children = new ArrayList<>(scrollView.getChildren());
        children.addAll(value);
        children.sort(Comparator.comparing(e -> ((RewardItem) e)));
        Collections.reverse(children);

        scrollView.clearChildren().addChilds(children);
        getRootElement().setSize(layout.getSize().add(new V3(42, 28)));
    }

}
