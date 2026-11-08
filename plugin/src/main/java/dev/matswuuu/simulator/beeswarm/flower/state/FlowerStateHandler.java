package dev.matswuuu.simulator.beeswarm.flower.state;

/**
 * Starts and removes the flower states of one type. Runs on the main thread.
 */
public interface FlowerStateHandler<T extends FlowerState> {

    /**
     * @param flowerState the applied state, already bound to its flower
     */
    void onStart(T flowerState);

    /**
     * @param flowerState the removed state, no longer on its flower
     */
    void onRemove(T flowerState);

}
