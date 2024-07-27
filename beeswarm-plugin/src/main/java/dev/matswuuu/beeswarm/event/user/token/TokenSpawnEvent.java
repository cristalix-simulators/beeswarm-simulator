package dev.matswuuu.beeswarm.event.user.token;

import dev.matswuuu.beeswarm.token.AbstractToken;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TokenSpawnEvent<T extends AbstractToken> extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T token;

    public TokenSpawnEvent(User gamePlayer, T token) {
        super(gamePlayer);
        this.token = token;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
