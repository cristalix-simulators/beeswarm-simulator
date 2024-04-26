package org.matswuuu.event.token;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.token.AbstractToken;
import org.matswuuu.user.User;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserCollectsTokenEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    UUID ownerUuid;
    AbstractToken token;
    FlowerBlock flowerBlock;

    public UserCollectsTokenEvent(User user, UUID ownerUuid, AbstractToken token, FlowerBlock flowerBlock) {
        super(user);
        this.ownerUuid = ownerUuid;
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
