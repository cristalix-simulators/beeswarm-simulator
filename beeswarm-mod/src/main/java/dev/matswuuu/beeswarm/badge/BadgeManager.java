package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.utils.CommandUtils;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeManager implements Manager {

    Map<String, Badge> badges = new HashMap<>();
    BadgeScreen screen = new BadgeScreen();

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel("bss:add-badges", Badge.class, this::addBadges);
        modTransferManager.registerChannel("bss:update-badges", this::updateBadges);
    }

    private void addBadges(Iterable<Badge> badgeIterable) {
        badges.clear();
        screen.clearBadges();

        for (val badge : badgeIterable) {
            badges.put(badge.getName(), badge);
            screen.addBadge(badge);
        }
    }

    private void updateBadges(AdvancedByteBuf data) {
        val map = data.readMap(String.class, Long.class);
        for (val e : map.entrySet())
            badges.get(e.getKey()).update(e.getValue());

        screen.open();
    }

    public void open() {
        CommandUtils.sendCommand("badges", !badges.isEmpty());
    }

}
