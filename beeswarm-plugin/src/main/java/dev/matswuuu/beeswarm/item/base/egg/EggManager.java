package dev.matswuuu.beeswarm.item.base.egg;

import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.data.item.egg.Egg;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EggManager {

    BeeService beeService;

    public BeeType getRandomBeeType(Rarity rarity) {
        var types = beeService.getBeeTypes().stream()
                .filter(t -> t.getRarity().equals(rarity))
                .toList();
        return RandomUtil.getRandomElement(types);
    }

    private BeeType getRandomBeeType(Egg egg) {
        return getRandomBeeType(egg._getRarity());
    }

    public BeeType getBeeType(String beeType) {
        return beeService.getBeeTypes().stream()
                .filter(t -> t.getName().equals(beeType))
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

    public Bee transform(Rarity rarity, User user, Bee bee, boolean gifted) {
        var index = user.getBees().indexOf(bee);
        var beeType = getRandomBeeType(rarity);
        var newBee = beeService.createBee(user, beeType, index);
        newBee.setGifted(gifted);
        beeService.increaseBond(newBee, bee.getBond());
        beeService.giftBee(user, bee, newBee, gifted);
        return newBee;
    }


}
