package dev.matswuuu.simulator.beeswarm.passive;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

/**
 * Tells one player's client which passives they have and what state each is in. The monolith's
 * {@code dev.matswuuu.beeswarm.passive.PassiveAbilityService}, both methods, body for body.
 *
 * <h2>Constructed, reachable by type, and called by nothing — and that is the honest state of it</h2>
 *
 * <p>The monolith's two callers were {@code UserEquipShopItemListener}, a payload listener on
 * {@code bss:slot_item_use} and on an equipment channel, and
 * {@code BeeSwarmModLoadedPassiveAbilityEventListener}, which existed only to answer "the client just
 * loaded". <b>Both are client listeners and there is no client in this port</b> — the mod module is a
 * twelve-line entrypoint that sends nothing either way. So this service has no production caller, it
 * is a bare {@code new} in the composition root rather than one of the {@link dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorModule}'s
 * handed-out services, and its two methods are exercised directly by a test.
 *
 * <p>That is the same shape {@link dev.matswuuu.simulator.beeswarm.token.TokenService#removeClientTokens}
 * has shipped since the token slice: a message the server owes a client, with the client half out of
 * scope. It is <b>not</b> the composition root's lie, because that class exists for services the
 * player initializer needs to reach, and nothing does. The wave that builds a
 * modifier-attaching payload listener — the first thing that can fill six of seven modifier slots —
 * calls {@link #updatePassives} from it, which is what makes a modifier worth six of a player's seven
 * slots visible on their HUD at the moment they socket the sixth one in.
 *
 * <h2>{@link #updatePassive} sends an empty addition when the passive is not held, and that is the
 * monolith's shape</h2>
 *
 * <pre>{@code
 *   public void updatePassive(User gamePlayer, PassiveAbility passiveAbility) {
 *       var passiveData = gamePlayer.getPassiveAbility(passiveAbility);
 *       var payload = new PassiveAbilityUpdatePayload(Map.of(passiveAbility, passiveData));
 *       messageService.send(...);
 *   }
 * }</pre>
 *
 * <p>which the monolith's second constructor filled with {@code Collections.emptySet()}. So the
 * monolith sent {@code {passiveAbility: null}} for a passive the player did not have, and the client
 * would have had to cope with a null value — {@code PassiveAbilityElement} reads
 * {@code passiveData.getCooldownStart()} on it. Sending nothing instead is a one-line difference in
 * a payload whose only consumer is UI that is not ported, and it is the direction that cannot
 * produce a client-side NPE. It is called out rather than made silently.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>{@code MessageService.send} reaches the player's connection. Its only callers would be payload
 * listeners, which are main thread.
 */
@Slf4j
public class PassiveAbilityService {

    private final MessageService messageService;
    private final Function<UUID, Player> bukkitPlayerLookup;

    /**
     * @param messageService      required. Without it neither method can tell a client anything, and
     *                            the passive rules would still be correct while the client showed
     *                            nothing — the same "green build, no behaviour" shape
     *                            {@link dev.matswuuu.simulator.beeswarm.token.TokenService} documents
     * @param bukkitPlayerLookup a seam, because {@code SimulatorPlayer.getPlayer()} is a static that
     *                            goes through {@code Bukkit.getPlayer} and a unit test cannot call it.
     *                            {@code Bukkit::getPlayer} in production
     */
    public PassiveAbilityService(MessageService messageService,
                                 Function<UUID, Player> bukkitPlayerLookup) {
        this.messageService = Objects.requireNonNull(messageService, "messageService");
        this.bukkitPlayerLookup = Objects.requireNonNull(bukkitPlayerLookup, "bukkitPlayerLookup");
    }

    /**
     * The monolith's {@code updatePassive}: send one passive's data.
     *
     * <p>Sends nothing's worth of payload when the player does not have the passive, and still sends
     * it — because the monolith sent in both cases and the channel is a full-state channel, not an
     * incremental one. See the class comment.
     */
    public void updatePassive(BeeSwarmPlayer player, PassiveAbility ability) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(ability, "ability");
        Map<PassiveAbility, PassiveAbilityData> added = player.hasPassiveAbility(ability)
                ? Map.of(ability, player.getPassiveAbility(ability))
                : Map.of();
        send(player, new PassiveAbilityUpdatePayload(added));
    }

    /**
     * The monolith's {@code updatePassives}: send the whole set, and <b>return without sending when
     * the set is empty</b>.
     *
     * <p>That early return is the monolith's own and it is load-bearing rather than an optimisation:
     * a client that receives an empty update would clear a HUD it had already drawn, so "the player
     * has no passives" has to mean "say nothing" rather than "say nothing, loudly".
     *
     * <p>Built into a {@link LinkedHashMap} in the enum's declaration order so two sends of the same
     * set serialise identically — see {@link PassiveAbilityUpdatePayload} for why the payload copies
     * for that reason.
     */
    public void updatePassives(BeeSwarmPlayer player) {
        Objects.requireNonNull(player, "player");
        Map<PassiveAbility, PassiveAbilityData> passives = new LinkedHashMap<>();
        for (PassiveAbility ability : player.getPassiveAbilities()) {
            passives.put(ability, player.getPassiveAbility(ability));
        }
        if (passives.isEmpty()) {
            return;
        }
        send(player, new PassiveAbilityUpdatePayload(passives));
    }

    /**
     * The one send, and the monolith's {@code messageService.send(gamePlayer.getPlayer(),
     * MessageChannel.PASSIVE_ABILITY_UPDATE, payload, JsonMessageSerializer.class)}.
     *
     * <p><b>An absent Bukkit player is a debug line, not a send and not a throw</b> — the same
     * decision {@link dev.matswuuu.simulator.beeswarm.token.TokenService#removeClientTokens} makes
     * for the same reason: a quit that has not been processed yet is a normal race, and this
     * repository's rule is that such a race costs a line rather than a caller's tick.
     *
     * <p><b>No channel was added.</b> {@link BssChannel#PASSIVE_ABILITY_UPDATE} is
     * {@code "bss:psv-update"} and has been there since before this slice; {@code commons/} is
     * byte-for-byte unchanged.
     */
    private void send(BeeSwarmPlayer player, PassiveAbilityUpdatePayload payload) {
        Player bukkit = this.bukkitPlayerLookup.apply(player.getId());
        if (bukkit == null) {
            log.debug("Player {} has passives to be told about and no Bukkit player, so the client was "
                    + "not sent {}", player.getId(), payload);
            return;
        }
        this.messageService.send(bukkit, BssChannel.PASSIVE_ABILITY_UPDATE, payload,
                JsonMessageSerializer.class);
    }

}