package dev.matswuuu.beeswarm.service.amulet.upgrade;

import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletUpgradeService {

    AmuletService amuletService;

    public boolean upgradeAmulet(User gamePlayer, Amulet amulet) {
        var amuletDefinition = amuletService.getAmuletDefinition(amulet.getName());
        var gamePlayerItems = gamePlayer.getItems();
        var upgradeItems = amuletDefinition.getUpgradeItems().get(amulet.getLevel());

        for (var e : upgradeItems.entrySet()) {
            var itemName = e.getKey();
            var requiredAmount = e.getValue();
            var amount = gamePlayerItems.containsKey(itemName) ?
                    gamePlayerItems.get(itemName).getAmount() : 0;
            if (amount < requiredAmount) return false;
        }

        var stats = amulet.getStats();
        stats.replaceAll((_, value) -> value * 1.15F);
        amulet.setLevel(amulet.getLevel() + 1);

        return true;
    }

}
