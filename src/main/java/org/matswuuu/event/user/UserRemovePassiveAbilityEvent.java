package org.matswuuu.event.user;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.item.PassiveAbility;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserRemovePassiveAbilityEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    PassiveAbility passiveAbility;

    public UserRemovePassiveAbilityEvent(User user, PassiveAbility passiveAbility) {
        super(user);
        this.passiveAbility = passiveAbility;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
