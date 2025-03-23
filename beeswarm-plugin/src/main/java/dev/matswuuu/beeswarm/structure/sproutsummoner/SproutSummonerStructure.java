package dev.matswuuu.beeswarm.structure.sproutsummoner;

import com.fasterxml.jackson.annotation.JsonCreator;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.structure.Structure;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

public class SproutSummonerStructure extends Structure {

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public SproutSummonerStructure(String id, Location location) {
        super("sprout-summoner",
                id,
                I18N.BEESWARM_STRUCTURE_ANSWER_USE,
                location,
                TimeUnit.HOURS.toMillis(4)
        );
    }

}
