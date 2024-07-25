package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.dice;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldEffectManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerUseDiceItemListener implements Listener {

    FieldService fieldService;
    FieldEffectManager fieldEffectManager;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<DiceItem> event) {
        var user = event.getGamePlayer();
        var amount = ObjectUtils.countNotNull(user.getBees());
        var fields = new ArrayList<Field>();

        var item = event.getItem();
        for (int i = 0; i < item.getFieldAmount(); i++)
            fields.add(fieldService.getRandomField(
                    Field.FieldColor.ANY, amount, fields.toArray(Field[]::new)));

        fieldEffectManager.execute(user, fields, item);
    }

}