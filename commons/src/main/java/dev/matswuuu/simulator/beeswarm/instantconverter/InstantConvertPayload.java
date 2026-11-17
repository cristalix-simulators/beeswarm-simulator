package dev.matswuuu.simulator.beeswarm.instantconverter;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Confirms the conversion previewed by {@link OpenInstantConverterMenuPayload}. Carries no amounts:
 * the server converts whatever pollen is in the bag when it arrives.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InstantConvertPayload {

    public static final String CHANNEL = "bss:inst-convert";

    /**
     * The {@link InstantConverter} item used, {@code null} for a converter zone.
     */
    @SerializedName("itemName")
    private String itemName;

}
