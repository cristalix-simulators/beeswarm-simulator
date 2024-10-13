package dev.matswuuu.beeswarm.mod.entity.mob.publicmob;

import dev.matswuuu.beeswarm.mod.entity.AbstractArmorStandEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class PublicMob<T extends PublicMob<T>> extends AbstractArmorStandEntity<T> {

//    List<V3> targets = new ArrayList<>();
//
//    @NonFinal
//    V3 lastLoc;
//
//    protected PublicMob(UUID uuid, String world, double speed,
//                        ItemStack texture, float width, float height) {
//        super(uuid);
//        this.location = new Location(world);
//        this.speed = speed;
//        this.width = width;
//        this.height = height;
//        this.texture = texture;
//    }
//
//    @Override
//    public void create() {
//        super.create();
//
//        if (lastLoc == null) lastLoc = new V3(0, 100, 0);
//    }

}
