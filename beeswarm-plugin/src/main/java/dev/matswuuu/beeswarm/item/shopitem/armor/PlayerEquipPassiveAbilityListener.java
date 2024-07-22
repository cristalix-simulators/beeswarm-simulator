package dev.matswuuu.beeswarm.item.shopitem.armor;

import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserRemovePassiveAbilityEvent;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

@Component
public class PlayerEquipPassiveAbilityListener implements Listener {

    @EventHandler
    public void onUserEquipPassiveAbility(UserEquipPassiveAbilityEvent event) {
        var ability = event.getPassiveAbility();
        var buffs = ability.getBuffs();
        if (buffs == null) return;

        var user = event.getGamePlayer();
        var description = buffs.entrySet().stream()
                .map(e -> I18n.of(e.getKey().getName(), e.getValue()))
                .toList();

        new AdvancedModTransfer()
                .writeString(ability.getName())
                .writeString(ability.getLocalizedName())
                .writeStringCollection(description)
                .writeItem(ability.getTexture())
                .send("bss:add_passive", user);
    }

    @EventHandler
    public void onUserRemovePassiveAbility(UserRemovePassiveAbilityEvent event) {
        var user = event.getGamePlayer();
        var ability = event.getPassiveAbility();

        new AdvancedModTransfer()
                .writeString(ability.getName())
                .send("bss:remove_passive", user);
    }

}
