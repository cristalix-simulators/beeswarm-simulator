package dev.matswuuu.beeswarm.entity.mob.publicmob;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.Location;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class PublicMob<T extends PublicMob<T>> extends AbstractArmorStandEntity<T> {

    List<V3> targets = new ArrayList<>();

    @NonFinal
    V3 lastLoc;

    protected PublicMob(UUID uuid, String world, double speed,
                        ItemStack texture, float width, float height) {
        super(uuid);
        this.location = new Location(world);
        this.speed = speed;
        this.width = width;
        this.height = height;
        this.texture = texture;
    }

    @Override
    public void create() {
        super.create();

        if (lastLoc == null) lastLoc = new V3(0, 100, 0);
    }

}
