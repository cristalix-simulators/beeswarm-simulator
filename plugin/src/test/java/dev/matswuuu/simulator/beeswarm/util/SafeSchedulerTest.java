package dev.matswuuu.simulator.beeswarm.util;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SafeSchedulerTest {

    @Test
    void continuesRunningAfterTaskThrows() {
        AtomicInteger invocations = new AtomicInteger();
        Runnable failing = SafeScheduler.guard(() -> {
            invocations.incrementAndGet();
            throw new IllegalStateException("boom");
        }, "test-task");

        for (int i = 0; i < 5; i++) {
            failing.run();
        }

        assertEquals(5, invocations.get());
    }

    @Test
    void doesNotPropagateTheThrowable() {
        SafeScheduler.guard(() -> {
            throw new Error("an Error, not an Exception");
        }, "test-task").run();
    }

}
