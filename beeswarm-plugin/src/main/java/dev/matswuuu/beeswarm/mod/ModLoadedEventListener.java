package dev.matswuuu.beeswarm.mod;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.event.mod.ModLoadedEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ModLoadedEventListener {

    Multimap<UUID, String> loadedMods = HashMultimap.create();

    @MessageHandler("sprukkit:mod-loaded")
    public void onEvent(@Sender Player player, String namespace) {
        var playerId = player.getUniqueId();
        loadedMods.put(playerId, namespace);

        if (loadedMods.get(playerId).size() == 3) {
            ModTransferManager.get().removePlayerFromQueue(player, "bss");
        }
    }

    @GenericEventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        loadedMods.removeAll(event.getPlayer().getUniqueId());
    }

}
