package dev.matswuuu.beeswarm.event.user.token;

import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.entity.token.AbstractToken;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericField;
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
    Bee bee;
    FlowerBlock flowerBlock;

    @Setter
    @NonFinal
    boolean cancelled;

    public UserCollectTokenEvent(User user, T token, Bee bee, FlowerBlock flowerBlock) {
        super(user);
        this.token = token;
        this.bee = bee;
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
