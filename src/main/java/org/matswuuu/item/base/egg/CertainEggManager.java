package org.matswuuu.item.base.egg;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.invoice.UserDonateEvent;
import org.matswuuu.hive.SlotManager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.MessageUtil;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.invoice.TransactionCategory;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class CertainEggManager implements InitializableManager {

    UserRepository userRepository;
    ItemManager itemManager;
    BeeManager beeManager;
    EggManager eggManager;

    @Override
    public void initialize() {
        val itemList = itemManager.getItemList();

        for (val v : beeManager.getBeeTypes().values()) {
            for (val j : v) {
                val jsonObject = j.getAsJsonObject();
                val beeType = jsonObject.get("name").getAsString();
                val beeLocalizedName = jsonObject.get("localizedName").getAsString();
                val name = STR."certain_egg_\{beeType}";
                val description = I18n.of("beeswarm.item.egg.certainegg.description", beeLocalizedName);

                itemList.add(new CertainEgg(name, description, beeType));
            }
        }
    }

    public CertainEgg getCertainEgg(String beeType) {
        return (CertainEgg) itemManager.getItem(STR."certain_egg_\{beeType}");
    }

    public void hatch(CertainEgg egg, User user, int index) {
        val json = eggManager.getJsonType(egg.getBeeType());
        beeManager.createBee(user, index, json);
    }

    public void transform(CertainEgg egg, User user, int index, Bee bee) {
        val json = eggManager.getJsonType(egg.getBeeType());
        val newBee = beeManager.createBee(user, index, json);

        beeManager.increaseBond(user, newBee, bee.getBond());
    }

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        if (event.getCategory() != TransactionCategory.PET) return;

        val user = event.getUser();
        val name = event.getName();
        val egg = getCertainEgg(name);

        val limitedItemsPurchased = user.getLimitedItemsPurchased();
        if (limitedItemsPurchased.containsKey(name)) {
            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
            return;
        }

        limitedItemsPurchased.put(name, 1);
        userRepository.changeItemAmount(user, egg, 1);
    }

}
