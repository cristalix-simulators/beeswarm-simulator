package dev.matswuuu.beeswarm.mod.service.bee;

import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ability.Ability;
import dev.matswuuu.beeswarm.mod.data.entity.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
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

    public static final List<Integer> POLLEN_ID = Arrays.asList(38, 3154);

    List<ClientBee> bees = new ArrayList<>(Collections.nCopies(50, null));
    Map<Integer, Ability> tokens = new HashMap<>();
    List<EnemyMob> targetMobs = new ArrayList<>();

    public ClientBee getBee(int index) {
        return bees.get(index);
    }

    public void createBee(ClientBee bee) {
        val index = bee.getIndex();
        val oldBee = bees.get(index);
        if (oldBee != null) new EntityDieEvent<>(oldBee).call();

        bees.set(index, bee);
        new EntitySpawnEvent<>(bee).call();
    }

    public void removeBee(ClientBee bee) {
        bees.set(bees.indexOf(bee), null);
    }

    public Ability getToken(int beeIndex) {
        return tokens.get(beeIndex);
    }

    public Ability removeToken(int beeIndex) {
        return tokens.remove(beeIndex);
    }

}
