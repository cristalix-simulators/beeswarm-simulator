package org.matswuuu.mob.enemymob.event.rogueviciousbee;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.event.DayTimeChangeEvent;
import org.matswuuu.event.mob.EventMobDefeatedEvent;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.mob.enemymob.event.EventMobManager;
import org.matswuuu.token.TokenManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

import static java.lang.StringTemplate.STR;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RogueViciousBeeManager implements Listener {

    Map<String, int[]> reward = new HashMap<>();
    int giftedBonus;
    FieldManager fieldManager;
    EventMobManager eventMobManager;
    TokenManager tokenManager;

    @NonFinal
    Spike spike;
    @NonFinal
    RogueViciousBee rogueViciousBee;

    @Inject
    public RogueViciousBeeManager(FieldManager fieldManager, EventMobManager eventMobManager,
                                  TokenManager tokenManager) {
        this.fieldManager = fieldManager;
        this.eventMobManager = eventMobManager;
        this.tokenManager = tokenManager;

        val jsonObject = GsonUtility.readJsonObject("mob/enemymob/rogueViciousBee.json");
        giftedBonus = jsonObject.get("giftedBonus").getAsInt();
        for (val j : jsonObject.get("reward").getAsJsonArray()) {
            val obj = j.getAsJsonObject();
            val item = obj.get("item").getAsString();
            val amount = GsonUtility.getGson(obj.get("amount"), int[].class);

            reward.put(item, amount);
        }

        UserModTransfer.registerUserChannel("bss:spike_damage", (u, _) -> u.damage(20));
    }

    @EventHandler
    private void onUserCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Spike)) return;

        val user = event.getUser();
        val player = user.getPlayer();
        val field = spike.getField();

        val component = new TranslatableComponent("beeswarm.rogueviciousbee.found",
                player.getName(), field.getName());
        Bukkit.broadcast(component);

        removeSpike();

        rogueViciousBee = new RogueViciousBee(eventMobManager.countMobHealth());
        rogueViciousBee.setField(field);

        eventMobManager.add(rogueViciousBee);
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
        spike.remove();
        spike = null;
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

        if (spike != null)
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

        val loc = field.getRandomFlowerBlock().getBlock().getLocation();
        spike = new Spike(field, loc);
        tokenManager.add(spike);

        Bukkit.getLogger().info(STR."§5rogue vicious bee: \{loc}");
    }

    @EventHandler
    public void onEventMobDefeated(EventMobDefeatedEvent event) {
        if (!event.getMob().equals(rogueViciousBee)) return;

        defeat("beeswarm.rogueviciousbee.defeated");
        eventMobManager.giveReward(rogueViciousBee, reward, giftedBonus);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();

        if (rogueViciousBee != null)
            eventMobManager.updateTargetLocation(rogueViciousBee.getUuid(), player);
    }
}
