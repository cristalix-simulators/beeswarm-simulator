package org.matswuuu.badge;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.element.Flex;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BadgeManager implements InitializableManager {

    Map<String, Badge> badges;
    BadgeScreen screen;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:add_badges", this::addBadges);
        AdvancedModTransfer.registerChannel("bss:update_badges", this::updateBadges);
    }

    private void addBadges(AdvancedModTransfer data) {
        badges = new HashMap<>();
        val flex = new Flex(LayoutPriority.HORIZONTAL, 900, 20).setSize(new V3(840, 450));

        while (data.isReadable()) {
            val name = data.readString();
            val localizedName = data.readString();
            val current = data.readInt();
            val requirementValues = data.readDoubleArray();
            val buff = data.readString();
            val buffValues = data.readDoubleArray();

            val badge = new Badge(name, localizedName, current, requirementValues, buff, buffValues);

            flex.addChild(badge);
            badges.put(name, badge);
        }

        screen = new BadgeScreen(flex);
        open();
    }

    private void updateBadges(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val name = data.readString();
            val completed = data.readDouble();

            badges.get(name).update(completed);
        }

        screen.open();
    }

    public void open() {
        Utils.sendCommand("badges", screen != null);
        Utils.openWaitingScreen();
    }

}
