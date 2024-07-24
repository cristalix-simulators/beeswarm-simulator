package dev.matswuuu.beeswarm.event.user.token;

import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.token.AbstractToken;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserCollectTokenEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    AbstractToken token;
    FlowerBlock flowerBlock;

    public UserCollectTokenEvent(User user, AbstractToken token, FlowerBlock flowerBlock) {
        super(user);
        this.token = token;
        this.flowerBlock = flowerBlock;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
