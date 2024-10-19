package dev.matswuuu.beeswarm.mod.screen.badge;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.TokenReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.BadgeReader;
import dev.matswuuu.beeswarm.mod.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.hud.bind.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.mod.hud.bind.hotbar.HotBarBindElement;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeManager implements Manager, HotBarBind {

    @Getter
    OverlayBindElement element =
            new HotBarBindElement(3, Keyboard.KEY_3, "beeswarm.bind.badges-screen", "badges");
    Map<String, Badge> badges = new HashMap<>();
    BadgeScreen screen = new BadgeScreen(getKey());

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                ModTransferChannel.BADGES_ADD,
                Badge.class, this::addBadges
        );
        modTransferManager.registerChannel(
                ModTransferChannel.BADGES_UPDATE,
                this::updateBadges
        );
    }

    @Override
    public void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(new BadgeReader());
    }

    private void addBadges(Collection<Badge> badgeCollection) {
        badges.clear();
        screen.clearElements();

        for (val badge : badgeCollection) {
            badges.put(badge.getLocalizedName(), badge);
            screen.addBadge(badge);
        }
    }

    private void updateBadges(AdvancedByteBuf data) {
        while (data.isReadable())
            badges.get(data.readString())
                    .setBuffPercent(data.readInt())
                    .setCompleted(data.readLong())
                    .setRequired(data.readDouble())
                    .setRank(data.readString());

        screen.open();
    }

    @Override
    public void onPress() {
        CommandUtils.sendCommand("badges", !badges.isEmpty());
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        HotBarBind.super.onKeyBindingChange(newKey);
        screen.setKey(newKey);
    }

}
