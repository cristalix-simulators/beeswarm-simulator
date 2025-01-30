package dev.matswuuu.beeswarm.event.challenge.ant;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.structure.antaccessor.PlayerAntChallengeData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AntChallengeEndEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    PlayerAntChallengeData data;

    public AntChallengeEndEvent(User gamePlayer,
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
