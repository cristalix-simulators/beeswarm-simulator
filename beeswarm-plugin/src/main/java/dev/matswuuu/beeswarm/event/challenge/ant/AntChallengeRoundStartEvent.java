package dev.matswuuu.beeswarm.event.challenge.ant;

import dev.matswuuu.beeswarm.structure.antaccessor.PlayerAntChallengeData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AntChallengeRoundStartEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    PlayerAntChallengeData data;

    public AntChallengeRoundStartEvent(User gamePlayer,
                                       PlayerAntChallengeData data) {
        super(gamePlayer);
        this.data = data;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
