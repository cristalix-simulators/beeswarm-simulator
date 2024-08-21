package dev.matswuuu.beeswarm.mob.enemymob.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.beeswarm.event.mob.EventMobDieEvent;
import dev.matswuuu.beeswarm.event.mob.EventMobSpawnEvent;
import dev.matswuuu.beeswarm.event.token.TokenSpawnEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.event.EventMobDefeatedEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.mob.enemymob.area.event.EventMobManager;
import dev.matswuuu.beeswarm.token.TokenService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.minecraft.server.v1_12_R1.EntityLiving;
import net.minecraft.server.v1_12_R1.MathHelper;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.scheduler.BukkitTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.TreeMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class RogueViciousBeeManager implements Listener {

    SchedulerService schedulerService;
    UserRepository userRepository;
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
        if (!event.isDay()) return;
        if (mob != null)
            new EventMobDieEvent<>(mob, I18n.of("beeswarm.rogueviciousbee.left")).callEvent();
        clear();
    }

    @EventHandler
    public void onNight(DayTimeChangeEvent event) {
        if (event.isDay()) return;

        var fields = rogueViciousBeeConfiguration.getFields();
        var field = fieldService.getField(RandomUtil.getRandomElement(fields));
        var location = field.getRandomFlowerBlock().getLocation();

        tokenService.removeToken(spike);
        spike = new SmallSpike(field, location);
        System.out.println(field.getName());
        System.out.println(location);

        new TokenSpawnEvent<>(spike).callEvent();
    }

    @GenericEventHandler
    @SuppressWarnings("deprecation")
    public void onUserIntersectSpike(UserCollectTokenEvent<Spike> event) {
        event.setCancelled(true);
        if (!event.getToken().isAlive()) return;

        var tokenEntity = ((CraftEntity) event.getToken().getEntity()).getHandle();
        var player = event.getPlayer();
        var yaw = player.getLocation().getYaw();
        PlayerUtil.getEntity(player).moveTo(
                tokenEntity,
                0,
                MathHelper.sin(yaw * 0.017453292F),
                -MathHelper.cos(yaw * 0.017453292F)
        );

        new EntityDamageEvent(player, EntityDamageEvent.DamageCause.CUSTOM, 20).callEvent();
    }

    @GenericEventHandler
    public void onUserCollectSmallSpike(UserCollectTokenEvent<SmallSpike> event) {
        var field = event.getToken().getField();
        var maxHealth = eventMobManager.countMobHealth(field,
                rogueViciousBeeConfiguration.getBasicHealth());
        mob = RogueViciousBee.builder()
                .name("rogueviciousbee")
                .level(field.getBeesRequired() / 3 + 1)
                .width(0.5F)
                .height(0.5F)
                .maxHealth(maxHealth)
                .field(field)
                .spawnArea(field.getBoundingBox())
                .build();

        var runnable = new SpikeSpawnerTask(rogueViciousBeeConfiguration.getSpikeAmount(), field);
        if (spikeSpawnerTask != null) spikeSpawnerTask.cancel();
        spikeSpawnerTask = schedulerService.runTaskTimer(runnable, 0, 20);

        var spawnLocation = field.getBoundingBox().getMid().add(0, 2, 0);
        var spawnMessage = I18n.of("beeswarm.rogueviciousbee.found",
                event.getPlayer().getName(), field.getLocalizedName());
        new EventMobSpawnEvent<>(mob, spawnLocation, spawnMessage).callEvent();
    }

    @EventHandler
    public void onEventMobDefeated(EventMobDefeatedEvent event) {
        if (event.getMob().equals(mob)) {
            I18n.broadcastTranslatableMessage("beeswarm.rogueviciousbee.defeated");
            clear();

            var maxHealth = mob.getMaxHealth();
            var amounts = rogueViciousBeeConfiguration.getAmounts();
            var giftedBonus = rogueViciousBeeConfiguration.getGiftedBonus();
            var percent = 100 / amounts.size();

            for (var e : mob.getAttackers().entrySet()) {
                var player = Bukkit.getPlayer(e.getKey());
                if (!player.isOnline()) continue;

                var map = new TreeMap<Integer, Integer>();
                for (var i = 0; i < amounts.size(); i++)
                    map.put(percent * (i + 1), amounts.get(i));

                var entry = map.floorEntry(e.getValue() / maxHealth);

                if (entry != null) {
                    userRepository.changeItemAmount(UserUtil.getUser(player), ItemName.STINGER,
                            entry.getValue() + (mob.isGifted() ? giftedBonus : 0));
                }
            }
        }
    }

    private void clear() {
        mob = null;
        if (spikeSpawnerTask != null) {
            spikeSpawnerTask.cancel();
            spikeSpawnerTask = null;
        }
        if (spike != null) {
            tokenService.removeToken(spike);
            spike = null;
        }
    }

}
