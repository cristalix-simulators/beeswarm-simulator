package dev.matswuuu.beeswarm.event.user.passiveability;

import dev.matswuuu.beeswarm.item.PassiveAbility;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserRemovePassiveAbilityEvent extends GamePlayerEvent<User> {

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
