package org.matswuuu.events.token;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerEventException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventException;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.plugin.AuthorNagException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.token.AbstractToken;

import java.util.UUID;
import java.util.logging.Level;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerCollectTokenEvent extends PlayerEvent {
    @Getter
    public static final HandlerList handlers = new HandlerList();

    UUID ownerUuid;
    AbstractToken token;
    FlowerBlock flowerBlock;

    public PlayerCollectTokenEvent(Player who, UUID ownerUuid, AbstractToken token, FlowerBlock flowerBlock) {
        super(who);
        this.ownerUuid = ownerUuid;
        this.token = token;
        this.flowerBlock = flowerBlock;
    }

    @Override
    public boolean callEvent() {
        RegisteredListener[] listeners = handlers.getRegisteredListeners();
        RegisteredListener[] var4 = listeners;
        int var5 = listeners.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            RegisteredListener registration = var4[var6];
            if (registration.getPlugin().isEnabled()) {
                try {
                    registration.callEvent(this); // eto nado
                } catch (Throwable var11) {
                    String msg = "Could not pass event " + getEventName() + " to " + registration.getPlugin().getDescription().getFullName();
                    System.err.println(msg);
                }
            }
        }


        Bukkit.getPluginManager().callEvent(this);
        return !(this instanceof Cancellable cancellable) || cancellable.isCancelled();
    }

}
