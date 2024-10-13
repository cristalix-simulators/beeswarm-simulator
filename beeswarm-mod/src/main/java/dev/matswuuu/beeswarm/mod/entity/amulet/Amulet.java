package dev.matswuuu.beeswarm.mod.entity.amulet;

import dev.matswuuu.beeswarm.mod.entity.AbstractArmorStandEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Amulet extends AbstractArmorStandEntity<Amulet> {

    double animationStep;

}
