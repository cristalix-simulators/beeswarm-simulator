package dev.matswuuu.beeswarm.hive.bee.ability.impale;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.attribute.description.Describable;
import dev.matswuuu.beeswarm.attribute.description.Described;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Impale extends AbstractAbility {

    double damagePercent;
    long maxDamage;

}
