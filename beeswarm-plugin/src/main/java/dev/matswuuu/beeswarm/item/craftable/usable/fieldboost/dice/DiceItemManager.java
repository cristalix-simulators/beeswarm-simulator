package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.dice;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldEffectManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DiceItemManager implements Listener {

    UserRepository userRepository;
    FieldService fieldService;
    BeeService beeService;
    FieldEffectManager fieldEffectManager;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof DiceItem diceItem)) return;

        var user = event.getGamePlayer();
        var amount = beeService.countBees(user);
        var fields = new ArrayList<Field>();
        for (int i = 0; i < diceItem.getFieldAmount(); i++)
            fields.add(fieldService.getRandomField(Field.FieldColor.ANY, amount, fields.toArray(Field[]::new)));

        fieldEffectManager.execute(user, fields, diceItem);
        userRepository.changeItemAmount(user, diceItem, -1);
    }

}