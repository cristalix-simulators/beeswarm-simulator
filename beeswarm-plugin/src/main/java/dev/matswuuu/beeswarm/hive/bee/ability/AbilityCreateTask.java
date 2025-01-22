package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.BlockUtils;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import dev.matswuuu.sprukkit.library.util.WorldUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Nullable;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AbilityCreateTask {

    GamePlayerService gamePlayerService;
    FieldService fieldService;
    AbilityService abilityService;

    SchedulerService schedulerService;

    @Async
    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.SECONDS)
    public void spawn() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var player = user.getPlayer();
            var playerLocation = player.getLocation();

            var radius = 6;
            var area = BlockUtils.getVolume(
                    playerLocation.clone().add(-radius, 0, -radius),
                    playerLocation.clone().add(radius, 0, radius)
            );

            AbstractAbility.AbilityType abilityType;
            if (user.getTargetMobs().isEmpty()) {
                var field = fieldService.getField(player);
                if (field == null) continue;

                abilityType = AbstractAbility.AbilityType.POLLEN;
                area.removeIf(b -> fieldService.getFlowerBlock(b) == null);
            } else {
                abilityType = AbstractAbility.AbilityType.ATTACK;
                area.removeIf(b -> {
                    var type = b.getBlock().getType();
                    return type.isSolid() || type.id >= 3_000;
                });
            }


            if (!area.isEmpty()) {
                for (var bee : user.getBees()) {
                    if (checkCooldown(bee, user)) {
                        schedulerService.runTask(() -> {
                            abilityService.createToken(bee, user, abilityType,
                                    RandomUtil.getRandomElement(area));
                        });
                    }
                }
            }
        }
    }

    private void setCooldown(User user, Bee bee) {
        var rate = user.getStatMap().getValue(StatName.BEE_ABILITY_RATE);
        var randomTime = RandomUtils.nextInt(25, 75);
        var cooldown = (long) (randomTime - randomTime * rate);
        bee.setNextToken(System.currentTimeMillis() + cooldown * 1_000);
    }

    private boolean checkCooldown(Bee bee, User user) {
        if (bee == null) return false;
        var next = bee.getNextToken();

        if (next == 0) {
            setCooldown(user, bee);
            return false;
        } else if (System.currentTimeMillis() > next) {
            setCooldown(user, bee);
            return true;
        }

        return false;
    }

}
