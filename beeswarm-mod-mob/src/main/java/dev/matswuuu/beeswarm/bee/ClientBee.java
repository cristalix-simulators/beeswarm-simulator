package dev.matswuuu.beeswarm.bee;

import dev.matswuuu.beeswarm.Restorable;
import dev.matswuuu.beeswarm.data.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.token.Token;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.Rotations;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClientBee extends AbstractArmorStandEntity<ClientBee>
        implements EntityBee, Restorable {

    final String name;
    final int index;

    long bond;
    boolean gifted;

    @Builder.Default
    V3 prevPosition = new V3();

    V3 target;
    Token token;
    boolean hidden;

    @Override
    public boolean isGifted() {
        return gifted;
    }

    @Override
    public long getBond() {
        return bond;
    }

    private float getTargetYaw(V3 loc) {
        val dx = location.getX() - loc.getX();
        val dz = location.getZ() - loc.getZ();
        return (float) (Math.atan2(dx, -dz) / Math.PI * 180D);
    }

    @Override
    public void create() {
        super.create();
        setScale(0.85);
        setLocation(EntityUtil.getPlayerLocation());
        if (hidden) setTexture(AbstractEntity.NULL);
    }

    @Override
    public ItemStack getTexture() {
        return texture;
    }

    @Override
    public V3 getPosition() {
        val x = location.getX();
        val y = location.getY();
        val z = location.getZ();
        return new V3(x, y, z);
    }

    @Override
    public void setPosition(V3 position) {
        val x = position.getX();
        val y = position.getY();
        val z = position.getZ();
        val yaw = getTargetYaw(position);
        setLocation(new Location(x, y, z, yaw, 0));
    }

    @Override
    public V3 getPrevPosition() {
        return prevPosition;
    }

    @Override
    public void setPrevPosition(V3 prevPosition) {
        this.prevPosition = prevPosition;
    }

    @Override
    public void setYaw(float yaw) {
        entity.setHeadRotation(Rotations.of(0, yaw, 0));
    }

    @Override
    public void setPitch(float pitch) {
        entity.setHeadRotation(Rotations.of(pitch, 0, 0));
    }

    public void hide() {
        setTexture(AbstractEntity.NULL);
        hidden = true;
    }

    public void show() {
        setTexture(texture);
        hidden = false;
    }

    @Override
    public void restore(String worldName) {
        create();
    }

}
