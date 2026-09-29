package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.simulator.player.SimulatorPlayerInventory;

/**
 * Beeswarm's inventory. Empty on purpose and required to exist: {@code SimulatorPlayerInventory}
 * is abstract, and {@code SimulatorPlayer}'s constructor calls the abstract
 * {@code createInventory()} before any subclass field is assigned, so the answer cannot depend on
 * one.
 *
 * <p>The platform already defines what an inventory <em>is</em> - sections, per-item limits and a
 * multimap of {@code GameObject}s, all persisted by {@code PlayerInventoryDocument}. Beeswarm
 * stores bees in {@link BeeSwarmPlayer#getBees()} instead, not here, because a bee is a persistent
 * value with a level and a bond rather than a stack of identical items. When a wave needs a
 * Beeswarm-specific inventory behaviour (an autosell toggle, a section Beeswarm alone reads) it
 * lands here and nowhere else.
 */
public class BeeSwarmPlayerInventory extends SimulatorPlayerInventory {
}
