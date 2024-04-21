package org.matswuuu.mob.enemymob.event.rogueviciousbee;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.DayTimeChangeEvent;
import org.matswuuu.events.mob.EventMobDefeatedEvent;
import org.matswuuu.events.player.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.mob.enemymob.event.EventMobManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

import static java.lang.StringTemplate.STR;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RogueViciousBeeManager implements Listener {
    final Map<String, int[]> reward = new HashMap<>();
    final int giftedBonus;
    final FieldManager fieldManager;
    final EventMobManager eventMobManager;

    FlowerBlock spikeBlock;
    RogueViciousBee rogueViciousBee;

    @Inject
    public RogueViciousBeeManager(FieldManager fieldManager, EventMobManager eventMobManager) {
        this.fieldManager = fieldManager;
        this.eventMobManager = eventMobManager;

        val jsonObject = GsonUtility.readJsonObject("mob/enemymob/rogueViciousBee.json");
        giftedBonus = jsonObject.get("giftedBonus").getAsInt();
        for (val j : jsonObject.get("reward").getAsJsonArray()) {
            val obj = j.getAsJsonObject();
            val item = obj.get("item").getAsString();
            val amount = GsonUtility.getGson(obj.get("amount"), int[].class);

            reward.put(item, amount);
        }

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

        rogueViciousBee = new RogueViciousBee(eventMobManager.countMobHealth());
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
                .send("bss:load_spike_area");
    }

    private void removeSpike() {
        spikeBlock = null;
        new ModTransfer().send("bss:remove_spike");
    }

    private void spikeDamage(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();
        user.damage(20);
    }

    private void defeat(String message) {
        new ModTransfer().send("bss:vicious_left");

        rogueViciousBee = null;

        val component = new TranslatableComponent(message);
        Bukkit.broadcast(component);
    }

    @EventHandler
    public void onDay(DayTimeChangeEvent event) {
        if (!event.isDay()) return;

        if (spikeBlock != null)
            removeSpike();
        else if (rogueViciousBee != null)
            defeat("beeswarm.rogueviciousbee.left");
    }

    @EventHandler
    public void onNight(DayTimeChangeEvent event) {
        if (event.isDay()) return;

        val fields = new String[]{"clover", "spider", "cactus", "rose", "mountain", "pepper"};
        val random = new Random();
        val field = fieldManager.getField(fields[random.nextInt(fields.length)]);

        spikeBlock = field.getRandomFlowerBlock();

        Bukkit.getLogger().info(STR."§5rogue vicious bee: \{spikeBlock}");
        spawnSpike(Bukkit.getOnlinePlayers());
    }

    @EventHandler
    public void onEventMobDefeated(EventMobDefeatedEvent event) {
        if (!event.getMob().equals(rogueViciousBee)) return;

        defeat("beeswarm.rogueviciousbee.defeated");
        eventMobManager.giveReward(rogueViciousBee, reward, giftedBonus);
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
