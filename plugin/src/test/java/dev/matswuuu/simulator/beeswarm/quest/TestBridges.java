package dev.matswuuu.simulator.beeswarm.quest;

import java.util.concurrent.Executor;

/**
 * How a test builds a {@link CollectionProgressBridge} that writes nothing real and records
 * everything.
 *
 * <p>One factory rather than twelve copies of {@code new CollectionProgressBridge(writer,
 * Runnable::run)}. The {@link Executor} is the direct executor on purpose: the production bridge
 * hands the Mongo write to the injected virtual-thread pool, which would make every attribution
 * assertion a race, and a test that has to sleep to see its own write is a test whose flakiness
 * nobody will diagnose.
 *
 * <p>What is <b>not</b> provided is a bridge that reports nothing. The production constructors
 * require the bridge and there is no overload that omits it, precisely so that a test cannot opt
 * out of the assertion it is supposed to be making — see the constructor comments on
 * {@code PollenManager} and {@code PollenConversionService}.
 */
public final class TestBridges {

    private TestBridges() {
    }

    /** A bridge over {@code writer}, writing on the calling thread. */
    public static CollectionProgressBridge recording(RecordingLeaderboardWriter writer) {
        return new CollectionProgressBridge(writer, direct());
    }

    /** A bridge over a fresh writer nobody else holds a reference to. */
    public static CollectionProgressBridge recording() {
        return recording(new RecordingLeaderboardWriter());
    }

    /**
     * The direct executor, named because {@code Runnable::run} at a call site reads as a
     * statement that was forgotten rather than a decision.
     */
    public static Executor direct() {
        return Runnable::run;
    }

}
