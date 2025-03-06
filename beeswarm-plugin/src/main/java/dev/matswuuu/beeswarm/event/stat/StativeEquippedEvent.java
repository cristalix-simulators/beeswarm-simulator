package dev.matswuuu.beeswarm.event.stat;

import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.structure.antaccessor.PlayerAntChallengeData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StativeEquippedEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    Stative stative;

    public StativeEquippedEvent(User gamePlayer, Stative stative) {
        super(gamePlayer);
        this.stative = stative;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
