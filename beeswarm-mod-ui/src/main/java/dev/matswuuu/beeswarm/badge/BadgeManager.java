package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.Binds;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hud.bind.BindConfiguration;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeManager implements Manager {

    Map<String, Badge> badges = new HashMap<>();
    BadgeScreen screen;

    public BadgeManager(BindConfiguration bindConfiguration) {
        this.screen = new BadgeScreen(bindConfiguration.getBadgesBind());
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                MessageChannel.BADGES_ADD,
                Badge.class, this::addBadges
        );
        modTransferManager.registerChannel(
                MessageChannel.BADGES_UPDATE,
                this::updateBadges
        );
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
        while (data.isReadable()) {
            val name = data.readString();
            badges.get(name)
                    .setBuffPercent(data.readInt())
                    .setCompleted(data.readDouble())
                    .setRequired(data.readDouble())
                    .setRank(data.readString());
        }

        screen.open();
    }

}
