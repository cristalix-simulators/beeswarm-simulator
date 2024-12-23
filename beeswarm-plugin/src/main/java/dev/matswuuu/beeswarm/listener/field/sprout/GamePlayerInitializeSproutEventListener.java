package dev.matswuuu.beeswarm.listener.field.sprout;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.sprout.SproutManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeSproutEventListener {

    Map<String, Field> fields;
    SproutManager sproutManager;

    @GenericEventHandler
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var player = event.getPlayer();
        for (var field : fields.values()) {
            if (field.getSprout() != null) sproutManager.sendInfo(player, field);
        }
    }

}
