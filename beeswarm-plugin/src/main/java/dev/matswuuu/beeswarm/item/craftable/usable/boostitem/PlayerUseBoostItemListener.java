package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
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
            if (effects != null) {
                var itemLocalizedName = item.getLocalizedName();

                for (var effect : effects) {
                    var unusableItemLocalizedName = ItemUtil.getLocalizedName(unusableItem);
                    I18n.sendTranslatableMessage(user, I18N.BEESWARM_ITEM_BOOST_ITEM_PARALLEL_USAGE,
                            itemLocalizedName, unusableItemLocalizedName, unusableItemLocalizedName);
                    new UserEffectEndEvent<>(user, effect).callEvent();
                }
            }
        }

        var itemName = item.getName();
        if (userEffects.containsKey(itemName))
            for (var effect : userEffects.get(itemName))
                new UserEffectEndEvent<>(user, effect).callEvent();

        new UserEffectStartEvent<>(user, item).callEvent();
    }

}