package dev.matswuuu.beeswarm.mob.enemymob.areamob.event.rogueviciousbee;

import com.google.common.collect.ImmutableMap;
import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.event.EventMobDefeatedEvent;
import dev.matswuuu.beeswarm.event.user.token.TokenSpawnEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.mob.enemymob.areamob.event.EventMobManager;
import dev.matswuuu.beeswarm.token.TokenService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.scheduler.BukkitTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class RogueViciousBeeManager implements Listener {

    SchedulerService schedulerService;
    FieldService fieldService;
    TokenService tokenService;
    EventMobManager eventMobManager;
    RogueViciousBeeConfiguration rogueViciousBeeConfiguration;

    @NonFinal
    SmallSpike spike;
    @NonFinal
    RogueViciousBee mob;
    @NonFinal
    BukkitTask spikeSpawnerTask;

    @EventHandler
    public void onDay(DayTimeChangeEvent event) {
        if (!event.isDay() && spike == null && mob != null)
            defeat("beeswarm.rogueviciousbee.left");
    }

    @EventHandler
    public void onNight(DayTimeChangeEvent event) {
        if (event.isDay()) return;

        var fields = rogueViciousBeeConfiguration.getFields();
        var field = fieldService.getField(RandomUtil.getRandomElement(fields));
        var location = field.getRandomFlowerBlock().getLocation();

        tokenService.removeToken(spike);
        spike = new SmallSpike(field, location);

        new TokenSpawnEvent<>(null, spike).callEvent();
    }

    @GenericEventHandler
    @SuppressWarnings("deprecation")
    public void onUserIntersectSpike(UserCollectTokenEvent<Spike> event) {
        event.setCancelled(true);
        System.out.println(123);
        new EntityDamageEvent(event.getPlayer(), EntityDamageEvent.DamageCause.CUSTOM, 20).callEvent();
    }

    @GenericEventHandler
    public void onUserCollectSmallSpike(UserCollectTokenEvent<SmallSpike> event) {
        var field = event.getToken().getField();
        mob = RogueViciousBee.builder()
                .maxHealth(eventMobManager.countMobHealth(field, rogueViciousBeeConfiguration.getBasicHealth()))
                .field(field)
                .spawnArea(field.getBoundingBox())
                .build();

        var runnable = new SpikeSpawnerTask(rogueViciousBeeConfiguration.getSpikeAmount(), field);
        if (spikeSpawnerTask != null) spikeSpawnerTask.cancel();
        spikeSpawnerTask = schedulerService.runTaskTimer(runnable, 0, 20);

        I18n.broadcastTranslatableMessage("beeswarm.rogueviciousbee.found",
                event.getPlayer().getName(), field.getLocalizedName());

        eventMobManager.spawnMob(mob);
    }

    @EventHandler
    public void a(AsyncPlayerChatEvent event) {
        schedulerService.runTask(() -> {
            var field = fieldService.getField("dandelion");
            mob = RogueViciousBee.builder()
                    .maxHealth(eventMobManager.countMobHealth(field, rogueViciousBeeConfiguration.getBasicHealth()))
                    .field(field)
                    .spawnArea(field.getBoundingBox())
                    .build();

            var runnable = new SpikeSpawnerTask(rogueViciousBeeConfiguration.getSpikeAmount(), field);
            spikeSpawnerTask = schedulerService.runTaskTimer(runnable, 0, 20);

            I18n.broadcastTranslatableMessage("beeswarm.rogueviciousbee.found",
                    event.getPlayer().getName(), field.getLocalizedName());

            eventMobManager.spawnMob(mob);
        });
    }

    @EventHandler
    public void onEventMobDefeated(EventMobDefeatedEvent event) {
        if (event.getMob().equals(mob)) {
//            eventMobManager.giveReward(rogueViciousBee, reward, giftedBonus);
            defeat("beeswarm.rogueviciousbee.defeated");
        }
    }

    private void defeat(String message) {
        spikeSpawnerTask.cancel();
        mob = null;
        ModTransferManager.get().sendAll("bss:vicious-load", "", List.of());
        I18n.broadcastTranslatableMessage(message);
    }

}
