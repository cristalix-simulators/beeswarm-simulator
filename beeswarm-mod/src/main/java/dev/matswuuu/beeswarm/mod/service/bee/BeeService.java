package dev.matswuuu.beeswarm.mod.service.bee;

import dev.matswuuu.beeswarm.mod.data.entity.ClientEntity;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.bee.BeeData;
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

    Map<String, BeeData> beeDataMap = new LinkedHashMap<>();
    List<ClientBee> bees = new ArrayList<>(Collections.nCopies(50, null));
    List<ClientEntity> targetMobs = new ArrayList<>();

    public void addBeeData(BeeData beeData) {
        val name = beeData.getName();
        beeDataMap.put(name, beeData);
    }

    public BeeData getBeeData(String beeName) {
        return beeDataMap.get(beeName);
    }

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
