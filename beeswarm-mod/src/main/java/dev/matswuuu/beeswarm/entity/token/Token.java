package dev.matswuuu.beeswarm.entity.token;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.Moving;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class Token extends AbstractEntity<Token> implements Moving {

    @Setter
    long timeCreated = System.currentTimeMillis();
    double animationStep;

    public Token(UUID uuid, Location location, ItemStack texture) {
        super(uuid);
        this.location = location;
        this.texture = texture;
    }

    @Override
    public void move() {
        if (!alive) return;

        var yaw = entity.getPrevRotationYaw() + 5;
        if (yaw > 360) yaw = 0;

        setLocation(location.setYaw(yaw).setY(location.getY() + Math.sin(animationStep / 3) * 0.2));

        if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;
        else animationStep += 0.01;

        val current = System.currentTimeMillis();
        if (timeCreated < current - 5 * 1_000L) new EntityDieEvent(this).call();
    }

}
