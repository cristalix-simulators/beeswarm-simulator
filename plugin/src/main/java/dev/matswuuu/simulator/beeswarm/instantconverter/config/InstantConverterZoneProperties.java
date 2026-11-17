package dev.matswuuu.simulator.beeswarm.instantconverter.config;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.Duration;
import java.util.Map;

/**
 * The conversion offered by every Wada zone whose metadata has {@code instant-converter: true}.
 * Listed under {@code zone} in the instant converter config.
 * <pre>
 * zone:
 *   bonusHoneyPercent: 0.1
 *   price:
 *     ticket: 1
 *   cooldown: PT1H
 * </pre>
 */
@Data
public class InstantConverterZoneProperties {

    /**
     * Extra honey on top of a regular conversion, as a fraction from 0 to 1: {@code 0.1} is +10%.
     */
    @DecimalMin("0")
    @DecimalMax("1")
    private double bonusHoneyPercent;
    /**
     * Countable items, resources included, paid per conversion, by name. Empty for a free conversion.
     */
    @NotEmpty
    private Map<@NotBlank String, @Positive Long> price;
    /**
     * How long a player must wait after converting at a zone before converting at that same zone
     * again. Each zone has its own cooldown; item conversions neither start nor wait for it.
     */
    @NotNull
    private Duration cooldown;

}
