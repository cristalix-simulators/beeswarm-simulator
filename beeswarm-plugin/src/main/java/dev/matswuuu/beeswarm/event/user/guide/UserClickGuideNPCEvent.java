package dev.matswuuu.beeswarm.event.user.guide;

import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEvent;
import dev.matswuuu.beeswarm.guide.GuideNPC;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserClickGuideNPCEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    int npcIndex;

    @Setter
    @NonFinal
    int branchIndex;

    public UserClickGuideNPCEvent(User user, int npcIndex) {
        super(user);
        this.npcIndex = npcIndex;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
