package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@ConfigurationProperties("kit.start")
@Component
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserCreateKitStartListener {

    BeeSwarmGamePlayerService playerService;
    ItemModifierService itemModifierService;

    @NonFinal
    Map<String, Long> items;

    @GenericEventHandler
    public void onGamePlayerCreate(GamePlayerCreateEvent<User> event) {
        var user = event.getGamePlayer();
        var limitedItemsPurchased = user.getLimitedItemsPurchased();
        for (var e : items.entrySet()) {
            var amount = e.getValue();
            var item = playerService.addItem(user, e.getKey(), amount);

            if (item instanceof EquipableItem equipableItem) {
                user.setEquipment(equipableItem.getPart(), equipableItem);
                limitedItemsPurchased.put(item.getName(), amount);
            }
        }

        var modifier = itemModifierService.createModifier("start-modifier-common");
        user.getItems().put(modifier.getName(), modifier);
    }

}
