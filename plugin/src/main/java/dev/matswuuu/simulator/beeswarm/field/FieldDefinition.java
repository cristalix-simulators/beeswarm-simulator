package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Collections;
import java.util.Map;

/**
 * One field as {@code configs/field.yml} declares it — the monolith's {@code beeswarm.world.field}
 * prefix, unchanged in shape, with the cylinder's three numbers inlined.
 *
 * <p>The monolith's {@code Field} was itself the config bean, annotated for Spring's relaxed
 * binding, with the runtime state ({@code area}, {@code world}, {@code boundingBox}, {@code sprout})
 * sitting in the same object. Splitting the two is the platform's convention — see
 * {@code OreConfig} and its {@code OreDefinition} — and it means the bound object cannot silently
 * accept a {@code sprout} from a YAML file and neither can the runtime one pick up a stray field.
 */
@Data
public class FieldDefinition {

    @NotBlank
    private String name;

    /** The world the field is in. Resolved by name; the field's blocks are never placed here. */
    @NotBlank
    private String world;

    /** The block the cylinder is centred on, in the field's world. */
    @NotNull
    private V3 mid = new V3();

    @DecimalMin("0.0")
    private double radius;

    @DecimalMin("0.0")
    private double height;

    /** The gate {@code PollenManager} applies. See {@link Field#getBeesRequired()}. */
    @Min(0)
    private int beesRequired;

    /** The highest growth stage a flower here may start at; 0 to {@link FlowerBlock#STAGES} - 1. */
    @Min(0)
    @Max(FlowerBlock.STAGES - 1)
    private int value;

    @NotNull
    private FieldColor fieldColor;

    /**
     * How likely each pollen colour is, as raw weights — the monolith's {@code colors} map,
     * verbatim. {@code 0} means "never".
     *
     * <p><b>Only {@link FieldService#FLOWER_COLOURS} may appear as a key</b>, and the monolith's
     * {@code Field.FlowerColor} is where that set comes from: {@code RED}, {@code BLUE},
     * {@code WHITE}, plus the {@code ANY} wildcard no {@code field.yml} entry uses. Keyed on
     * {@link PollenColor} — this platform's composition of the monolith's {@code StatName} prefix
     * list — the type also admits {@code BOMB}, {@code BEE}, {@code TOOL}, {@code FLAME} and
     * {@code BUBBLE}. Those are pollen <em>stat families</em>, not flower colours, so one of them
     * binding here would plant a flower no block or texture in this game can show.
     *
     * <p>The type is not narrowed, because that would change {@link Field#getColors()}'s public type
     * for every reader of the whole catalogue; the set is enforced instead, as a boot failure naming
     * the field, by {@link FieldService}. Nothing in the sixteen shipped fields uses a fourth
     * colour, so the shipped file binds unchanged.
     */
    @NotEmpty
    private Map<PollenColor, @DecimalMin("0.0") Double> colors = Collections.emptyMap();

    public FieldArea toArea() {
        return new FieldArea(world, new V3(mid.getX(), mid.getY(), mid.getZ()), radius, height);
    }

}
