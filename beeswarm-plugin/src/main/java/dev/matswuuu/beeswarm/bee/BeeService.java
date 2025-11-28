package dev.matswuuu.beeswarm.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.bee.configuration.BeeConfiguration;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotService;
import dev.matswuuu.beeswarm.hive.bee.ability.AbilityService;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.data.item.ItemName;
import dev.matswuuu.beeswarm.data.item.treat.Treat;
import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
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

    BeeSwarmGamePlayerService playerService;
    HiveSlotService hiveSlotService;
    AbilityService abilityService;
    QuestService questService;
    BeeConfiguration beeConfiguration;

    public List<BeeType> getBeeTypes() {
        var beeTypes = beeConfiguration.getBeeTypes();
        beeTypes.sort(Comparator.comparing(BeeType::getRarity));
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
                var oldRarity = oldBee.getBeeType().getRarity();
                if (oldRarity == Rarity.EVENT || oldRarity == Rarity.SECRET) {
                    var eggName = I18NPattern.CERTAIN_EGG_NAME_PATTERN.formatted(oldBee.getBeeType().getName());
                    playerService.addItem(user, eggName, 1);
                }
            }

            userBees.set(index, bee);
        }

        createEntity(user, bee);
        hiveSlotService.updateSlot(user, index);

        return bee;
    }

    public Bee createBee(BeeType beeType) {
        var bee = new Bee();
        bee.setBeeType(beeType);

        var map = new HashMap<String, AbstractAbility>();
        for (var e : beeType.getAbilities().entrySet()) {
            var name = e.getKey();
            var ability = abilityService.createAbility(name, e.getValue());
            map.put(name, ability);
        }
        bee.setAbilities(map);

        return bee;
    }

    public void createEntity(User user, Bee bee) {
        var index = user.getBees().indexOf(bee);
        var beeType = bee.getBeeType();
        ModTransferManager.get().send(
                MessageChannel.HIVE_BEE_CREATE, user, beeType.getName(), index);
    }

    public long getFeedXp(User gamePlayer, Bee bee, Treat treat) {
        var bond = treat.getBond();
        var favoriteTreats = bee.getBeeType().getColor().getFavoriteTreats();
        if (favoriteTreats.contains(treat.getName())) {
            bond *= beeConfiguration.getFavouriteTreatMultiplier();
        }
        return getFeedXp(gamePlayer, bond);
    }

    public long getFeedXp(User gamePlayer, long baseBond) {
        var statMap = gamePlayer.getStatMap();
        var bond = (int) (baseBond * statMap.getValue(StatName.BOND_TREATS));
        return bond;
    }

    public void feed(User gamePlayer, Bee bee, Treat treat, long amount) {
        var beeType = bee.getBeeType();
        var treatName = treat.getName();

        log.info("{}({}) fed bee {} with {}:{}",
                gamePlayer.getPlayer().getName(), gamePlayer.getId(), beeType.getName(),
                treatName, amount);

        var favoriteTreats = beeType.getColor().getFavoriteTreats();
        var isFavorite = favoriteTreats.contains(treatName);
        if (treatName.equals(ItemName.STAR_TREAT)) {
            giftBee(gamePlayer, bee, bee, true);
        } else if (canBeGiftedWithTreat(bee.getBeeType().getRarity())) {
            if (isFavorite && (double) amount / getTreatGiftAmount() >= RandomUtils.nextDouble(0, 1)) { // 0.0125% (100 / 0.0125)
                giftBee(gamePlayer, bee, bee, true);
            }
        }

        var bond = getFeedXp(gamePlayer, bee, treat);
        feedBee(gamePlayer, bee, bond * amount);
    }

    public void giftBee(User user, Bee oldBee, Bee newBee, boolean gifted) {
        var userBees = user.getBees();

        if (oldBee != null && oldBee.isGifted()) { // если была одаренной
            var beeType = oldBee.getBeeType();
            var isAnyGifted = userBees.stream()
                    .filter(Objects::nonNull)
                    .filter(b -> !b.equals(oldBee))
                    .anyMatch(b -> b.getBeeType().getName().equals(beeType.getName()) && b.isGifted());
            if (!isAnyGifted) {
                userBees.removeGiftedBonus(oldBee);
                StatUtil.merge(user, beeType.getGiftedBonus(), -1);
            }
        }

        if (gifted && userBees.isGiftedBonusApplied(newBee)) {
            newBee.setGifted(true);
            hiveSlotService.updateSlot(user, newBee);
            return;
        }

        if (gifted) {
            userBees.addGiftedBonus(newBee);
            StatUtil.merge(user, newBee.getBeeType().getGiftedBonus(), 1);
        }

        newBee.setGifted(gifted);
        hiveSlotService.updateSlot(user, newBee);
    }

    public void increaseBond(Bee bee, long b) {
        bee.setBond(bee.getBond() + b);
    }

    public void feedBee(User gamePlayer, Bee bee, long bond) {
        increaseBond(bee, bond);
        hiveSlotService.updateSlot(gamePlayer, bee);
        questService.updateProgress(gamePlayer, QuestRequirement.RAISE_BEE_LEVEL);
    }

    public boolean canBeGiftedWithTreat(Rarity rarity) {
        return beeConfiguration.getTreatGiftable().contains(rarity);
    }

    public int getTreatGiftAmount() {
        return beeConfiguration.getTreatGiftAmount();
    }

}
