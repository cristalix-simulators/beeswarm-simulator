package org.matswuuu.mob.enemymob.event.viciousbee;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.events.mob.EventMobSpawnEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Collection;
import java.util.List;
import java.util.Random;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class RogueViciousBeeManager implements Listener {
    FieldManager fieldManager;

    @NonFinal
    FlowerBlock spikeBlock;

    private void spawnSpike(Collection<? extends Player> players) {
        new ModTransfer()
                .writeInt(spikeBlock.getX())
                .writeInt(spikeBlock.getY())
                .writeInt(spikeBlock.getZ())
                .send("bss:spawn_spike", players);
    }

    @EventHandler
    public void onEventMobSpawn(EventMobSpawnEvent event) {
        if (!(event.getMob() instanceof RogueViciousBee rogueViciousBee)) return;

        val fields = rogueViciousBee.getFields();
        val random = new Random();
        val field = fieldManager.getField(
                fields[random.nextInt(fields.length)]);

        spikeBlock = field.getRandomFlowerBlock();
        spawnSpike(Bukkit.getOnlinePlayers());
        // todo: check if the spike has already spawned when the player joins game
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (spikeBlock == null) return;

        val player = event.getPlayer();
        spawnSpike(List.of(player));
    }
}
