package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.item.base.egg.EggService;
import dev.matswuuu.beeswarm.item.base.jelly.Jelly;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Random;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerUseJellyListener implements Listener {

    UserRepository userRepository;
    UserService userService;
    EggService eggService;

    @EventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent event) {
        if (!(event.getItem() instanceof Jelly jelly)) return;

        var user = event.getGamePlayer();
        var index = event.getIndex();
        var bee = user.getBees().get(index);
        var amount = event.getAmount();
        var data = event.getData();
        var requireRarity = data.readBoolean();
        var rarityRequired = switch (data.readInt()) {
            case 0 -> Bee.Rarity.RARE;
            case 1 -> Bee.Rarity.EPIC;
            case 2 -> Bee.Rarity.LEGENDARY;
            default -> throw new IllegalStateException("Unexpected value: " + data.readInt());
        };
        var requireGiftedness = data.readBoolean();

        forAmount: for (int i = 1; i <= amount; i++) {
            var chances = jelly.getChances();
            var random = new Random().nextInt(100);
            for (var e : chances.entrySet()) {
                var pair = e.getValue();

                if ((pair.getFirst() <= random) && (random <= pair.getSecond())) {
                    var rarity = e.getKey();
                    var gifted = Math.random() <= jelly.getGiftedChance();

                    if (!gifted && requireGiftedness) continue;
                    if (requireRarity && (rarity != rarityRequired)) continue;

                    eggService.transform(rarity, user, index, bee, gifted);
                    amount -= i;
                    break forAmount;
                }
            }

            if (i == amount) {
                var gifted = Math.random() <= jelly.getGiftedChance();
                eggService.transform(Bee.Rarity.RARE, user, index, bee, gifted);
            }
        }

        userService.complete(user, QuestRequirement.FEED_TREAT_TO_BEE,
                Map.of(jelly.getName(), (long) amount));

        userRepository.changeItemAmount(user, jelly, -event.getAmount());
    }

}
