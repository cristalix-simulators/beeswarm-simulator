package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.BlockUtil;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import dev.matswuuu.sprukkit.library.util.BlockUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.CustomProfile;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.permissions.StaffGroups;
import ru.cristalix.core.tab.ITabService;

import java.util.Random;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AbilityCreateTask implements Runnable {

    GamePlayerService gamePlayerService;
    FieldService fieldService;
    AbilityService abilityService;

    @Override
    public void run() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var player = user.getPlayer();
            var playerLocation = player.getLocation();

            if (user.getTargetMobs().isEmpty()) {
                var field = fieldService.getField(player);
                if (field == null) continue;

                var radius = 6;
                var flowerBlocks = BlockUtils.getVolume(
                        playerLocation.clone().add(-radius, 0, -radius),
                        playerLocation.clone().add(radius, 0, radius)
                ).stream().filter(b -> fieldService.getFlowerBlock(b) != null).toList();
                if (flowerBlocks.isEmpty()) continue;

                for (var bee : user.getBees()) {
                    if (checkCooldown(bee, user))
                        abilityService.createToken(bee, user, AbstractAbility.AbilityType.POLLEN,
                                RandomUtil.getRandomElement(flowerBlocks));
                }
            } else {
                for (var bee : user.getBees()) {
                    if (checkCooldown(bee, user))
                        abilityService.createToken(bee, user, AbstractAbility.AbilityType.ATTACK,
                                playerLocation);
                }
            }
        }
    }

    private void setCooldown(User user, Bee bee) {
        var rate = user.getStats().get(Stats.BEE_ABILITY_RATE);
        var randomTime = RandomUtils.nextInt(30, 45);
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
