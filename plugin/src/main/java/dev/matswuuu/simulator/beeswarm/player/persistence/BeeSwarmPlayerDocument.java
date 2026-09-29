package dev.matswuuu.simulator.beeswarm.player.persistence;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;
import dev.matswuuu.simulator.settings.persistence.PlayerSettingsDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * What Beeswarm adds to the platform's player document: the pollen, the honey and the bees.
 *
 * <p>The base {@code SimulatorPlayerDocument} owns the id, inventory, settings, donate, statistics,
 * quest/shop/battle-pass stores and the aura/pet selection; {@link #write} and {@link #read} delegate
 * to it first and then apply this class's three fields. The base's {@code read()} returns the
 * populated player - there is no {@code readTo(player)} - so overriding means calling
 * {@code super.read()} and finishing the job on the result, exactly as
 * {@code AlienSimulatorPlayerDocument} does.
 *
 * <h2>Both directions copy</h2>
 *
 * <p>{@link #write} snapshots each {@link BeeSwarmPlayer.BeeEntry}, and {@link #read} makes new
 * ones. Neither document nor player aliases the other's bees. A save hands the document to the
 * persistence layer, which serialises it on another thread; sharing the live entries would write
 * every bond earned in the meantime and resurrect every bond spent in it.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BeeSwarmPlayerDocument extends SimulatorPlayerDocument<BeeSwarmPlayer> {

    private double pollen;
    private double honey;
    private List<BeeSwarmPlayer.BeeEntry> bees = new ArrayList<>();

    @Override
    protected BeeSwarmPlayer createPlayer(UUID playerId) {
        return new BeeSwarmPlayer(playerId);
    }

    /**
     * The platform's own settings document, un-subclassed, for the same reason
     * {@code BeeSwarmPlayer.createSettings()} returns the platform's own settings: both classes are
     * concrete, so a Beeswarm subclass would be an empty type that only has to be kept in step.
     */
    @Override
    protected PlayerSettingsDocument<?> createSettings() {
        return new PlayerSettingsDocument<>();
    }

    @Override
    public void write(BeeSwarmPlayer simulatorPlayer) {
        super.write(simulatorPlayer);
        this.pollen = simulatorPlayer.getPollen();
        this.honey = simulatorPlayer.getHoney();
        this.bees = simulatorPlayer.getBees().stream()
                .map(BeeSwarmPlayer.BeeEntry::copy)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * A document with no {@code bees} key - a new account, or a row written before the field
     * existed - still reads. Jackson runs the field initialiser for an absent key, so the list is
     * empty rather than null and every {@code getBees()} caller is safe.
     */
    @Override
    public BeeSwarmPlayer read() {
        BeeSwarmPlayer player = super.read();
        player.setPollen(this.pollen);
        player.setHoney(this.honey);
        player.getBees().clear();
        for (BeeSwarmPlayer.BeeEntry bee : this.bees) {
            player.getBees().add(bee.copy());
        }
        return player;
    }

}
