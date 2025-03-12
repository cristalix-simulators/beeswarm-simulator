package dev.matswuuu.beeswarm.event.amulet;

import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.structure.antaccessor.PlayerAntChallengeData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletGeneratedEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    Amulet amulet;

    public AmuletGeneratedEvent(User gamePlayer, Amulet amulet) {
        super(gamePlayer);
        this.amulet = amulet;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
