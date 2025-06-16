package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.BookScreen;
import dev.matswuuu.beeswarm.Bind;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.List;
import gg.cristalix.enginex.element.layout.type.GridLayout;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeScreen extends BookScreen {

    List<List<Badge>> badges = new ArrayList<>();
    GridLayout layout;

    Bind bind;

    public BadgeScreen(Bind bind) {
        super(bind.getKey());
        this.bind = bind;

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
    public void open() {
        this.key = bind.getKey();
        super.open();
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
