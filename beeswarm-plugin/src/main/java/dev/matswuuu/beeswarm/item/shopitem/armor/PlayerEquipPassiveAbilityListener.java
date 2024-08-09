package dev.matswuuu.beeswarm.item.shopitem.armor;

import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserRemovePassiveAbilityEvent;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

@Component
public class PlayerEquipPassiveAbilityListener implements Listener {

    @GenericEventHandler
    public void onUserEquipPassiveAbility(UserEquipPassiveAbilityEvent<?> event) {
        var ability = event.getPassiveAbility();
        var buffs = ability.getBuffs();
        var characteristics = buffs.entrySet().stream()
                .map(e -> I18n.of("beeswarm.buff", e.getKey().getName(), Utils.formatNumber(e.getValue() * 100)))
                .toList();

        ModTransferManager.get().send("bss:add_passive", event.getGamePlayer(),
                ability.getName(),
                ability.getLocalizedName(),
                characteristics,
                ability.getTexture()
        );
    }

    @EventHandler
    public void onUserRemovePassiveAbility(UserRemovePassiveAbilityEvent event) {
        var user = event.getGamePlayer();
        var ability = event.getPassiveAbility();
        ModTransferManager.get().send("bss:remove_passive", user, ability.getName());
    }

}
