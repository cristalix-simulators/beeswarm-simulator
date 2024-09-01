package dev.matswuuu.beeswarm.structure;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class Structure {

    String name;
    String id;
    String answer;
    Location location;
    long cooldown;

    protected Structure(String name, String id, String answer,
                        Location location, long cooldown) {
        this.name = name;
        this.id = id;
        this.answer = answer;
//        this.location = location.add(0.5, 0, 0.5);
        this.location = location;
        this.cooldown = cooldown;
    }

}
