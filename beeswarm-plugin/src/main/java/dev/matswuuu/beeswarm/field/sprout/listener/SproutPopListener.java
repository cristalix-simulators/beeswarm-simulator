package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.event.field.sprout.SproutRemoveEvent;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

import java.util.HashMap;

@Component
public class SproutPopListener {

    @GenericEventHandler(inheritedEvents = true, priority = EventPriority.MONITOR)
    public void onSproutRemove(SproutRemoveEvent event) {
        var sprout = event.getSprout();
        sprout.getBlocks().forEach(b -> b.setType(Material.AIR));
        Wada.get().getWorldTextModule().removeTextGlobal(sprout.getWorldText());
    }

    @GenericEventHandler
    public void onSproutPop(SproutPopEvent event) {
        var sprout = event.getSprout();

        var field = event.getField();
        var rewards = sprout.getItems().stream()
                .filter(i -> i.color() == field.getFieldColor() || i.color() == Field.FieldColor.ANY)
                .toList();

        var required = sprout.getRequired();
        var summoner = sprout.getSummoner();

        for (var e : sprout.getCollected().entrySet()) {
            var uuid = e.getKey();
            var player = Bukkit.getPlayer(uuid);
            if (player == null || !player.isOnline()) continue;

            var pollen = e.getValue();
            var rewardPercent = pollen / (double) required;
            if (uuid.equals(summoner)) rewardPercent += 0.1;

            var receivedRewards = new HashMap<String, Long>();
            for (var reward : rewards) {
                var min = reward.min();
                var max = reward.max();
                var amount = min >= max ? max : RandomUtils.nextLong(min, max);
                amount = (int) (amount * rewardPercent) + 1;

                receivedRewards.put(reward.itemName(), amount);
            }

            new RewardUserEvent(UserUtil.getUser(player), I18N.BEESWARM_SPROUT_GOT_REWARD)
                    .setItems(receivedRewards)
                    .callEvent();
        }
    }

}
