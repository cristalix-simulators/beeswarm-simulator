package dev.matswuuu.beeswarm.item.equipable;

import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.passive.PassiveAbilityService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserEquipShopItemListener {

    PassiveAbilityService passiveAbilityService;

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onUserEquipShopItem(StativeEquippedEvent<EquipableItem> event) {
        var gamePlayer = event.getGamePlayer();
        var equipableItem = event.getStative();
        var part = equipableItem.getPart();
        var previous = gamePlayer.getEquipment(part);

        if (!equipableItem.equals(previous) && previous != null) {
            new StativeUnequippedEvent<>(gamePlayer, previous).callEvent();
        }

        gamePlayer.setEquipment(part, equipableItem);
        passiveAbilityService.updatePassives(gamePlayer);
    }

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onStativeUnequipped(StativeUnequippedEvent<EquipableItem> event) {
        var gamePlayer = event.getGamePlayer();
        var equipableItem = event.getStative();
        var part = equipableItem.getPart();
        gamePlayer.removeEquipment(part);
        passiveAbilityService.updatePassives(gamePlayer);
    }

}
