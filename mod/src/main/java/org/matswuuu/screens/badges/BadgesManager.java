package org.matswuuu.screens.badges;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.Flex;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.i18n.I18n;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BadgesManager {
    final Map<String, BadgeElement> badges = new HashMap<>();

    BadgesScreen screen;

    public BadgesManager() {
        ModTransfer.registerChannel("bss:add_badges", this::addBadge);
        ModTransfer.registerChannel("bss:update_badge", this::updateBadge);
    }

    private void addBadge(ModTransfer data) {
        val flex = new Flex(LayoutPriority.HORIZONTAL, 900, 10);

        while (data.isReadable()) {
            val name = data.readString();
            val localizedName = data.readString();
            val requirement = data.readString();
            val required = data.readDouble();
            val completed = data.readDouble();
            val levelsAmount = data.readInt();

            val values = new ArrayList<Double>();
            for (int i = 0; i < levelsAmount; i++)
                values.add(data.readDouble());

            val badgeElement = new BadgeElement(localizedName, requirement, values, required, completed);

            flex.addChild(badgeElement);
            badges.put(name, badgeElement);
        }

        screen = new BadgesScreen(flex);
    }

    private void updateBadge(ModTransfer data) {
        val name = data.readString();
        val completed = data.readDouble();

        badges.get(name).update(completed);
    }

    public void open() {
        if (screen != null) screen.open();
    }
}
