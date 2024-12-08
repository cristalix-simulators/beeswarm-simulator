package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike.SmallSpike;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike.Spike;
import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.beeswarm.event.mob.EventMobDieEvent;
import dev.matswuuu.beeswarm.event.mob.EventMobSpawnEvent;
import dev.matswuuu.beeswarm.event.token.TokenSpawnEvent;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.event.EventMobDefeatedEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMobManager;
import dev.matswuuu.beeswarm.entity.token.TokenService;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.EntityDamageSource;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class RogueViciousBeeManager {

    SchedulerService schedulerService;
    FieldService fieldService;
    TokenService tokenService;
    EventMobManager eventMobManager;
    @Qualifier("rogueViciousBeeConfiguration")
    RogueViciousBeeConfiguration configuration;

    @NonFinal
    SmallSpike spike;
    @NonFinal
    RogueViciousBee mob;
    @NonFinal
    BukkitTask spikeSpawnerTask;

    private void reset() {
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

    @GenericEventHandler
    public void onDay(DayTimeChangeEvent event) {
//        if (!event.isDay()) return;
//        if (mob != null)
//            new EventMobDieEvent<>(mob, I18n.of("beeswarm.rogueviciousbee.left")).callEvent();
//        reset();
    }

    @GenericEventHandler
    public void onNight(DayTimeChangeEvent event) {
//        if (event.isDay()) return;
//
//        var fields = configuration.getFields();
//        var field = fieldService.getField(RandomUtil.getRandomElement(fields));
//        var location = field.getRandomFlowerBlock().getLocation();
//
//        tokenService.removeToken(spike);
//        spike = SmallSpike.builder()
//                .field(field)
//                .location(location.clone().add(0, 1.8, 0))
//                .build();
//        new TokenSpawnEvent<>(spike).callEvent();
//
//        log.info("Spike spawned on field: {}:{}", field.getName(), location);
    }

    @GenericEventHandler
    public void onUserIntersectSpike(UserCollectTokenEvent<Spike> event) {
        event.setCancelled(true);
        if (!event.getToken().isAlive()) return;

        var tokenEntity = event.getToken().getEntity();
        var nmsPlayer = PlayerUtil.getEntity(event.getPlayer());
        nmsPlayer.damageEntity(new EntityDamageSource("mob", tokenEntity), 20);
    }

    @GenericEventHandler
    public void onUserCollectSmallSpike(UserCollectTokenEvent<SmallSpike> event) {
//        var field = event.getToken().getField();
//        var maxHealth = eventMobManager.countMobHealth(field, configuration.getBasicHealth());
//        var player = event.getPlayer();
//
//        mob = RogueViciousBee.builder()
//                .name("rogueviciousbee")
//                .localizedName(I18N.BEESWARM_MOB_ENEMY_ROGUE_VICIOUS_BEE_LOCALIZED_NAME)
//                .level(field.getBeesRequired() / 3 + 1)
//                .width(0.6F)
//                .height(2.3F)
//                .speed(0.3)
//                .maxHealth(maxHealth)
//                .field(field)
//                .spawnArea(field.getBoundingBox())
//                .found(player.getUniqueId())
//                .build();
//
//        var spawnLocation = field.getBoundingBox().getMid().clone().add(0.5, 3, 0.5);
//        var spawnMessage = I18n.of("beeswarm.rogueviciousbee.found",
//                player.getName(), field.getLocalizedName());
//        new EventMobSpawnEvent<>(mob, spawnLocation, spawnMessage).callEvent();
//
//        for (var user : fieldService.getUsersOnField(field)) {
//            user.getTargetMobs().add(mob);
//            ModTransferManager.get().send(ModTransferChannel.TARGET_MOB_ADD, user, mob.getUuid());
//        }
//
//        var runnable = new SpikeSpawnerTask(configuration.getSpikeAmount(), field);
//        if (spikeSpawnerTask != null) spikeSpawnerTask.cancel();
//        spikeSpawnerTask = schedulerService.runTaskTimer(runnable, 0, 20);
    }

    @GenericEventHandler
    public void onEventMobDefeated(EventMobDefeatedEvent<RogueViciousBee> event) {
        var mob = event.getMob();
        I18n.broadcastTranslatableMessage("beeswarm.rogueviciousbee.defeated");
        reset();

        var maxHealth = mob.getMaxHealth();
        var found = mob.getFound();
        var rewardMin = configuration.getRewardMin();
        var rewardMax = configuration.getRewardMax();
        var giftedBonus = configuration.getGiftedBonus();

        for (var e : mob.getAttackers().entrySet()) {
            var player = Bukkit.getPlayer(e.getKey());
            if (player == null || !player.isOnline()) continue;

            var damage = e.getValue();
            var rewardPercent = (double) damage / maxHealth;
            if (player.getUniqueId().equals(found)) rewardPercent += 0.1;

            var amount = rewardMin >= rewardMax ?
                    rewardMax : RandomUtils.nextLong(rewardMin, rewardMax);
            amount = (int) (amount * rewardPercent) + 1;

            new RewardUserEvent(UserUtil.getUser(player), I18N.BEESWARM_ROGUEVICIOUSBEE_REWARD)
                    .setItems(Map.of(ItemName.STINGER, amount + (mob.isGifted() ? giftedBonus : 0L)))
                    .callEvent();
        }
    }

}
