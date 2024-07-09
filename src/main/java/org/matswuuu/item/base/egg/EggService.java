package org.matswuuu.item.base.egg;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.hive.bee.BeeType;
import org.matswuuu.user.data.User;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.BeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EggService {

    BeeService beeService;
    List<BeeType> beeTypes;

    private BeeType getRandomBeeType(Bee.Rarity rarity) {
        var types = beeTypes.stream()
                .filter(t -> t.getRarity().equals(rarity))
                .toList();

        var random = new Random();
        return types.get(random.nextInt(types.size()));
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
        beeService.increaseBond(user, bee, bond);
    }

    public void hatch(Egg egg, User user, int index) {
        var beeType = getRandomBeeType(egg);
        beeService.createBee(user, beeType, index);
    }

    public void transform(Egg egg, User user, int index, Bee bee) {
        var beeType = getRandomBeeType(egg);
        var newBee = beeService.createBee(user, beeType, index);
        beeService.increaseBond(user, newBee, bee.getBond());
    }

    public void transform(Bee.Rarity rarity, User user, int index, Bee bee, boolean gifted) {
        var beeType = getRandomBeeType(rarity);
        var newBee = beeService.createBee(user, beeType, index);
        beeService.increaseBond(user, newBee, bee.getBond());
        beeService.giftBee(user, bee, gifted);
    }

}
