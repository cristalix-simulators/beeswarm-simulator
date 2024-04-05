package org.matswuuu.screens.badges;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.Flex;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BadgeManager {
    final Map<String, BadgeElement> badges = new HashMap<>();
    final Flex flex = new Flex(LayoutPriority.HORIZONTAL, 900, 10);

    BadgeScreen screen;

    public BadgeManager() {
        ModTransfer.registerChannel("bss:add_badges", this::addBadges);
        ModTransfer.registerChannel("bss:next_badge", this::nextBadge);
        ModTransfer.registerChannel("bss:complete_badge", this::completeBadge);
        ModTransfer.registerChannel("bss:open_badge_menu", this::open);
    }

    private BadgeElement createBadge(String name, ModTransfer data) {
        val localizedName = data.readString();
        val requirement = data.readString();
        val required = data.readDouble();
        val completed = data.readDouble();
        val levelsAmount = data.readInt();

        val values = new ArrayList<Double>();
        for (int i = 0; i < levelsAmount; i++)
            values.add(data.readDouble());

        return new BadgeElement(name, localizedName, requirement, values, required, completed);
    }

    private void addBadges(ModTransfer data) {
        while (data.isReadable()) {
            val name = data.readString();
            val badgeElement = createBadge(name, data);

            flex.addChild(badgeElement);
            badges.put(name, badgeElement);
        }

        screen = new BadgeScreen(flex);
    }

    private void nextBadge(ModTransfer data) {
        val name = data.readString();
        val previousBadge = badges.get(name);
        val badgeElement = createBadge(name, data);

        flex.removeChild(previousBadge)
                .addChild(flex.getChilds().indexOf(previousBadge), badgeElement);
        badges.put(name, badgeElement);
    }

    private void completeBadge(ModTransfer data) {
        val name = data.readString();
        val badgeElement = badges.get(name);

        badgeElement.complete();
    }

    private void open(ModTransfer data) {
        while (data.isReadable()) {
            val name = data.readString();
            val completed = data.readDouble();

            badges.get(name).update(completed);
        }

        screen.open();
    }

    public void open() {
        new ModTransfer().send("bss:request_badges");
    }
}
