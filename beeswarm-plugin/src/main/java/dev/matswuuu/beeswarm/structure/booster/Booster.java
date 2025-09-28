package dev.matswuuu.beeswarm.structure.booster;

import com.fasterxml.jackson.annotation.JsonCreator;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.data.effect.FieldEffect;
import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.structure.Structure;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;


@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Booster extends Structure implements FieldEffect {

    String localizedName = I18N.BEESWARM_STRUCTURE_BOOSTER_LOCALIZED_NAME;
    double duration = Duration.ofMinutes(15).toSeconds();
    Map<String, Stat> buffs = Map.of(StatName.POLLEN, new PercentageStat(StatName.POLLEN, 1));
    Field.FieldColor color;
    String effectId;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public Booster(String id, Location location,
                   Field.FieldColor color) {
        super("booster",
                id,
                I18N.BEESWARM_STRUCTURE_ANSWER_USE,
                location,
                TimeUnit.HOURS.toMillis(1)
        );
        this.color = color;
        this.effectId = "structure-booster-%s".formatted(color);
    }

}
