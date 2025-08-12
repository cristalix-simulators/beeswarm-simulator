package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee;

import com.google.common.collect.HashMultimap;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.payload.SpikesSpawnPayload;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.beeswarm.world.CollidableObjectService;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.util.Vector;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RogueViciousBeeSpikeScheduled {

    RogueViciousBeeManager rogueViciousBeeManager;
    CollidableObjectService collidableObjectService;
    BeeSwarmWorldService worldService;
    MessageService messageService;

    @Async
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void spawnSpikes() {
        var bees = rogueViciousBeeManager.getViciousBees();
        if (bees.isEmpty()) return;

        var players = Bukkit.getOnlinePlayers();
        var amount = rogueViciousBeeManager.getSpikeAmount();
        var current = System.currentTimeMillis();
        var delay = rogueViciousBeeManager.getSpikeAppearDelay().toMillis();
        var spawnTime = current + delay;
        var lifeTime = rogueViciousBeeManager.getSpikeLifetime().toMillis();
        var removeTime = spawnTime + lifeTime;

        var spikes = HashMultimap.<String, SpikesSpawnPayload.Spike>create();
        for (var viciousBee : bees) {
            if (viciousBee.getNextSpikes() > current) continue;
            viciousBee.setNextSpikes(current + delay + lifeTime);

            var world = viciousBee.getLocation().getWorld();
            var worldName = worldService.getBeeSwarmWorld(world).getName();
            var area = viciousBee.getArea();
            var blocks = RandomUtil.getRandomElements(area.getBlocks(), amount);

            for (var block : blocks) {
                var location = block.getLocation().add(new Vector(0.5, 0, 0.5));
                var damageSpike = new DamageSpike(location, spawnTime, removeTime);
                collidableObjectService.addCollidable(damageSpike);

                var spike = new SpikesSpawnPayload.Spike(location.toVector(), delay, lifeTime);
                spikes.put(worldName, spike);
            }
        }

        var payload = new SpikesSpawnPayload(spikes.asMap());
        messageService.send(players, MessageChannel.ROGUE_VICIOUS_BEE_SPAWN_SPIKES, payload);
    }

}
