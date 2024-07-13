package org.matswuuu.event.user.guide;

import dev.matswuuu.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserStartNextGuideStageEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    int index;

    public UserStartNextGuideStageEvent(User gamePlayer, int index) {
        super(gamePlayer);
        this.index = index;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
