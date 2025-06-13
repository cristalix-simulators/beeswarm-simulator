package dev.matswuuu.beeswarm.mod.amulet;

import dev.matswuuu.beeswarm.mod.screen.inventory.profile.PlayerProfileElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletService implements Manager {

    @Getter
    Map<String, Amulet> amulets = new LinkedHashMap<>();

    public void updateAmulet(Amulet amulet) {
        amulets.put(amulet.getType(), amulet);
        PlayerProfileElement.INSTANCE.updateSlot(amulet);
    }

    public int getAmuletIndex(String type) {
        return amulets.containsKey(type) ?
                amulets.get(type).getIndex() : amulets.size();
    }

    public Amulet getAmulet(String type) {
        return amulets.get(type);
    }

}
