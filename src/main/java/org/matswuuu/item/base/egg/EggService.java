package org.matswuuu.item.base.egg;

import com.google.gson.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.hive.bee.BeeType;
import org.matswuuu.user.User;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.BeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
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

    public void hatch(String beeType, User user, int index, long bond) {
        var json = getBeeType(beeType);
        var newBee = beeService.createBee(user, index, json);

        beeService.increaseBond(user, newBee, bond);
    }

    public void hatch(Egg egg, User user, int index) {
        var json = getRandomBeeType(egg);
        beeService.createBee(user, index, json);
    }

    public void transform(Egg egg, User user, int index, Bee bee) {
        var json = getRandomBeeType(egg);
        var newBee = beeService.createBee(user, index, json);

        beeService.increaseBond(user, newBee, bee.getBond());
    }

    public void transform(Bee.Rarity rarity, User user, int index, Bee bee, boolean gifted) {
        var json = getRandomBeeType(rarity);
        var newBee = beeService.createBee(user, index, json);

        beeService.giftBee(user, bee, gifted);
        beeService.increaseBond(user, newBee, bee.getBond());
    }

}
