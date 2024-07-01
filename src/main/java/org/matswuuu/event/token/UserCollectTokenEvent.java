package org.matswuuu.event.token;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.token.AbstractToken;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserCollectTokenEvent extends UserEvent {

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
