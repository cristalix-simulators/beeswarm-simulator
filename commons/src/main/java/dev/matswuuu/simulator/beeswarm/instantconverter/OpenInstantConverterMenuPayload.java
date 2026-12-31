package dev.matswuuu.simulator.beeswarm.instantconverter;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Opens the instant converter menu: a preview of converting all the pollen in the bag at once.
 *
 * <p>The values are a preview only. On confirm the client sends an {@link InstantConvertPayload},
 * and the server computes the conversion again from the player's current state.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OpenInstantConverterMenuPayload {

    public static final String CHANNEL = "bss:op-inst-conv";

    /**
     * The {@link InstantConverter} item used, {@code null} for a converter zone.
     */
    @SerializedName("itemName")
    private String itemName;
    /**
     * Pollen in the bag, all of which is converted.
     */
    @SerializedName("pollen")
    private BigNumber pollen;
    /**
     * Honey made, the bonus included.
     */
    @SerializedName("honey")
    private BigNumber honey;
    /**
     * Extra honey on top of a regular conversion, as a fraction from 0 to 1: {@code 0.25} is +25%.
     */
    @SerializedName("bonusHoneyPercent")
    private double bonusHoneyPercent;
    /**
     * Countable items paying for the conversion, each carrying its required quantity. Empty if free.
     */
    @SerializedName("price")
    private List<GameObject> price;
    /**
     * The player's own stack of each {@link #price} item, at zero quantity if they have none.
     */
    @SerializedName("balance")
    private List<GameObject> balance;
    /**
     * How long until the player can convert at this converter zone again, in milliseconds. {@code 0} if it can now,
     * and always for an item.
     */
    @SerializedName("cooldownLeftMillis")
    private long cooldownLeftMillis;

}
