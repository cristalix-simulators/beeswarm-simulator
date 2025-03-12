package dev.matswuuu.beeswarm.event.amulet;

import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.structure.antaccessor.PlayerAntChallengeData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;

public class AmuletGeneratedEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    Amulet amulet;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
