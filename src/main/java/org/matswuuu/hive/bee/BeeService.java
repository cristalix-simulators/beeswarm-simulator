package org.matswuuu.hive.bee;

import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.quest.data.QuestRequirement;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.user.UserService;
import org.matswuuu.utils.Utils;
import org.matswuuu.field.FieldService;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BeeService extends BukkitRunnable {

    UserRepository userRepository;
    UserDataService userDataService;
    UserService userService;
    FieldService fieldService;
    TreeMap<Long, Integer> bondPerLevel;

    @Override
    public void run() {
        var random = new Random();
        for (var user : userDataService.getOnlineUsers()) {
            var field = fieldService.getField(user);
            if (field == null) continue;

            if (!user.getTargetMobs().isEmpty()) continue;

            for (var bee : user.getBees())
                if (bee != null && random.nextBoolean()) gather(user, bee, field.getRandomFlowerBlock());
        }
    }

    public Bee createBee(User user, BeeType beeType, int index) {
        var bee = createBee(beeType, index);
        createEntity(user, bee);

        user.getBees().add(index, bee);

        return bee;
    }

    public Bee createBee(BeeType beeType, int index) {
        var bee = new Bee(beeType, index);
        var abilities = bee.getAbilities();
        for (var abilityName : beeType.getAbilities()) {
            // todo: create abilities
        }

//        var uniqueBees = countUniqueBees(user);
//        bees.put(index, bee);
//        userService.complete(user, QuestRequirement.DISCOVER_BEE_TYPE, Map.of("VALUE", countUniqueBees(user) - uniqueBees));

        return bee;
    }

    public void createEntity(User user, Bee bee) {
        var texture = Utils.getProfileSkull("bee/" + bee.getBeeType().getName() + "_bee");
        new AdvancedModTransfer()
                .writeInt(bee.getIndex())
                .writeItem(texture)
                .send("bss:create_bee", user);

    }

    private long countUniqueBees(User user) {
        return user.getBees().stream()
                .filter(Objects::nonNull)
                .map(b -> b.getBeeType().getName())
                .collect(Collectors.toSet())
                .size();
    }

    public Bee getBee(User user, String name) {
        return user.getBees().stream()
                .filter(b -> (b != null) && b.getBeeType().getName().equals(name))
                .findAny()
                .orElse(null);
    }

    public void feed(User user, Bee bee, Treat treat, int amount) {
        var beeType = bee.getBeeType();
        var favoriteTreats = beeType.getColor().getFavoriteTreats();

        if (treat.getName().equals("star_treat")) giftBee(user, bee, true);
        log.info("{}({}) fed bee {} with {}:{}",
                user.getPlayer().getName(), user.getId(), beeType.getName(),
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
        var similar = user.getBees().stream()
                .anyMatch(b -> (b != null) && b.getBeeType().getName()
                        .equals(beeType.getName()) && b.isGifted() == gifted);
        if (similar) return;

        bee.setGifted(gifted);
        userRepository.changeStats(user, beeType.getGiftedBonus(), gifted ? 1 : -1);
    }

    public void increaseBond(Bee bee, long b) {
        bee.setBond(bee.getBond() + b);
        var bond = bee.getBond();

        var floorEntry = bondPerLevel.floorEntry(bond);
        if (floorEntry != null)
            bee.setLevel(floorEntry.getValue());

        var higherEntry = bondPerLevel.higherEntry(bond);
        if ((higherEntry != null) && (higherEntry.getKey() <= bond))
            bee.setLevel(higherEntry.getValue());
    }

    public void increaseBond(User user, Bee bee, long b) {
        var previousLevel = bee.getLevel();
        increaseBond(bee, b);
        var currentLevel = bee.getLevel();

        if (previousLevel != currentLevel) {
            for (int i = 1; i <= currentLevel; i++)
                userService.complete(user, QuestRequirement.RAISE_BEE_LEVEL, Map.of(String.valueOf(i), 1L));
        }
    }

    public long getAverage(User user) {
        var bees = user.getBees();

        var beesAmount = bees.stream()
                .filter(Objects::nonNull)
                .count();

        var total = 0;
        for (var b : bees) {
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
        return user.getBees().stream()
                .filter(Objects::nonNull)
                .count();
    }

}
