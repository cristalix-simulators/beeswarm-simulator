package dev.matswuuu.beeswarm.entity.token;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.Moving;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityItem;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.Rotations;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class Token extends AbstractEntity<Token, EntityItem> implements Moving {

    final Location originalLocation;

    @Setter
    long timeCreated = System.currentTimeMillis();
    int tick;
    double animationStep;

    public Token(UUID uuid, Location location, ItemStack texture) {
        super(uuid);
        this.originalLocation = location.clone().add(0.2, 0, 0.2);
        this.width = 1.5F;
        this.height = 1.5F;
        this.location = location;
        this.texture = texture;
    }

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
    public void move() {
        if (alive) {
            val current = System.currentTimeMillis();
            if (timeCreated < current - 5 * 1_000L) new EntityDieEvent(this).call();
        }
    }

}
