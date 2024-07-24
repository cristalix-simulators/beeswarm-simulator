package dev.matswuuu.beeswarm.screen.badge;

import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBindElement;
import dev.matswuuu.beeswarm.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeManager implements Manager, HotBarBind {

    Map<String, Badge> badges = new HashMap<>();
    BadgeScreen screen = new BadgeScreen();

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel("bss:add-badges", Badge.class, this::addBadges);
        modTransferManager.registerChannel("bss:update-badges", this::updateBadges);
    }

    private void addBadges(Collection<Badge> badgeCollection) {
        badges.clear();
        screen.clearBadges();

        for (val badge : badgeCollection) {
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

    @Override
    public HotBarBindElement getElement() {
        return new HotBarBindElement(3, "3", "badges");
    }
    @Override
    public int getKey() {
        return screen.getKey();
    }

    @Override
    public void onPress() {
        CommandUtils.sendCommand("badges", !badges.isEmpty());
    }

}
