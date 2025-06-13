package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.glossary.page.bee.BeeData;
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

    public static final List<Integer> POLLEN_ID = Arrays.asList(38, 3154);

    Map<String, BeeData> beeDataMap = new LinkedHashMap<>();
    List<ClientBee> bees = new ArrayList<>(Collections.nCopies(50, null));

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
        bees.set(index, bee);
    }

}
