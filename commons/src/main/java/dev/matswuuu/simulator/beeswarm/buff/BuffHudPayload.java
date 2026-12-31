package dev.matswuuu.simulator.beeswarm.buff;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.visual.display.Display;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * The active buffs of a player, as the buff HUD renders them.
 *
 * <p>Travels under {@link #KEY} inside the {@code data} map of {@code UpdateHudPayload}, which is only
 * sent when the payload changes. {@link #serverTime} is left out of {@code equals} for that reason: it
 * changes every poll, but it only lets the client turn the server's expire times into its own clock.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BuffHudPayload {

    public static final String KEY = "buffs";

    /**
     * The server's epoch millis when the payload was built.
     */
    @EqualsAndHashCode.Exclude
    @SerializedName("serverTime")
    private long serverTime;
    /**
     * In the order the player got them.
     */
    @SerializedName("buffs")
    private List<Entry> buffs = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Entry {

        @SerializedName("name")
        private String name;
        @SerializedName("displayName")
        private String displayName;
        @SerializedName("display")
        private Display display;
        @SerializedName("stacks")
        private int stacks;
        /**
         * The full duration in millis, or {@code 0} if the buff does not run out on its own.
         */
        @SerializedName("duration")
        private long duration;
        /**
         * The server's epoch millis the buff ends at, or {@code 0} if it does not run out on its own.
         */
        @SerializedName("expireTime")
        private long expireTime;
        /**
         * The stats of all stacks together, formatted as tooltip lines.
         */
        @SerializedName("stats")
        private List<String> stats = new ArrayList<>();

    }

}
