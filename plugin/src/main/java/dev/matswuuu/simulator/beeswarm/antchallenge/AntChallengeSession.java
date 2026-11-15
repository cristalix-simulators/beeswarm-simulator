package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.simulator.beeswarm.antchallenge.config.AntDefinition;
import dev.matswuuu.simulator.beeswarm.mob.Mob;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.world.zone.WorldZone;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * One try of a player at the ant challenge, from the moment their ant pass is spent until it ends.
 * Runtime only: a try does not outlive the player's session on the server.
 */
@Getter
@Setter(AccessLevel.PACKAGE)
public class AntChallengeSession {

    private final UUID playerId;
    private final WorldZone fieldZone;
    /** The height the field's flowers grow at, which the player stands on. */
    private final int floorY;
    /** Epoch millis the challenge ends at, unless the player leaves the field first. */
    private final long endsAt;
    /** Where the middle of the try's board floats over the field: x, y, z. */
    @Getter(AccessLevel.PACKAGE)
    private final double[] boardPos;
    @Getter(AccessLevel.PACKAGE)
    private final List<AntDoorState> doors;
    @Getter(AccessLevel.PACKAGE)
    private final AntFireTrail fireTrail;
    /**
     * The ants alive on the field, with what they are. Mobs compare by value, so they are told apart
     * by identity.
     */
    @Getter(AccessLevel.PACKAGE)
    private final Map<Mob, AntDefinition> ants = new IdentityHashMap<>();

    private int round;
    /** The pollen collected towards {@link #required} this round. */
    private BigNumber collected = BigNumber.ZERO;
    /** The pollen this round asks for. */
    private BigNumber required = BigNumber.ZERO;
    private int points;
    private int antsKilled;

    AntChallengeSession(UUID playerId,
                        WorldZone fieldZone,
                        int floorY,
                        long endsAt,
                        double[] boardPos,
                        List<AntDoorState> doors,
                        AntFireTrail fireTrail) {
        this.playerId = playerId;
        this.fieldZone = fieldZone;
        this.floorY = floorY;
        this.endsAt = endsAt;
        this.boardPos = boardPos.clone();
        this.doors = List.copyOf(doors);
        this.fireTrail = fireTrail;
    }

    public long getMillisLeft(long now) {
        return Math.max(0, endsAt - now);
    }

}
