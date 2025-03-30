package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.effect.EffectEndEvent;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.I18n;
import org.springframework.stereotype.Component;

@Component
public class PlayerUseBoostItemListener {

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<BoostItem> event) {
        var user = event.getGamePlayer();
        var item = event.getItem();
        var userEffects = user.getEffects();

        var unusable = item.getUnusable();
        for (var unusableItem : unusable) {
            var effects = userEffects.get(unusableItem);
            if (effects == null) continue;

            var itemLocalizedName = item.getLocalizedName();

            for (var effect : effects) {
                var unusableItemLocalizedName = ItemUtil.getLocalizedName(unusableItem);
                I18n.sendTranslatableMessage(user, I18N.BEESWARM_ITEM_BOOST_ITEM_PARALLEL_USAGE,
                        itemLocalizedName, unusableItemLocalizedName, unusableItemLocalizedName);
                new EffectEndEvent<>(user, effect).callEvent();
            }
        }

        var itemName = item.getName();
        if (userEffects.containsKey(itemName)) {
            for (var effect : userEffects.get(itemName)) {
                new EffectEndEvent<>(user, effect).callEvent();
            }
        }

        new EffectStartEvent<>(user, item).callEvent();
    }

}