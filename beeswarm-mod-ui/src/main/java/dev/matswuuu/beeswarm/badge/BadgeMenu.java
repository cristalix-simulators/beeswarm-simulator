package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.Bind;
import dev.matswuuu.beeswarm.BookScreen;
import dev.matswuuu.beeswarm.data.badge.BadgeData;
import dev.matswuuu.beeswarm.tutorial.TutorialMenu;
import dev.matswuuu.beeswarm.tutorial.TutorialService;
import dev.matswuuu.beeswarm.util.TutorialId;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeMenu extends BookScreen implements TutorialMenu {

    List<List<Badge>> badges = new ArrayList<>();
    GridLayout layout;

    Bind bind;

    public BadgeMenu(Bind bind, List<BadgeData> badges) {
        super(bind.getKey());
        this.bind = bind;

        layout = new GridLayout(LayoutPriority.VERTICAL, 2, 2, 24, 124)
                .setPos(new V3(84, 28));
        rootElement.addChild(layout);

        this.badges.add(new ArrayList<>());

        for (val badge : badges) {
            var list = this.badges.get(this.badges.size() - 1);
            if (list.size() == 4) {
                list = new ArrayList<>();
                this.badges.add(list);
            }

            list.add(new Badge(badge));
        }

        init();
    }

    @Override
    public String getTutorialId() {
        return TutorialId.BADGE;
    }

    @Override
    protected void move(int index) {
        this.index = index;
        leftButton.setEnabled(index != 0);
        rightButton.setEnabled(index != badges.size() - 1);

        layout.clearChildren();
        for (val e : badges.get(index)) {
            layout.addChild(e);
        }
    }

    @Override
    public void open() {
        this.key = bind.getKey();
        super.open();
        tryOpenTutorial();
    }

}
