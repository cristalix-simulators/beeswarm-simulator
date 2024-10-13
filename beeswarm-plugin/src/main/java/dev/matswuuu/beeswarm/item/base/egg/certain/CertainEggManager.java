package dev.matswuuu.beeswarm.item.base.egg.certain;

import dev.matswuuu.beeswarm.event.user.invoice.UserDonateEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CertainEggManager {

    UserRepository userRepository;
    BeeService beeService;
    List<BeeType> beeTypes;

    private BeeType getBeeType(CertainEgg egg) {
        var name = egg.getBeeType();
        return beeTypes.stream()
                .filter(type -> type.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public void hatch(CertainEgg egg, User user, int index) {
        beeService.createBee(user, getBeeType(egg), index);
    }

    public void transform(CertainEgg egg, User user, int index, Bee bee) {
        var newBee = beeService.createBee(user, getBeeType(egg), index);
        newBee.setGifted(bee.isGifted());
        beeService.increaseBond(newBee, bee.getBond());
        beeService.giftBee(user, bee, newBee, false);
    }

    @GenericEventHandler
    public void onUserDonate(UserDonateEvent event) {
        var element = event.getElement();
        if (element.category() != TransactionCategory.PET) return;

        var user = event.getGamePlayer();
        var name = element.name();

        var limitedItemsPurchased = user.getLimitedItemsPurchased();
        if (limitedItemsPurchased.containsKey(name)) {
            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
            return;
        }

        limitedItemsPurchased.put(name, 1L);
        userRepository.changeItemAmount(user, "certain-egg-" + name, 1);
    }

}
