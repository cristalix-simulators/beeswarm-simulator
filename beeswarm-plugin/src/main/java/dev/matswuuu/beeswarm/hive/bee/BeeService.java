package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.hive.bee.ability.AbilityService;
import dev.matswuuu.beeswarm.hive.slot.SlotManager;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.item.base.treat.Treat;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.TreeMap;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BeeService {

    UserRepository userRepository;
    SlotManager slotManager;
    AbilityService abilityService;
    TreeMap<Long, Integer> bondPerLevel;

    public Bee createBee(User user, BeeType beeType, int index) {
        var bee = createBee(beeType);
        var userBees = user.getBees();

        if (userBees.size() - 1 < index) {
            userBees.add(bee);
        } else {
            var oldBee = userBees.get(index);
            if (oldBee != null && oldBee.getBeeType().getRarity() == Bee.Rarity.EVENT) {
                var eggName = I18NPattern.CERTAIN_EGG_NAME_PATTERN.formatted(oldBee.getBeeType().getName());
                userRepository.changeItemAmount(user, eggName, 1);
            }

            userBees.set(index, bee);
        }

        createEntity(user, bee);
        slotManager.updateSlot(user, index);

        return bee;
    }

    public Bee createBee(BeeType beeType) {
        var abilities = beeType.getAbilities().stream()
                .map(abilityService::createAbility)
                .toList();
        return new Bee(beeType, abilities);
    }

    public void createEntity(User user, Bee bee) {
        var texture = Utils.getProfileSkull("bee/" + bee.getBeeType().getName() + "_bee");
        ModTransferManager.get().send(
                ModTransferChannel.HIVE_BEE_CREATE, user, user.getBees().indexOf(bee), texture);
    }

    public Bee getBee(User user, String name) {
        return user.getBees().stream()
                .filter(b -> (b != null) && b.getBeeType().getName().equals(name))
                .findAny()
                .orElse(null);
    }

    public void feed(User user, Bee bee, Treat treat, long amount) {
        var beeType = bee.getBeeType();
        var favoriteTreats = beeType.getColor().getFavoriteTreats();

        if (treat.getName().equals(ItemName.STAR_TREAT)) giftBee(user, bee, bee, true);
        log.debug("{}({}) fed bee {} with {}:{}",
                user.getPlayer().getName(), user.getId(), beeType.getName(),
                treat.getName(), amount);

        var isFavorite = favoriteTreats.contains(treat.getName());
        if (isFavorite && amount / 8_000D >= Math.random()) // 0.0125% (100 / 0.0125)
            giftBee(user, bee, bee, true);

        var bond = isFavorite ? 50L : treat.getBond();
        increaseBond(bee, bond * amount);
    }

    public void giftBee(User user, Bee oldBee, Bee newBee, boolean gifted) {
        var userBees = user.getBees();

        if (oldBee != null && oldBee.isGifted()) { // если была одаренной
            var beeType = oldBee.getBeeType();
            var isAnyGifted = userBees.stream().anyMatch(b ->
                    b != null &&
                            !b.equals(oldBee) &&
                            b.getBeeType().getName().equals(beeType.getName()) &&
                            b.isGifted());
            if (!isAnyGifted) {
                userBees.removeGiftedBonus(oldBee);
                userRepository.changeStats(user, beeType.getGiftedBonus(), -1);
            }
        }

        var newBeeIndex = userBees.indexOf(newBee);
        if (gifted && userBees.isGiftedBonusApplied(newBee)) {
            newBee.setGifted(true);
            slotManager.updateSlot(user, newBeeIndex);
            return;
        }

        if (gifted) {
            userBees.addGiftedBonus(newBee);
            userRepository.changeStats(user, newBee.getBeeType().getGiftedBonus(), 1);
        }

        newBee.setGifted(gifted);
        slotManager.updateSlot(user, newBeeIndex);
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

}
