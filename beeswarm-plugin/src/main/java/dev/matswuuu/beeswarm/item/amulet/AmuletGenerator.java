package dev.matswuuu.beeswarm.item.amulet;

import java.util.Collection;
import java.util.List;

public interface AmuletGenerator {

    void generate(Amulet amulet, List<PossibleBuff> buffs);

}
