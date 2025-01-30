package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserRepository {

    BeeSwarmGamePlayerService playerService;

    public AbstractItem changeItemAmount(User user, AbstractItem item, long amount) {
        return playerService.addItem(user, item, amount);
    }

    public AbstractItem changeItemAmount(User user, String itemName, long amount) {
        return playerService.addItem(user, itemName, amount);
    }

    public void changeItemAmount(User user, Map<String, Long> items, long multiplier) {
        for (var e : items.entrySet())
            changeItemAmount(user, e.getKey(), e.getValue() * multiplier);
    }

    public void changeHoneyAmount(User user, double amount) {
        user.setHoney(user.getHoney() + amount);
    }

    public void changePollenAmount(User user, double amount) {
        user.setPollen(user.getPollen() + amount);
    }

}
