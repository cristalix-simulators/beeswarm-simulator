package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.event.field.sprout.SproutRemoveEvent;
import dev.matswuuu.beeswarm.event.user.item.ItemAmountChangeEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.Wada;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SproutPopListener implements Listener {

    UserRepository userRepository;

    @GenericEventHandler(inheritedEvents = true, priority = EventPriority.MONITOR)
    public void onSproutRemove(SproutRemoveEvent event) {
        var sprout = event.getSprout();
        sprout.getBlocks().forEach(b -> b.setType(Material.AIR));
        Wada.get().getWorldTextModule().removeTextGlobal(sprout.getWorldText());
    }

    @EventHandler
    public void onSproutPop(SproutPopEvent event) {
        var sprout = event.getSprout();

        var field = event.getField();
        var rewards = sprout.getItems().stream()
                .filter(i -> i.color() == field.getFieldColor() || i.color() == Field.FieldColor.ANY)
                .toList();

        var required = sprout.getRequired();
        var summoner = sprout.getSummoner();
        var random = new Random();
        for (var e : sprout.getCollected().entrySet()) {
            var uuid = e.getKey();
            var player = Bukkit.getPlayer(uuid);
            if (player == null || !player.isOnline()) continue;

            var pollen = e.getValue();
            var rewardPercent = pollen / (double) required;
            if (summoner == uuid) rewardPercent += 0.1;

            var receivedRewards = new HashMap<String, Integer>();
            for (var reward : rewards) {
                var min = reward.min();
                var max = reward.max();
                var amount = min >= max ? max : random.nextInt(min, max);
                amount = (int) (amount * rewardPercent);

                if (amount >= 1) receivedRewards.put(reward.itemName(), amount);
            }

            var user = UserUtil.getUser(player);
            var components = new ArrayList<BaseComponent>();
            for (var e1 : receivedRewards.entrySet()) {
                var amount = e1.getValue();
                var item = userRepository.changeItemAmount(user, e1.getKey(), amount);

                components.add(new TranslatableComponent(
                        I18n.of(item.getLocalizedName(), I18n.of("beeswarm.util.amount", amount))));

            }

            var component = new TranslatableComponent("beeswarm.sprout.pop");
            component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    components.toArray(BaseComponent[]::new)));

            player.sendMessage(component);
        }
    }

}
