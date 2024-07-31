package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.item.base.egg.EggService;
import dev.matswuuu.beeswarm.item.base.jelly.Jelly;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.UserService;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Random;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerUseJellyListener implements Listener {

    EggService eggService;

    @GenericEventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent<Jelly> event) {
        var user = event.getGamePlayer();
        var index = event.getIndex();
        var bee = user.getBees().get(index);
        if (bee == null) {
            log.error("No bee was found for index when player used jelly.");
            return;
        }

        var item = event.getItem();
        var amount = Math.abs(event.getAmount());
        var data = event.getData();
        var rarityRequired = switch (data.readInt()) {
            case 0 -> Bee.Rarity.RARE;
            case 1 -> Bee.Rarity.EPIC;
            case 2 -> Bee.Rarity.LEGENDARY;
            default -> throw new IllegalStateException("Unexpected value: " + data.readInt());
        };
        var requireGiftedness = data.readBoolean();
        var uniqueBees = UserUtil.countUniqueBees(user);

        forAmount: for (int i = 1; i <= amount; i++) {
            var chances = item.getChances();
            var random = new Random().nextInt(100);
            for (var e : chances.entrySet()) {
                var pair = e.getValue();

                if ((pair.getFirst() <= random) && (random <= pair.getSecond())) {
                    var rarity = e.getKey();
                    var gifted = Math.random() <= item.getGiftedChance();

                    if (!gifted && requireGiftedness) continue;
                    if (rarity != rarityRequired) continue;

                    eggService.transform(rarity, user, index, bee, gifted);
                    amount -= i;
                    break forAmount;
                }
            }

            if (i == amount) {
                var gifted = Math.random() <= item.getGiftedChance();
                eggService.transform(Bee.Rarity.RARE, user, index, bee, gifted);
            }
        }

        new UserCompleteTaskEvent(user, QuestRequirement.FEED_TREAT_TO_BEE,
                item.getName(), amount).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.DISCOVER_BEE_TYPE,
                UserUtil.countUniqueBees(user) - uniqueBees).callEvent();
    }
}
