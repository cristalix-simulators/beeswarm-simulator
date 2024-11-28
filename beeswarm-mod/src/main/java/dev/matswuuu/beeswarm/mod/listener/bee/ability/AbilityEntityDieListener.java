package dev.matswuuu.beeswarm.mod.listener.bee.ability;

import dev.matswuuu.beeswarm.mod.data.entity.bee.ability.Ability;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AbilityEntityDieListener implements EventListener<Ability> {

    @AutowiredBean
    BeeService beeService;

    @Override
    public Class<Ability> getEventClass() {
        return Ability.class;
    }

    @Override
    public void onEvent(Ability event) {
        val entity = event.getEntity();
        if (!(entity instanceof Ability)) return;

        val ability = (Ability) entity;
        val bee = beeService.getBee(ability.getBeeIndex());
        beeService.getTokens().remove(bee);
    }

}
