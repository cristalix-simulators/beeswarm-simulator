package dev.matswuuu.beeswarm.bee.service;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.hive.bee.ability.AbilityService;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.hive.SlotManager;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.item.base.treat.Treat;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeService {

    UserRepository userRepository;
    SlotManager slotManager;
    AbilityService abilityService;
    List<BeeType> beeTypes;

    public List<BeeType> getBeeTypes() {
        beeTypes.sort(Comparator.comparing(BeeType::rarity));
        return beeTypes;
    }

    public Bee createBee(User user, BeeType beeType, int index) {
        var bee = createBee(beeType);
        var userBees = user.getBees();

        if (userBees.size() - 1 < index) {
            userBees.add(bee);
        } else {
            var oldBee = userBees.get(index);
            if (oldBee != null) {
                var oldRarity = oldBee.getBeeType().rarity();
                if (oldRarity == Bee.Rarity.EVENT || oldRarity == Bee.Rarity.SECRET) {
                    var eggName = I18NPattern.CERTAIN_EGG_NAME_PATTERN.formatted(oldBee.getBeeType().name());
                    userRepository.changeItemAmount(user, eggName, 1);
                }
            }

            userBees.set(index, bee);
        }

        createEntity(user, bee);
        slotManager.updateSlot(user, index);

        return bee;
    }

    public Bee createBee(BeeType beeType) {
        var map = new HashMap<String, AbstractAbility>();
        for (var e : beeType.abilities().entrySet()) {
            var name = e.getKey();
            var ability = abilityService.createAbility(name, e.getValue());
            map.put(name, ability);
        }
        return new Bee(beeType, map);
    }

    public void createEntity(User user, Bee bee) {
        var index = user.getBees().indexOf(bee);
        var beeType = bee.getBeeType();
        ModTransferManager.get().send(
                MessageChannel.HIVE_BEE_CREATE, user, beeType.name(), index);
    }

    public void feed(User user, Bee bee, Treat treat, long amount) {
        var beeType = bee.getBeeType();
        var treatName = treat.getName();

        log.info("{}({}) fed bee {} with {}:{}",
                user.getPlayer().getName(), user.getId(), beeType.name(),
                treatName, amount);

        var favoriteTreats = beeType.color().getFavoriteTreats();
        var isFavorite = favoriteTreats.contains(treatName);
        if (treatName.equals(ItemName.STAR_TREAT)) {
            giftBee(user, bee, bee, true);
        } else if (beeType.rarity().isCanBeGiftedByTreat()) {
            if (isFavorite && amount / 8_000D >= Math.random()) { // 0.0125% (100 / 0.0125)
                giftBee(user, bee, bee, true);
            }
        }

        var bond = isFavorite ? 50L : treat.getBond();
        feedBee(user, bee, bond * amount);
    }

    public void giftBee(User user, Bee oldBee, Bee newBee, boolean gifted) {
        var userBees = user.getBees();

        if (oldBee != null && oldBee.isGifted()) { // если была одаренной
            var beeType = oldBee.getBeeType();
            var isAnyGifted = userBees.stream()
                    .filter(Objects::nonNull)
                    .filter(b -> !b.equals(oldBee))
                    .anyMatch(b -> b.getBeeType().name().equals(beeType.name()) && b.isGifted());
            if (!isAnyGifted) {
                userBees.removeGiftedBonus(oldBee);
                StatUtil.merge(user, beeType.giftedBonus(), -1);
            }
        }

        if (gifted && userBees.isGiftedBonusApplied(newBee)) {
            newBee.setGifted(true);
            slotManager.updateSlot(user, newBee);
            return;
        }

        if (gifted) {
            userBees.addGiftedBonus(newBee);
            StatUtil.merge(user, newBee.getBeeType().giftedBonus(), 1);
        }

        newBee.setGifted(gifted);
        slotManager.updateSlot(user, newBee);
    }

    public void increaseBond(Bee bee, long b) {
        bee.setBond(bee.getBond() + b);
    }

    public void feedBee(User gamePlayer, Bee bee, long bond) {
        var statMap = gamePlayer.getStatMap();
        bond = (long) (bond * statMap.getValue(StatName.BOND_TREATS));
        bee.setBond(bee.getBond() + bond);

        slotManager.updateSlot(gamePlayer, bee);
    }

}
