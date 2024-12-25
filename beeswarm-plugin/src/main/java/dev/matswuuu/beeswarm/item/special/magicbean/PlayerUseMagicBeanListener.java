package dev.matswuuu.beeswarm.item.special.magicbean;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.sprout.SproutManager;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerUseMagicBeanListener {

    FieldService fieldService;
    SproutManager sproutManager;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<MagicBean> event) {
        var user = event.getGamePlayer();

        // todo: move to config
        var beesRequired = 5;

        if (ObjectUtils.countNotNull(user.getBees()) < beesRequired) {
            // todo: i18n
            I18n.sendTranslatableMessage(user,more-bees-required, beesRequired);
            user.getPlayer().sendMessage();
            event.setAmount(0);
            return;
        }

        var field = fieldService.verifyOnField(user);
        if (field == null) {
            event.setAmount(0);
            return;
        }

        if (field.getFieldColor() == Field.FieldColor.INFINITIVE) {
            event.setAmount(0);
            MessageUtil.sendMessage(user, I18N.BEESWARM_SPROUT_CAN_NOT_SPAWN_ON_THIS_FIELD);
            return;
        }

        if (field.getSprout() != null) {
            event.setAmount(0);
            MessageUtil.sendMessage(user, "beeswarm.sprout.hasalreadyspawned");
            return;
        }

        sproutManager.spawnSprout(user, field);
    }

}
