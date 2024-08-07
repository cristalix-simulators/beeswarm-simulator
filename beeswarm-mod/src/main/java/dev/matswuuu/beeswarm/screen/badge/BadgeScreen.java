package dev.matswuuu.beeswarm.screen.badge;

import dev.matswuuu.beeswarm.element.screen.BindGuiScreen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.AnimationClip;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeScreen extends BindGuiScreen {

    List<List<Badge>> badges = new ArrayList<>();
    GridLayout layout;
    Image leftButton;
    Image rightButton;
    Image backgroundElement;

    @NonFinal
    int index;

    public BadgeScreen(int key) {
        super(key);

        layout = new GridLayout(LayoutPriority.VERTICAL, 2, 2, 32, 124)
                .setPos(new V3(84, 54));

        leftButton = new Image("left")
                .setSize(new V3(46, 34))
                .setPos(new V3(84, -84))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        leftButton.registerEvent(HoverEvent.class,
                event -> scale(event.isHover(), leftButton));
        leftButton.registerEvent(MouseLeftReleaseEvent.class, event -> move(index - 1));

        rightButton = new Image("right")
                .setSize(new V3(46, 34))
                .setPos(new V3(-84, -84))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        rightButton.registerEvent(HoverEvent.class,
                event -> scale(event.isHover(), rightButton));
        rightButton.registerEvent(MouseLeftReleaseEvent.class, event -> move(index + 1));

        backgroundElement = new Image("book")
                .setSize(new V3(1058, 560))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(layout, leftButton, rightButton);

        addChild(backgroundElement);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void scale(boolean hover, AbstractElement element) {
        Animation.stop(element, "scale");

        if (hover)
            Animation.play(element, "scale", 0.15, (e, progress) ->
                    element.setScale(1 + 0.04 * progress));
        else
            Animation.play(element, "scale", 0.15, (e, progress) ->
                    element.setScale(1 + 0.04 * (1 - progress)));
    }

    private void move(int index) {
        this.index = index;

        layout.clearChilds();
        for (val e : badges.get(index))
            layout.addChild(e);

        leftButton.setEnabled(index != 0);
        rightButton.setEnabled(index != badges.size() - 1);
    }

    public void addBadge(Badge badge) {
        if (badges.isEmpty()) badges.add(new ArrayList<>());
        var list = badges.get(badges.size() - 1);
        if (list.size() == 4) {
            list = new ArrayList<>();
            badges.add(list);
        }

        list.add(badge);
    }

    public void clearBadges() {
        badges.clear();
        layout.clearChilds();
    }

    @Override
    public void open() {
        move(0);

        super.open();
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(0.5 + 0.5 * progress).setAlpha(progress));
        }
    }

    @Override
    public void close() {
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            val modal = getTopOpenedModal();
            if (modal != null) modal.close();

            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(1 - 0.5 * progress).setAlpha(1 - progress)
            ).onComplete(e -> super.close());
        }
    }

}
