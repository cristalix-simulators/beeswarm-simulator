package dev.matswuuu.beeswarm.listener.field.sprout;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.sprout.SproutService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeSproutEventListener {

    Map<String, Field> fields;
    SproutService sproutService;

    @GenericEventHandler
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var player = event.getPlayer();
        for (var field : fields.values()) {
            if (field.getSprout() != null) sproutService.sendInfo(player, field);
        }
    }

}
