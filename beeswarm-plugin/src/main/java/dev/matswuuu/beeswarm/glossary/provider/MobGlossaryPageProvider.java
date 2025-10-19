package dev.matswuuu.beeswarm.glossary.provider;

import dev.matswuuu.beeswarm.entity.mob.EnemyMobService;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.payload.glossary.GlossaryMobPageLoadPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.LinkedHashMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MobGlossaryPageProvider implements GlossaryPageProvider {

    EnemyMobService enemyMobService;
    BeeSwarmWorldService beeSwarmWorldService;

    @Override
    public String getPage() {
        return "mob";
    }

    @Override
    public Object load(User gamePlayer) {
        var mobs = gamePlayer.getMobs().stream()
                .sorted(Comparator.comparingInt(EnemyMob::getLevel))
                .toList();

        var mobDataMap = new LinkedHashMap<String, GlossaryMobPageLoadPayload.MobData>();
        for (var mob : mobs) {
            var spawnLocation = enemyMobService.getSpawnLocation(mob);
            var world = beeSwarmWorldService.getBeeSwarmWorld(spawnLocation.getWorld()).getName();
            var point = new V3(spawnLocation.getX(), spawnLocation.getY(), spawnLocation.getZ());

            var mobData = GlossaryMobPageLoadPayload.MobData.builder()
                    .name(mob.getOriginalName())
                    .level(mob.getLevel())
                    .damage(mob.getDamage())
                    .maxHealth(mob.getMaxHealth())
                    .respawnDuration(mob.getRespawnCooldown())
                    .reward(mob.getReward())
                    .spawnWorld(world)
                    .spawnPoint(point)
                    .build();
            mobDataMap.put(mob.getOriginalName(), mobData);
        }

        return new GlossaryMobPageLoadPayload(getPage(), mobDataMap);
    }

}
