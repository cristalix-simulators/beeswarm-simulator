package dev.matswuuu.beeswarm.amulet;

import dev.matswuuu.beeswarm.Restorable;
import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletEntity extends AbstractArmorStandEntity<AmuletEntity> implements Restorable {

    private static final String DATE_FORMAT = "yyyy-MM-dd hh:mm:ss";

    String type;
    String name;

    @Override
    public void restore(String worldName) {
        create();
    }

}
