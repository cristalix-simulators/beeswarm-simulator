package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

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
            if (user.getTargetMobs().isEmpty()) {
                var field = fieldService.getField(player);
                if (field == null) continue;

                for (var bee : user.getBees()) {
                    if (bee != null && checkCooldown(bee, user))
                        abilityService.createToken(bee, user, AbstractAbility.AbilityType.POLLEN,
                                field.getRandomFlowerBlock().getBlock().getLocation());
                }
            } else {
                for (var bee : user.getBees()) {
                    if (bee != null && checkCooldown(bee, user))
                        abilityService.createToken(bee, user, AbstractAbility.AbilityType.ATTACK,
                                player.getLocation());
                }
            }
        }
    }

    private boolean checkCooldown(Bee bee, User user) {
        var current = System.currentTimeMillis();
        if (bee.getNextToken() > current) return false;

        var rate = user.getStats().get(Stats.BEE_ABILITY_RATE);
        var random = new Random();
        var randomTime = random.nextInt(30, 40);
        var cooldown = randomTime - randomTime * rate;
        bee.setNextToken((long) (current + cooldown * 1_000));

        return true;
    }

}
