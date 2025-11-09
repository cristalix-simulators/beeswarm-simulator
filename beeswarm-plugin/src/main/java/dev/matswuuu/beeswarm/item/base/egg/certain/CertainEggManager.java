package dev.matswuuu.beeswarm.item.base.egg.certain;

import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.bee.configuration.BeeConfiguration;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.data.item.egg.CertainEgg;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.guide.GuideService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CertainEggManager {

    BeeService beeService;

    private BeeType getBeeType(CertainEgg egg) {
        var name = egg.getBeeType();
        return beeService.getBeeTypes().stream()
                .filter(type -> type.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public Bee hatch(CertainEgg egg, User user, int index) {
        var beeType = getBeeType(egg);
        return beeService.createBee(user, beeType, index);
    }

    public Bee transform(CertainEgg egg, User user, int index, Bee bee) {
        var beeType = getBeeType(egg);
        var newBee = beeService.createBee(user, beeType, index);
        newBee.setGifted(bee.isGifted());
        beeService.increaseBond(newBee, bee.getBond());
        beeService.giftBee(user, bee, newBee, false);
        return newBee;
    }

}
