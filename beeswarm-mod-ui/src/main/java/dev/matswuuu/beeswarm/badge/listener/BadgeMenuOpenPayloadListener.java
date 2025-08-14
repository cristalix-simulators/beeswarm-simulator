package dev.matswuuu.beeswarm.badge.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.badge.BadgeMenu;
import dev.matswuuu.beeswarm.badge.payload.BadgeMenuOpenPayload;
import dev.matswuuu.beeswarm.hud.bind.BindConfiguration;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BadgeMenuOpenPayloadListener implements PayloadListener<BadgeMenuOpenPayload> {

    BindConfiguration bindConfiguration;

    @Override
    public Class<BadgeMenuOpenPayload> getObjectType() {
        return BadgeMenuOpenPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.BADGES_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(BadgeMenuOpenPayload payload) {
        val bind = bindConfiguration.getBadgesBind();
        val badges = payload.getBadges();
        new BadgeMenu(bind, badges).open();
    }

}
