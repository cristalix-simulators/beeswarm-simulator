package dev.matswuuu.beeswarm.event.user.structure;

import dev.matswuuu.beeswarm.structures.Structure;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.HandlerList;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserPressStructureEvent<T extends Structure> extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T structure;

    @NonFinal
    boolean succeed;

    public UserPressStructureEvent(User user, T structure) {
        super(user);
        this.structure = structure;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
