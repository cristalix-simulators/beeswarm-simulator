package dev.matswuuu.beeswarm.event.user.passiveability;

import dev.matswuuu.beeswarm.item.PassiveAbility;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserEquipPassiveAbilityEvent<T extends PassiveAbility> extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T passiveAbility;

    public UserEquipPassiveAbilityEvent(User user, T passiveAbility) {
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
