package dev.matswuuu.beeswarm.mob.enemymob.areamob.event.rogueviciousbee;

import dev.matswuuu.beeswarm.token.PublicToken;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;

import java.util.concurrent.TimeUnit;

public class Spike extends PublicToken {

    public Spike(Location location) {
        super("spike", 3, TimeUnit.SECONDS);
        create(location);
    }

}
