package dev.matswuuu.beeswarm.mod.service.amulet;

import dev.matswuuu.beeswarm.mod.data.amulet.Amulet;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletService {

    Map<String, Amulet> amulets = new HashMap<>();

    public int getAmuletsCount() {
        return amulets.size();
    }

}
