package org.matswuuu.item.base.egg.certain;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.invoice.UserDonateEvent;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.MessageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.invoice.TransactionCategory;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CertainEggService implements Listener {

    UserRepository userRepository;
    ItemService itemService;
    BeeService beeService;

    public void hatch(CertainEgg egg, User user, int index) {
        beeService.createBee(user, egg.getBeeType(), index);
    }

    public void transform(CertainEgg egg, User user, int index, Bee bee) {
        var newBee = beeService.createBee(user, egg.getBeeType(), index);
        beeService.increaseBond(user, newBee, bee.getBond());
    }

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        if (event.getCategory() != TransactionCategory.PET) return;

        var user = event.getGamePlayer();
        var name = event.getName();
        var egg = itemService.getItem("certain_egg_" + name);

        var limitedItemsPurchased = user.getLimitedItemsPurchased();
        if (limitedItemsPurchased.containsKey(name)) {
            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
            return;
        }

        limitedItemsPurchased.put(name, 1);
        userRepository.changeItemAmount(user, egg, 1);
    }

}
