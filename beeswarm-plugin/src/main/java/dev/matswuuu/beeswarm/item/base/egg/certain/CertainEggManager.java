package dev.matswuuu.beeswarm.item.base.egg.certain;

import dev.matswuuu.beeswarm.event.user.invoice.GamePlayerDonateEvent;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.bee.service.BeeService;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CertainEggManager {

    UserRepository userRepository;
    BeeService beeService;
    List<BeeType> beeTypes;

    private BeeType getBeeType(CertainEgg egg) {
        var name = egg.getBeeType();
        return beeTypes.stream()
                .filter(type -> type.name().equals(name))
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

    @GenericEventHandler
    public void onUserDonate(GamePlayerDonateEvent event) {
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
