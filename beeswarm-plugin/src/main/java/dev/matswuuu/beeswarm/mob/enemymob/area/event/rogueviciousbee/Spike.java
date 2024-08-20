package dev.matswuuu.beeswarm.mob.enemymob.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.token.PublicToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Spike extends PublicToken {

    boolean alive;

    public Spike(Location location) {
        super("spike", 5, TimeUnit.SECONDS);
        create(location);
    }

    @Override
    public void create(Location location) {
        super.create(location.clone().add(0.5, 0, 0.5));
        entity.setHelmet(new ItemStack());
    }

    @Override
    public void rotate() {

    }

    public int getEntityId() {
        return entity.getEntityId();
    }

    public void appear() {
        alive = true;
        entity.setHelmet(itemTexture);
    }

}
