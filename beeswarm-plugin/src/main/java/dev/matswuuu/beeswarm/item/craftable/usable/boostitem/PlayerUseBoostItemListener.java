package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.usable.StatBoosterItem;
import dev.matswuuu.beeswarm.effect.EffectService;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerUseBoostItemListener {

    EffectService effectService;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<StatBoosterItem> event) {
        var gamePlayer = event.getGamePlayer();
        var item = event.getItem();
        var userEffects = gamePlayer.getEffects();

        for (var unusableItem : item.getUnusable()) {
            var effects = userEffects.get(unusableItem);
            if (!effects.isEmpty()) {
                var itemLocalizedName = item.getLocalizedName();
                var unusableItemLocalizedName = I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(unusableItem);
                I18n.sendTranslatableMessage(gamePlayer, I18N.BEESWARM_ITEM_BOOST_ITEM_PARALLEL_USAGE,
                        itemLocalizedName, unusableItemLocalizedName, unusableItemLocalizedName);
                event.setAmount(0);
                return;
            }
        }

        var itemName = item.getName();
        if (userEffects.containsKey(itemName)) {
            for (var effect : userEffects.get(itemName)) {
                effectService.removeEffect(gamePlayer, effect);
            }
        }

        new EffectStartEvent<>(gamePlayer, item).callEvent();
    }

}