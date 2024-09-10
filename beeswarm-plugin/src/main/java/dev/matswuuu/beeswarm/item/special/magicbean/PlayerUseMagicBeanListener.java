package dev.matswuuu.beeswarm.item.special.magicbean;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.field.sprout.UserSproutSpawnEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.sprout.SproutManager;
import dev.matswuuu.beeswarm.field.sprout.SproutName;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerUseMagicBeanListener {

    FieldService fieldService;
    SproutManager sproutManager;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<MagicBean> event) {
        var user = event.getGamePlayer();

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

        var magicBean = event.getItem();
        var time = user.getPlayer().getWorld().getTime();
        var day = (time < 12_300) || (time > 23_850);
        var sproutName = magicBean.getSprouts().get();
        if (sproutName.equals(SproutName.COMMON_SPROUT) && !day) sproutName = SproutName.MOON_SPROUT;
        var sprout = sproutManager.createSprout(user.getId(), field, sproutName);

        new UserSproutSpawnEvent(user, field, sprout).callEvent();
    }

}
