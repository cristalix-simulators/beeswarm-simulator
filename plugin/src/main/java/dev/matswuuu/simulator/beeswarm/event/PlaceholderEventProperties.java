package dev.matswuuu.simulator.beeswarm.event;

import dev.matswuuu.simulator.event.config.EventProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The one concrete {@link EventProperties} Beeswarm ships, and it is not an event.
 *
 * <p>It exists for exactly one reason: {@code EventConfig.events} is {@code @NotEmpty}, and
 * {@code BaseConfigModule.init()} ends in {@code ConfigurationService.reload()}, which throws on the
 * first prefix whose bound instance violates its constraints. {@code EventProperties} is abstract
 * and carries {@code @JsonTypeInfo(use = NAME, property = "type")} with an empty
 * {@code @JsonSubTypes}, so the platform delegates subtype registration to each game; with no
 * subtype registered, {@code simulator.event} fails to resolve its own type id and the plugin
 * throws before Mongo, before Wada and before the composition root. This class, its one
 * {@code NamedType} registration and its one entry in {@code configs/event.yml} are what let
 * {@code reload()} get past it.
 *
 * <p>It adds no fields, so it carries no behaviour: no arena, no world, no reward, no handler, and
 * nothing spawns. No code in this project names the class.
 *
 * <p><b>It is not inert by construction, though, and that is worth knowing before replacing it.</b>
 * The platform's {@code SimulatorModule.registerBeans()} builds an {@code EventService} from
 * {@code configModule.getEventConfig()}, and that service does read the list — so this entry is
 * visible to it, not merely tolerated. Two paths would surface it to players, and neither is
 * declared in {@code configs/}: {@code EventService.updateTexts()} runs every 20 ticks and, while
 * no event is active, renders {@code getNextEvent()} — which resolves to this entry, since its only
 * time is {@code 00:00} — into every world text whose object carries the {@code event-text} metadata
 * flag; and {@code EventMenu} lists every {@code getEventIds()} entry, but only opens for a player
 * standing in a world zone tagged {@code event-portal}. Both tags are properties of the maps and
 * world-text objects rather than of this repo's config — {@code BaseWorld.getZone} lives in
 * {@code dev.matswuuu.world:world}, not here — so nothing in this project can prove they are absent
 * from a shipped map. Treat "invisible" as a property of the current maps, not as a guarantee this
 * class makes. The remaining path needs no map at all: an {@code EventStartPayload} carrying
 * {@code eventId: placeholder} from the tower would resolve this entry and actually start it, so
 * keep the id one the tower will never send.
 *
 * <p><b>The monolith's real events are both ported, and neither is an {@code EventProperties}, so
 * this sentence is now history rather than a plan.</b> It read that the {@code celebration/easter}
 * and {@code challenge/ant} trees "belong to Wave 3 — when one lands, add it here". Both landed:
 * {@code AntChallengeService} is a self-contained sweep with its own client payloads, and the
 * celebration system has since been removed outright. Neither was ever an event this class could
 * have listed — see {@code configs/event.yml}'s header for why each of the four of this entry's
 * seven required keys has nothing to carry. <b>What still holds is the reason this class exists at
 * all:</b> keeping it would leave a dummy entry in the event list that a player could be shown, and
 * nothing has replaced it.
 *
 * @see dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorPlugin#init()
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PlaceholderEventProperties extends EventProperties {

    /**
     * The {@code type:} discriminator {@code event.yml} selects this class by. Matches the house
     * style of {@code AlienEgg.TYPE} and {@code FlatStat.TYPE}: a plain literal on the class, so
     * the registration and the YAML cannot drift apart silently.
     */
    public static final String TYPE = "placeholder";

}
