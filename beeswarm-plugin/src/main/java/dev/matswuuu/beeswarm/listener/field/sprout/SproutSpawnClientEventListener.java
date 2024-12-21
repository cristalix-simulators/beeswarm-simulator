package dev.matswuuu.beeswarm.listener.field.sprout;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.field.sprout.UserSproutSpawnEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutSpawnClientEventListener {

    @GenericEventHandler
    public void onEvent(UserSproutSpawnEvent event) {
        var sprout = event.getSprout();
        ModTransferManager.get().sendAll(ModTransferChannel.SPROUT_SPAWN,
                event.getField().getName(),
                sprout.getWorldText().getUuid(),
                I18NPattern.SPROUT_LOCALIZED_NAME_PATTERN.formatted(sprout.getName()),
                (int) sprout.getRequired(),
                sprout.getRemoveTime()
        );
    }

}
