package dev.matswuuu.beeswarm.event.user.task;

import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.token.AbstractToken;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserCompleteTaskEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    QuestRequirement requirement;
    Map<String, Long> map;

    public UserCompleteTaskEvent(User gamePlayer, QuestRequirement requirement,
                                 Map<String, Long> map) {
        super(gamePlayer);
        this.requirement = requirement;
        this.map = map;
    }

    public UserCompleteTaskEvent(User gamePlayer, QuestRequirement requirement, String key, long value) {
        this(gamePlayer, requirement, Map.of(key, value));
    }

    public UserCompleteTaskEvent(User gamePlayer, QuestRequirement requirement, long value) {
        this(gamePlayer, requirement, "VALUE", value);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}