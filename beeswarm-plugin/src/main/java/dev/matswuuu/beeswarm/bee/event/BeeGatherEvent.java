package dev.matswuuu.beeswarm.bee.event;

import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeGatherEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    Bee bee;
    FlowerBlock flowerBlock;

    public BeeGatherEvent(User gamePlayer, Bee bee, FlowerBlock flowerBlock) {
        super(gamePlayer);
        this.bee = bee;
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