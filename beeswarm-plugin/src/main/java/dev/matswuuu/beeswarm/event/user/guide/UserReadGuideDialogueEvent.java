package dev.matswuuu.beeswarm.event.user.guide;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserReadGuideDialogueEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    int npcIndex;
    int branchIndex;

    public UserReadGuideDialogueEvent(User user, int npcIndex,
                                      int branchIndex) {
        super(user);
        this.npcIndex = npcIndex;
        this.branchIndex = branchIndex;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
