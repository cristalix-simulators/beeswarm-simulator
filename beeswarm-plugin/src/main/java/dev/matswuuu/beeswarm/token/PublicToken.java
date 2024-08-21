package dev.matswuuu.beeswarm.token;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class PublicToken extends AbstractToken {

    ArmorStand entity;
    double y;

    double animationStep;

    public PublicToken(String name, long expireAfter, TimeUnit unit) {
        super(name, expireAfter, unit);
    }

    public void create(Location location) {
        this.location = location;
        y = location.getY() - 2;

        entity = location.getWorld().spawn(location, ArmorStand.class);
        entity.setHelmet(itemTexture);
        entity.setVisible(false);
        entity.setGravity(false);
        entity.setAI(false);
        entity.setCanMove(false);
        entity.setCanPickupItems(false);
        entity.setCollidable(false);
    }

    public void remove() {
        entity.teleport(new Location(entity.getWorld(), 0, 0, 0));
        entity.remove();
    }

    public void rotate() {
        var loc = entity.getLocation();
        loc.setYaw(loc.getYaw() + 5);
        loc.setY(y + Math.sin(animationStep / 3) * 0.2);

        if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;
        else animationStep += 0.1;

        entity.teleport(loc);
    }

}
