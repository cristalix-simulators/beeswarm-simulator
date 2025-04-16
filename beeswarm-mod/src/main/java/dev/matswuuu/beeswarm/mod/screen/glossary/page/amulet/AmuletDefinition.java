package dev.matswuuu.beeswarm.mod.screen.glossary.page.amulet;

import lombok.Value;

import java.util.List;

@Value
public class AmuletDefinition {

    String type;
    String name;
    List<Buff> buffs;

    @Value
    public static class Buff {

        String name;
        float min;
        float max;

    }

}
