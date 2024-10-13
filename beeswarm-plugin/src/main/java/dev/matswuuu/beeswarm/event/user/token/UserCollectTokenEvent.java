package dev.matswuuu.beeswarm.event.user.token;

import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.entity.token.AbstractToken;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserCollectTokenEvent<T extends AbstractToken> extends GamePlayerEvent<User> implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T token;
    FlowerBlock flowerBlock;

    @Setter
    @NonFinal
    boolean cancelled;

    public UserCollectTokenEvent(User user, T token, FlowerBlock flowerBlock) {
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
