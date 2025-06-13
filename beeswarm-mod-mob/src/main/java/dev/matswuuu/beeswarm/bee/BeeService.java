package dev.matswuuu.beeswarm.bee;

import dev.matswuuu.beeswarm.ClientEntity;
import dev.matswuuu.beeswarm.event.EntityDieEvent;
import dev.matswuuu.beeswarm.event.EntitySpawnEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.*;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeService implements Manager {

    List<ClientBee> bees = new ArrayList<>(Collections.nCopies(50, null));
    List<ClientEntity> targetMobs = new ArrayList<>();

    public ClientBee getBee(int index) {
        return index >= bees.size() ? null : bees.get(index);
    }

    public void createBee(ClientBee bee) {
        val index = bee.getIndex();
        val oldBee = bees.set(index, bee);
        if (oldBee != null) new EntityDieEvent<>(oldBee).call();
        new EntitySpawnEvent<>(bee).call();
    }

    public void addTarget(ClientEntity target) {
        if (!targetMobs.contains(target)) targetMobs.add(target);
    }

    public void removeTarget(ClientEntity target) {
        targetMobs.remove(target);
    }

}
