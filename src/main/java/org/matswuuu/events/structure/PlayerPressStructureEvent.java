package org.matswuuu.events.structure;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.structures.Structure;
import org.matswuuu.user.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerPressStructureEvent extends PlayerEvent {
    public static final HandlerList handlers = new HandlerList();

    Structure structure;

    public PlayerPressStructureEvent(Player who, Structure structure) {
        super(who);
        this.structure = structure;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }
}
