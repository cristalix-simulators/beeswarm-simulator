package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.utils.CommandUtils;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.Flex;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BadgeManager implements Manager {

    Map<String, Badge> badges;
    BadgeScreen screen;

    @Override
    public void registerChannels() {
        ModTransferManager.get()
                .registerChannel("bss:add_badges", this::addBadges)
                .registerChannel("bss:update_badges", this::updateBadges);
    }

    private void addBadges(AdvancedByteBuf data) {
        badges = new HashMap<>();
        val flex = new Flex(LayoutPriority.HORIZONTAL, 900, 20)
                .setSize(new V3(840, 450));

        while (data.isReadable()) {

            flex.addChild(badge);
            badges.put(name, badge);
        }

        screen = new BadgeScreen(flex);
    }

    private void updateBadges(AdvancedByteBuf data) {
        while (data.isReadable()) {
            val name = data.readString();
            val completed = data.readDouble();

            badges.get(name).update(completed);
        }

        screen.open();
    }

    public void open() {
        CommandUtils.sendCommand("badges", screen != null);
    }

}
