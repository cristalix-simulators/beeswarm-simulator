package org.matswuuu.hive.bee;

import com.google.gson.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.user.UserService;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.field.FieldService;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RepeatingTask(period = 20 * 3)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
public class BeeService extends BukkitRunnable {

    UserRepository userRepository;
    UserService userService;
    FieldService fieldService;
    TreeMap<Long, Integer> bondPerLevel;
    ApplicationContext context;
    Environment environment;

    @Override
    public void run() {
        var random = new Random();
        for (var user : userRepository.getOnlineUsers()) {
            var field = fieldService.getField(user);
            if (field == null) continue;

            if (!user.getTargetMobs().isEmpty()) continue;

            for (var bee : user.getBees().values())
                if (bee != null && random.nextBoolean()) gather(user, bee, field.getRandomFlowerBlock());
        }
    }

    public Bee createBee(User user, int index, BeeType beeType) {
        var bee = new Bee(beeType);
        var abilities = bee.getAbilities();
        for (var abilityName : beeType.getAbilities())
            abilities.put(abilityName, (AbstractAbility) context.getBean(abilityName));

        environment.getProperty()

        var bees = user.getBees();
        var previousBee = bees.get(index);
        if (previousBee != null)
            new AdvancedModTransfer()
                    .writeUUID(previousBee.getUuid())
                    .send("bss:remove_bee", user);

        userService.complete(user, Quest.Requirement.DISCOVER_BEE_TYPE, Map.of("", -countUniqueBees(user)));
        bees.put(index, bee);
        userService.complete(user, Quest.Requirement.DISCOVER_BEE_TYPE, Map.of("", countUniqueBees(user)));

        var name = beeType.getName();
        var texture = Utils.getProfileSkull("bee/" + bee.getBeeType().getName() + "_bee");
        new AdvancedModTransfer()
                .writeUUID(bee.getUuid())
                .writeInt(index)
                .writeInt(beeType.getDamage())
                .writeItem(texture)
                .send("bss:create_bee", user);

        log.info("{}({}) got bee {}",
                user.getPlayer().getName(), user.getUuid(), name);

        return bee;
    }

    private long countUniqueBees(User user) {
        return user.getBees().values().stream()
                .filter(Objects::nonNull)
                .map(b -> b.getBeeType().getName())
                .collect(Collectors.toSet())
                .size();
    }

    public Bee getBee(User user, String name) {
        return user.getBees().values().stream()
                .filter(b -> (b != null) && b.getBeeType().getName().equals(name))
                .findAny()
                .orElse(null);
    }

    public void feed(User user, Bee bee, Treat treat, int amount) {
        var beeType = bee.getBeeType();
        var favoriteTreats = beeType.getColor().getFavoriteTreats();

        if (treat.getName().equals("star_treat")) giftBee(user, bee, true);
        log.info("{}({}) fed bee {} with {}:{}",
                user.getPlayer().getName(), user.getUuid(), beeType.getName(),
                treat.getName(), amount);

        var isFavorite = favoriteTreats.contains(treat.getName());
        if (isFavorite && amount / 8_000d >= Math.random()) // 0.0125% (100 / 0.0125)
            giftBee(user, bee, true);

        var bond = isFavorite ? 50L : treat.getBond();
        increaseBond(user, bee, bond * amount);
    }

    public void giftBee(User user, Bee bee, boolean gifted) {
        if (bee.isGifted() == gifted) return;

        var beeType = bee.getBeeType();
        var similar = user.getBees().values().stream()
                .anyMatch(b -> (b != null) && b.getBeeType().getName()
                        .equals(beeType.getName()) && b.isGifted() == gifted);
        if (similar) return;

        bee.setGifted(gifted);
        userRepository.changeStats(user, beeType.getGiftedBonus(), gifted ? 1 : -1);
    }

    public void increaseBond(User user, Bee bee, long b) {
        bee.setBond(bee.getBond() + b);
        var bond = bee.getBond();

        var floorEntry = bondPerLevel.floorEntry(bond);
        var previousLevel = bee.getLevel();
        if (floorEntry != null)
            bee.setLevel(floorEntry.getValue());

        var higherEntry = bondPerLevel.higherEntry(bond);
        if ((higherEntry != null) && (higherEntry.getKey() <= bond))
            bee.setLevel(higherEntry.getValue());

        var currentLevel = bee.getLevel();

        if (previousLevel != currentLevel) {
            for (int i = 1; i <= currentLevel; i++)
                userService.complete(user, Quest.Requirement.RAISE_BEE_LEVEL, Map.of(String.valueOf(i), 1L));
        }
    }

    public long getAverage(User user) {
        var bees = user.getBees();

        var beesAmount = bees.values().stream()
                .filter(Objects::nonNull)
                .count();

        var total = 0;
        for (var b : bees.values()) {
            if (b != null) total += b.getLevel();
        }

        return total / beesAmount;
    }

    private void gather(User user, Bee bee, FlowerBlock fb) {
        var pollen = bee.getGatherAmount() * user.getStats().get(Stats.BEE_POLLEN) *
                (bee.isGifted() ? 1.5 : 1);
        userService.collectPollen(user, fb, pollen);
    }

    public long countBees(User user) {
        return user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();
    }

}
