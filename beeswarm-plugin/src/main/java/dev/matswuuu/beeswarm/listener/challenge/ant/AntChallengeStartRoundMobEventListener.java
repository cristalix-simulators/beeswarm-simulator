package dev.matswuuu.beeswarm.listener.challenge.ant;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.Ant;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.regular.RegularAnt;
import dev.matswuuu.beeswarm.event.challenge.ant.AntChallengeRoundStartEvent;
import dev.matswuuu.beeswarm.service.mob.MobService;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.library.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.library.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AntChallengeStartRoundMobEventListener {

    SchedulerService schedulerService;
    MobService mobService;
    AntChallengeConfiguration challengeConfiguration;

    @GenericEventHandler
    public void onEvent(AntChallengeRoundStartEvent event) {
        var gamePlayer = event.getGamePlayer();
        var player = gamePlayer.getPlayer();
        var data = event.getData();
        var round = data.getRound();

        var jsons = challengeConfiguration.getAntsJson();
        var field = challengeConfiguration.getAntField();
        var area = field.getArea();
        var mid = field.getBoundingBox().getMid();

        schedulerService.runTask(() -> {
            var ants = new HashSet<Ant>();
            for (var e : challengeConfiguration.getWaves().entrySet()) {
                if (round % e.getKey() != 0) continue;

                for (var e2 : e.getValue().entrySet()) {
                    var entry = jsons.get(e2.getKey());
                    var antClass = entry.getKey();
                    var json = entry.getValue();

                    for (int i = 0; i < e2.getValue(); i++) {
                        Ant ant = mobService.createMob(antClass, json);
                        ant.setLevel(round / 3 + 1);
                        ant.setTimeCreated(System.currentTimeMillis());

                        // add before entity spawn to be able to change
                        // entity id in spawn packet
                        gamePlayer.getTargetMobs().add(ant);

                        if (ant instanceof RegularAnt regularAnt) {
                            regularAnt.setMidLocation(mid);
                        }

                        var spawnLocation = RandomUtil.getRandomElement(area).getLocation();
                        var entity = ant.createEntity(spawnLocation);
                        entity.setTarget(player);
                        ants.add(ant);
                    }
                }
            }

            data.getAnts().addAll(ants);

            ModTransferManager.get().send(
                    ModTransferChannel.ANT_CHALLENGE_ANTS_SPAWN, gamePlayer, ants);
        });
    }

}
