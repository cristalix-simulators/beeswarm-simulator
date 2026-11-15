package dev.matswuuu.simulator.beeswarm.antchallenge;

/**
 * Why an ant challenge ended. It pays out its rewards whatever the reason.
 */
public enum AntChallengeEndReason {

    /** The challenge lasted its full duration. */
    TIME_UP,
    /** The player left the field, whether they walked off it or were knocked out of the fight. */
    LEFT_FIELD,
    /** The player left the server. */
    QUIT

}
