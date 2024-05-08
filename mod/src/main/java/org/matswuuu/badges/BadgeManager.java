package org.matswuuu.badges;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.element.Flex;
import ru.cristalix.enginex.util.LayoutPriority;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeManager {

    Map<String, BadgeElement> badges = new HashMap<>();
    Flex flex = new Flex(LayoutPriority.HORIZONTAL, 900, 20);
    BadgeScreen screen = new BadgeScreen(flex);

    public BadgeManager() {
        AdvancedModTransfer.registerChannel("bss:add_badges", this::addBadges);
        AdvancedModTransfer.registerChannel("bss:next_badge", this::nextBadge);
        AdvancedModTransfer.registerChannel("bss:complete_badge", this::completeBadge);
        AdvancedModTransfer.registerChannel("bss:open_badge_menu", this::open);
    }

    private BadgeElement createBadge(String name, AdvancedModTransfer data) {
        val localizedName = data.readString();
        val size = data.readInt();

        val requiredMap = new HashMap<String, Double>();
        for (int i = 0; i < size; i++)
            requiredMap.put(data.readString(), data.readDouble());

        val completedMap = new HashMap<String, Double>();
        for (int i = 0; i < size; i++)
            completedMap.put(data.readString(), data.readDouble());

        val buff = data.readString();
        val buffValues = data.readDoubleArray();
        val currentIndex = data.readInt();

        val required = new ArrayList<>(requiredMap.values()).get(0);
        val completed = new ArrayList<>(completedMap.values()).get(0);

        return new BadgeElement(name, localizedName, required, completed,
                buff, buffValues, currentIndex);
    }

    private void addBadges(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val name = data.readString();
            val badgeElement = createBadge(name, data);

            flex.addChild(badgeElement);
            badges.put(name, badgeElement);
        }
    }

    private void nextBadge(AdvancedModTransfer data) {
        val name = data.readString();
        val previousBadge = badges.get(name);
        val badgeElement = createBadge(name, data);

        flex.addChild(flex.getChilds().indexOf(previousBadge), badgeElement)
                .removeChild(previousBadge);
        badges.put(name, badgeElement);
    }

    private void completeBadge(AdvancedModTransfer data) {
        val name = data.readString();
        val badgeElement = badges.get(name);

        badgeElement.end();
    }

    private void open(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val name = data.readString();
            val completed = data.readDouble();

            badges.get(name).update(completed);
        }

        screen.open();
    }

    public void open() {
//        new AdvancedModTransfer().send("bss:request_badges");
        screen.open();
    }

}
