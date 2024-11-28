package dev.matswuuu.beeswarm.mod.listener.bee.ability.activate.tokenlink;

import dev.matswuuu.beeswarm.mod.entity.EntityManager;
import dev.matswuuu.beeswarm.mod.event.bee.ability.BeeAbilityActivateEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ability.Ability;
import dev.matswuuu.beeswarm.mod.utils.line.Line;
import dev.matswuuu.beeswarm.mod.utils.line.LineDrawer;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.color.Palette;

import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeAbilityActivateTokenLinkListener implements EventListener<BeeAbilityActivateEvent> {

    @AutowiredBean
    EntityManager entityManager;

    @Override
    public Class<BeeAbilityActivateEvent> getEventClass() {
        return BeeAbilityActivateEvent.class;
    }

    @Override
    public void onEvent(BeeAbilityActivateEvent event) {
        if (!event.getAbility().equals("token-link")) return;

        val startPoint = event.getData().readV3();

        for (val entity : entityManager.getEntities(Ability.class)) {
            val line = new Line(startPoint, entity.getLocation().add(0, 1, 0).getV3(), 3,
                    Palette.WHITE, 500, TimeUnit.MILLISECONDS);
            LineDrawer.add(line);
            System.out.println(entity);
            new EntityDieEvent<>(entity).call();
        }
    }

}
