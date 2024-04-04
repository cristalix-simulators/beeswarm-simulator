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
public class BadgesManager {
    final Map<String, BadgeElement> badges = new HashMap<>();

    BadgesScreen screen;

    public BadgesManager() {
        ModTransfer.registerChannel("bss:add_badge", this::addBadge);
        ModTransfer.registerChannel("bss:update_badge", this::updateBadge);
    }

    private void addBadge(ModTransfer data) {
        System.out.println(123);
        val flex = new Flex(LayoutPriority.HORIZONTAL, 900, 10);

        while (data.isReadable()) {
            val name = data.readString();
            val localizedName = data.readString();
            val statLocalizedName = data.readString();
            val levelsAmount = data.readInt();

            val values = new ArrayList<Double>();
            for (int i = 0; i < levelsAmount; i++)
                values.add(data.readDouble());

            val badgeElement = new BadgeElement(localizedName, statLocalizedName, values);

            flex.addChild(badgeElement);
            badges.put(name, badgeElement);
        }

        screen = new BadgesScreen(flex);
    }

    private void updateBadge(ModTransfer data) {
        val name = data.readString();

        val badgeElement = badges.get(name);
    }

    public void open() {
        if (screen != null) screen.open();
    }
}
