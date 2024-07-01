package org.matswuuu.item.base.egg;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.invoice.UserDonateEvent;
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
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public final class CertainEggService implements Listener {

    UserRepository userRepository;
    ItemService itemService;
    BeeService beeService;

    public void hatch(CertainEgg egg, User user, int index) {
        beeService.createBee(user, index, egg.getBeeType());
    }

    public void transform(CertainEgg egg, User user, int index, Bee bee) {
        val newBee = beeService.createBee(user, index, egg.getBeeType());
        beeService.increaseBond(user, newBee, bee.getBond());
    }

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        if (event.getCategory() != TransactionCategory.PET) return;

        val user = event.getUser();
        val name = event.getName();
        val egg = itemService.getItem("certain_egg_" + name);

        val limitedItemsPurchased = user.getLimitedItemsPurchased();
        if (limitedItemsPurchased.containsKey(name)) {
            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
            return;
        }

        limitedItemsPurchased.put(name, 1);
        userRepository.changeItemAmount(user, egg, 1);
    }

}
