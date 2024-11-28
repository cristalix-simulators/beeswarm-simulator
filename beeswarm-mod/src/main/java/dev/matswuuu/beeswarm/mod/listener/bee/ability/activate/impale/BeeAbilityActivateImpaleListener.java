package dev.matswuuu.beeswarm.mod.listener.bee.ability.activate.impale;

import dev.matswuuu.beeswarm.mod.event.bee.ability.BeeAbilityActivateEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ability.impale.ImpaleSpike;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeAbilityActivateImpaleListener implements EventListener<BeeAbilityActivateEvent> {

    @AutowiredBean
    BeeService beeService;

    @Override
    public Class<BeeAbilityActivateEvent> getEventClass() {
        return BeeAbilityActivateEvent.class;
    }

    @Override
    public void onEvent(BeeAbilityActivateEvent event) {
        if (!event.getAbility().equals("impale")) return;

        val stinger = ItemBuilder.builder(Item.of(337))
                .tagCompound("beeswarm", "spike")
                .get();

        for (val mob : beeService.getTargetMobs()) {
            val spike = ImpaleSpike.builder()
                    .width(2)
                    .height(3)
                    .location(mob.getLocation())
                    .texture(stinger)
                    .build();
            new EntitySpawnEvent<>(spike).call();
        }
    }

}
