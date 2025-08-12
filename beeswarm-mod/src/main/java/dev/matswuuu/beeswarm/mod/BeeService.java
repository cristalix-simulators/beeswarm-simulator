package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.*;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeService implements Manager {

    List<ClientBee> bees = new ArrayList<>(Collections.nCopies(50, null));

    public ClientBee getBee(int index) {
        return index >= bees.size() ? null : bees.get(index);
    }

    public void createBee(ClientBee bee) {
        val index = bee.getIndex();
        bees.set(index, bee);
    }

}
