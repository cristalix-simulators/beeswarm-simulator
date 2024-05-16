package org.matswuuu.mob.enemymob.event.rogueviciousbee;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.DayTimeChangeEvent;
import org.matswuuu.event.mob.EventMobDefeatedEvent;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.mob.enemymob.event.EventMobManager;
import org.matswuuu.token.TokenManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;

import java.util.*;

import static java.lang.StringTemplate.STR;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class RogueViciousBeeManager implements InitializableManager {

    Map<String, int[]> reward = new HashMap<>();
    FieldManager fieldManager;
    EnemyMobManager enemyMobManager;
    EventMobManager eventMobManager;
    TokenManager tokenManager;

    @NonFinal
    int giftedBonus;
    @NonFinal
    Spike spike;
    @NonFinal
    RogueViciousBee rogueViciousBee;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("mob/enemymob/rogueViciousBee.json");
        giftedBonus = jsonObject.get("giftedBonus").getAsInt();
        for (val j : jsonObject.get("reward").getAsJsonArray()) {
            val obj = j.getAsJsonObject();
            val item = obj.get("item").getAsString();
            val amount = GsonUtility.getGson(obj.get("amount"), int[].class);

            reward.put(item, amount);
        }

        AdvancedModTransfer.registerUserChannel("bss:spike_damage", (u, _) -> u.damage(20));
    }

    @EventHandler
    private void onUserCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Spike)) return;

        val user = event.getUser();
        val player = user.getPlayer();
        val field = spike.getField();

        val component = new TranslatableComponent("beeswarm.rogueviciousbee.found",
                player.getName(), field.getLocalizedName());
        Bukkit.broadcast(component);

        removeSpike();

        rogueViciousBee = new RogueViciousBee(eventMobManager.countMobHealth(), field);

        enemyMobManager.addEventMob(rogueViciousBee);
        val players = Bukkit.getOnlinePlayers();

        eventMobManager.spawnEventMob(rogueViciousBee, players);
        eventMobManager.addTargetLocation(rogueViciousBee.getUuid(), players);

        val pos1 = field.getPos1();
        val pos2 = field.getPos2();
        new AdvancedModTransfer()
                .writeString(field.getWorld())
                .writeDouble(pos1.getX())
                .writeDouble(pos1.getZ())
                .writeDouble(pos2.getX())
                .writeDouble(pos2.getZ())
                .writeDouble(pos1.getY())
                .send("bss:load_spike_area");
    }

    private void removeSpike() {
        spike.remove();
        spike = null;
    }

    private void defeat(String message) {
        new AdvancedModTransfer().send("bss:vicious_left");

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

}
