package dev.matswuuu.beeswarm.mod.entity.token;

import dev.matswuuu.beeswarm.mod.entity.AbstractEntity;
import dev.matswuuu.beeswarm.mod.entity.Collidable;
import dev.matswuuu.beeswarm.mod.entity.Ticking;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.entity.EntityItem;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class Token extends AbstractEntity<Token, EntityItem> implements Ticking, Collidable {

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
    protected int getEntityId() {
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
    public void tick() {
        if (alive && timeCreated < System.currentTimeMillis() - 5.5 * 1_000L)
            new EntityDieEvent<>(this).call();
    }

}
