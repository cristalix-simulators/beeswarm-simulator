package dev.matswuuu.beeswarm.item.base.egg;

import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.bee.service.BeeService;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EggManager {

    BeeService beeService;
    List<BeeType> beeTypes;

    public BeeType getRandomBeeType(Bee.Rarity rarity) {
        var types = beeTypes.stream()
                .filter(t -> t.rarity().equals(rarity))
                .toList();
        return RandomUtil.getRandomElement(types);
    }

    private BeeType getRandomBeeType(Egg egg) {
        return getRandomBeeType(egg.getRarity());
    }

    public BeeType getBeeType(String beeType) {
        return beeTypes.stream()
                .filter(t -> t.name().equals(beeType))
                .findFirst()
                .orElse(null);
    }

    public Bee hatch(Egg egg, User user, int index) {
        var beeType = getRandomBeeType(egg);
        return beeService.createBee(user, beeType, index);
    }

    public Bee transform(Egg egg, User user, int index, Bee bee) {
        var beeType = getRandomBeeType(egg);
        var newBee = beeService.createBee(user, beeType, index);
        newBee.setGifted(bee.isGifted());
        beeService.increaseBond(newBee, bee.getBond());
        beeService.giftBee(user, bee, newBee, false);
        return newBee;
    }

    public Bee transform(Bee.Rarity rarity, User user, int index, Bee bee, boolean gifted) {
        var beeType = getRandomBeeType(rarity);
        var newBee = beeService.createBee(user, beeType, index);
        newBee.setGifted(gifted);
        beeService.increaseBond(newBee, bee.getBond());
        beeService.giftBee(user, bee, newBee, gifted);
        return newBee;
    }

}
