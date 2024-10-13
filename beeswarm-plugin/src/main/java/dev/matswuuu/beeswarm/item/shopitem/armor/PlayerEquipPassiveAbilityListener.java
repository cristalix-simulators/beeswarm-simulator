package dev.matswuuu.beeswarm.item.shopitem.armor;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserRemovePassiveAbilityEvent;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import org.springframework.stereotype.Component;

@Component
public class PlayerEquipPassiveAbilityListener {

    @GenericEventHandler
    public void onUserEquipPassiveAbility(UserEquipPassiveAbilityEvent<?> event) {
        var ability = event.getPassiveAbility();
        ModTransferManager.get().send(ModTransferChannel.PASSIVE_ABILITY_ADD, event.getGamePlayer(),
                ability.getName(),
                ability.getTexture().getType().getId(),
                ItemUtil.getInventoryLocalizedName(ability.getName()),
                ItemUtil.getCharacteristics(ability.getBuffs(), true)
        );
    }

    @GenericEventHandler
    public void onUserRemovePassiveAbility(UserRemovePassiveAbilityEvent event) {
        var user = event.getGamePlayer();
        var ability = event.getPassiveAbility();
        ModTransferManager.get().send(ModTransferChannel.PASSIVE_ABILITY_REMOVE, user, ability.getName());
    }

}
