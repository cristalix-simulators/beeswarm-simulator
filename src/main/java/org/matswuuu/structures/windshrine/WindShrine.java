package org.matswuuu.structures.windshrine;

import lombok.Getter;
import org.bukkit.Location;
import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;

public class WindShrine extends Structure {

    protected WindShrine(String localizedName, Location location, long cooldown, TimeUnit timeUnit, BaseAnswer answer, String information, String dialogueText) {
        super(localizedName, location, cooldown, timeUnit, answer, information, dialogueText);
    }

}
