package dev.matswuuu.beeswarm.entity.token;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.Collidable;
import dev.matswuuu.beeswarm.utils.Location;
import dev.matswuuu.beeswarm.entity.Moving;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.xdark.clientapi.entity.EntityItem;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class Token extends AbstractEntity<Token, EntityItem> implements Moving, Collidable {

    final Location originalLocation;
    final double speed;

    @Builder.Default
    @Setter
    long timeCreated = System.currentTimeMillis();
    int tick;
    double animationStep;

    @Setter
    boolean intersected;

    @Override
    protected int getRenderEntityId() {
        return EntityProvider.ITEM;
    }

    @Override
    public ItemStack getTexture() {
        return entity.getStack();
    }

    @Override
    public Token setTexture(ItemStack texture) {
        entity.setStack(texture);
        return this;
    }

    @Override
    public void create() {
        super.create();
        entity.setNoGravity(true);
    }

    @Override
    public Location getLocation() {
        return entity == null ? originalLocation : super.getLocation();
    }

    @Override
    public void move() {
        if (alive) {
            val current = System.currentTimeMillis();
            if (timeCreated < current - 5 * 1_000L)
                new EntityDieEvent<>(this).call();
        }
    }

}
