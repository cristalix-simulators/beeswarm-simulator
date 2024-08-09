package dev.matswuuu.beeswarm.screen.badge;

import dev.matswuuu.beeswarm.element.screen.BindGuiScreen;
import dev.matswuuu.beeswarm.element.screen.BookScreen;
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
public class BadgeScreen extends BookScreen {

    List<List<Badge>> badges = new ArrayList<>();
    GridLayout layout;

    public BadgeScreen(int key) {
        super(key);

        layout = new GridLayout(LayoutPriority.VERTICAL, 2, 2, 32, 124)
                .setPos(new V3(84, 32));
        backgroundElement.addChild(layout);
    }

    @Override
    protected void move(int index) {
        this.index = index;
        leftButton.setEnabled(index != 0);
        rightButton.setEnabled(index != badges.size() - 1);

        layout.clearChilds();
        for (val e : badges.get(index))
            layout.addChild(e);
    }

    @Override
    public void clearElements() {
        badges.clear();
        layout.clearChilds();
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

}
