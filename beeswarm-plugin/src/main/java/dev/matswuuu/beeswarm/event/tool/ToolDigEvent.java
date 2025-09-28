package dev.matswuuu.beeswarm.event.tool;

import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.data.item.equipable.Tool;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

import java.util.Collection;
import java.util.Set;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ToolDigEvent extends GamePlayerEvent<User> implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    Collection<Location> blocks = Set.of();
    boolean cancelled;

    public ToolDigEvent(User gamePlayer) {
        super(gamePlayer);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public Tool getTool() {
        return (Tool) gamePlayer.getEquipment(EquipmentKey.TOOL);
    }

    public float getPatches() {
        return gamePlayer.getStatMap().getValue(StatName.PATCHES_COLLECT);
    }

    public float getPollen() {
        return gamePlayer.getStatMap().getValue(StatName.POLLEN_COLLECT);
    }

}
