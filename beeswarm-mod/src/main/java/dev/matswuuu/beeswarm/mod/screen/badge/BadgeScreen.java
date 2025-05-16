package dev.matswuuu.beeswarm.mod.screen.badge;

import dev.matswuuu.beeswarm.mod.element.screen.BookScreen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.List;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.button.Button;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeScreen extends BookScreen {

    List<List<Badge>> badges = new ArrayList<>();
    GridLayout layout;

    public BadgeScreen(int key) {
        super(key);

        layout = new GridLayout(LayoutPriority.VERTICAL, 2, 2, 24, 124)
                .setPos(new V3(84, 28));
        rootElement.addChild(layout);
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

    @Override
    protected void move(int index) {
        this.index = index;
        leftButton.setEnabled(index != 0);
        rightButton.setEnabled(index != badges.size() - 1);

        layout.clearChildren();
        for (val e : badges.get(index))
            layout.addChild(e);
    }

    @Override
    public void clearElements() {
        badges.clear();
        layout.clearChildren();
    }

}
