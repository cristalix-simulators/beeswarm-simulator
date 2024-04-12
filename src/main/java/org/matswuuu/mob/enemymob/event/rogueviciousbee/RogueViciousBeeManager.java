package org.matswuuu.mob.enemymob.event.rogueviciousbee;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import net.md_5.bungee.api.chat.TranslatableComponent;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import net.minecraft.server.v1_12_R1.RecipeArmorDye;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.matswuuu.events.DayTimeChangeEvent;
import org.matswuuu.events.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.events.mob.EventMobSpawnEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.mob.enemymob.event.EventMobManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.core.display.messages.Mod;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RogueViciousBeeManager implements Listener {
    final FieldManager fieldManager;
    final EventMobManager eventMobManager;

    FlowerBlock spikeBlock;
    RogueViciousBee rogueViciousBee;

    @Inject
    public RogueViciousBeeManager(FieldManager fieldManager, EventMobManager eventMobManager) {
        this.fieldManager = fieldManager;
        this.eventMobManager = eventMobManager;

        ModTransfer.registerChannel("bss:spike_found", this::spikeFound);
        ModTransfer.registerChannel("bss:spike_damage", this::spikeDamage);
    }

    private void spawnSpike(Collection<? extends Player> players) {
        new ModTransfer()
                .writeString(spikeBlock.getWorld().getName())
                .writeInt(spikeBlock.getX())
                .writeInt(spikeBlock.getY())
                .writeInt(spikeBlock.getZ())
                .send("bss:spawn_spike", players);
    }

    private void spikeFound(Player player, ModTransfer data) {
        val field = fieldManager.getField(spikeBlock);
        val component = new TranslatableComponent("beeswarm.rogueviciousbee.found",
                player.getName(), field.getName());
        Bukkit.broadcast(component);

        removeSpike();

        val random = new Random();
        val gifted = 5 <= random.nextInt(100);

        rogueViciousBee = new RogueViciousBee(eventMobManager.countMobHealth(), gifted);
        rogueViciousBee.setField(field);

        eventMobManager.putMob(rogueViciousBee);
        val players = Bukkit.getOnlinePlayers();
        eventMobManager.spawnEventMob(rogueViciousBee, players);
        eventMobManager.addTargetLocation(rogueViciousBee.getUuid(), players);

        val pos1 = field.getPos1();
        val pos2 = field.getPos2();
        new ModTransfer()
                .writeInt(pos1[0])
                .writeInt(pos1[2])
                .writeInt(pos2[0])
                .writeInt(pos2[2])
                .writeInt(pos1[1])
                .send("bss:spike_area");
    }

    private void removeSpike() {
        spikeBlock = null;
        new ModTransfer().send("bss:remove_spike");
    }

    private void spikeDamage(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();
        user.damage(20);
    }

    @EventHandler
    public void onDay(DayTimeChangeEvent event) {
        if (!event.isDay()) return;

        if (spikeBlock != null)
            removeSpike();
        else if (rogueViciousBee != null) {
            eventMobManager.removeEventMob(rogueViciousBee);
            rogueViciousBee = null;

            val component = new TranslatableComponent("beeswarm.rogueviciousbee.left");
            Bukkit.broadcast(component);
        }
    }

    @EventHandler
    public void onNight(DayTimeChangeEvent event) {
        if (event.isDay()) return;

        val fields = new String[]{"clover", "spider", "cactus", "rose", "mountain", "pepper"};
        val random = new Random();
        val field = fieldManager.getField(fields[random.nextInt(fields.length)]);

        spikeBlock = field.getRandomFlowerBlock();
        spawnSpike(Bukkit.getOnlinePlayers());
    }

    @EventHandler
    public void onPlayerBeeSwarmLoaded(PlayerBeeSwarmLoadedEvent event) {
        val player = event.getPlayer();
        val players = List.of(player);

        if (spikeBlock != null)
            spawnSpike(players);
        else if (rogueViciousBee != null) {
            eventMobManager.spawnEventMob(rogueViciousBee, players);
            eventMobManager.updateTargetLocation(rogueViciousBee.getUuid(), player);
        }
    }
}
