package dev.matswuuu.beeswarm.item.base.egg;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EggManager {

    BeeService beeService;
    List<BeeType> beeTypes;

    private BeeType getRandomBeeType(Bee.Rarity rarity) {
        var types = beeTypes.stream()
                .filter(t -> t.getRarity().equals(rarity))
                .toList();
        return RandomUtil.getRandomElement(types);
    }

    private BeeType getRandomBeeType(Egg egg) {
        return getRandomBeeType(egg.getRarity());
    }

    public BeeType getBeeType(String beeType) {
        return beeTypes.stream()
                .filter(t -> t.getName().equals(beeType))
                .findFirst()
                .orElse(null);
    }

    public void hatch(String beeTypeName, User user, int index, long bond) {
        var beeType = getBeeType(beeTypeName);
        var bee = beeService.createBee(user, beeType, index);
        beeService.increaseBond(bee, bond);
    }

    public void hatch(Egg egg, User user, int index) {
        var beeType = getRandomBeeType(egg);
        beeService.createBee(user, beeType, index);
    }

    public void transform(Egg egg, User user, int index, Bee bee) {
        var beeType = getRandomBeeType(egg);
        var newBee = beeService.createBee(user, beeType, index);
        newBee.setGifted(bee.isGifted());
        beeService.increaseBond(newBee, bee.getBond());
        beeService.giftBee(user, bee, newBee, false);
    }

    public void transform(Bee.Rarity rarity, User user, int index, Bee bee, boolean gifted) {
        var beeType = getRandomBeeType(rarity);
        var newBee = beeService.createBee(user, beeType, index);
        newBee.setGifted(gifted);
        beeService.increaseBond(newBee, bee.getBond());
        beeService.giftBee(user, bee, newBee, gifted);
    }

}
