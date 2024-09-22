package dev.matswuuu.beeswarm.entity.amulet;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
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
