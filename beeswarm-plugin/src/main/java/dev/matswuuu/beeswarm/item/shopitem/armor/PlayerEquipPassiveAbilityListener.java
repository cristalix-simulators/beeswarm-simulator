package dev.matswuuu.beeswarm.item.shopitem.armor;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserRemovePassiveAbilityEvent;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

@Component
public class PlayerEquipPassiveAbilityListener implements Listener {

    @GenericEventHandler
    public void onUserEquipPassiveAbility(UserEquipPassiveAbilityEvent<?> event) {
        var ability = event.getPassiveAbility();
        ModTransferManager.get().send(ModTransferChannel.PASSIVE_ABILITY_ADD, event.getGamePlayer(),
                ability.getName(),
                ability.getLocalizedName(),
                ItemUtil.getCharacteristics(ability.getBuffs(), true),
                ability.getTexture()
        );
    }

    @EventHandler
    public void onUserRemovePassiveAbility(UserRemovePassiveAbilityEvent event) {
        var user = event.getGamePlayer();
        var ability = event.getPassiveAbility();
        ModTransferManager.get().send(ModTransferChannel.PASSIVE_ABILITY_REMOVE, user, ability.getName());
    }

}
