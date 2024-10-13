package dev.matswuuu.beeswarm.event.user;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

import java.util.Map;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RewardUserEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    final String localizationKey;

    long honey;
    Map<String, Long> items;
    int battlePoints;

    public RewardUserEvent(User gamePlayer, String localizationKey) {
        super(gamePlayer);
        this.localizationKey = localizationKey;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
