package dev.matswuuu.beeswarm.service.construction;

import dev.matswuuu.beeswarm.data.world.construction.WorldConstruction;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldConstructionService {

     List<WorldConstruction> constructions = new ArrayList<>();

     public void addConstruction(WorldConstruction construction) {
          constructions.add(construction);
     }

     public void removeConstruction(WorldConstruction construction) {
          construction.getBlocks().forEach(b -> b.setType(Material.AIR));
          constructions.remove(construction);
     }

}
