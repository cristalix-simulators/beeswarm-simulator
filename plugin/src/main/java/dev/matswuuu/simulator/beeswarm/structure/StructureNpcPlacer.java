package dev.matswuuu.simulator.beeswarm.structure;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.structure.StructurePlacements.StructurePlacement;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.flexiblenpc.IFlexibleNPCManager;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

/**
 * Puts one {@link FlexibleNPC} in the world per structure and wires its right-click to
 * {@link StructureService#press}. The monolith's
 * {@code dev.matswuuu.beeswarm.structure.StructureService.createStructures}, whole, minus the
 * dialog.
 *
 * <h2>Structures are world-placed NPCs, and the platform has the NPC concept</h2>
 *
 * <p>That was the open question this slice had to answer first, so here is the evidence rather than
 * the conclusion. The monolith's <b>ten</b> {@code resources/textures/npc/structure/*-npc.png} files are
 * the skins, one per structure id, and there are exactly as many of them as there are structure
 * entries: and {@code createStructures} fed each one to
 * {@code FlexibleNPC.builder().skinFromUrl(Utils.getPngStorageUrl("npc/structure/" + id + "-npc"))}.
 * {@code GameWorldService} exists in {@code simulator-core} in the direct descendant of the same
 * API — {@code NpcEntityProvider} calls {@code Wada.get().getFlexibleNPCManager()} and filters
 * {@code npcManager.getNpcById()} by {@code npc.getLocation().getWorld() == world} — and
 * {@code PlayerFlexibleNpcInteractEvent} is a Bukkit {@code Listener} the platform registers.
 * Verified with {@code javap} against the resolved {@code gg.cristalix:wada:4.18.1} jar:
 * {@code FlexibleNPC$Builder} carries {@code location}, {@code customName}, {@code skinFromUrl} and
 * {@code onPlayerRightClick}, and {@code IFlexibleNPCManager} carries {@code add(FlexibleNPC...)}.
 *
 * <p>So this is <b>not</b> a family the platform lacks a concept for, and nothing here is a
 * substitute. The NPC is Wada's own.
 *
 * <h2>Right-click callback, not a Bukkit listener — which is the monolith's shape</h2>
 *
 * <p>The monolith did not register a listener either: {@code createStructures} passed
 * {@code .onPlayerRightClick((p, _) -> wada.getDialogManager().show(dialog, p))} to the builder, and
 * the callback fired a dialog whose answer option called {@code playerPressStructure}. This uses the
 * same door, one hop earlier — the callback calls {@link StructureService#press} directly — so there
 * is no listener to register, no metadata key, and nothing for a future listener to collide with.
 *
 * <p><b>That hop is the excluded UI, and it changes behaviour.</b> The dialog was a confirmation:
 * the player right-clicked, read the structure's answer text, and chose either to activate it or to
 * close. There is no dialog here, so a right-click activates immediately and the player cannot
 * decline. The <em>rule</em> is unchanged and the cooldown still gates it; what is gone is the
 * confirmation. {@link StructureType}'s class comment records the four answer keys a dialog would
 * need, and {@code configs/structure.yml} says the same thing beside the entries.
 *
 * <h2>No nameplate, because the monolith's key matched nothing</h2>
 *
 * <p>The monolith's {@code customName(I18NPattern.STRUCTURE_NPC_NAME_PATTERN.formatted(id))} formats
 * {@code "beeswarm.npc.%s-npc.localized-name"} — and <b>neither of the monolith's two structure
 * localization files declares that key</b>; they hold {@code beeswarm.structure.<name>.npc-name} and
 * {@code beeswarm.structure.<name>.localized-name}. So the nameplate was already blank upstream and
 * there is no string to carry. {@code customName} is not called, and a nameless NPC is the state the
 * monolith was actually in.
 *
 * <h2>The skin URL is the monolith's CDN, verbatim</h2>
 *
 * <p>{@link #SKIN_URL_FORMAT} is {@code Utils.getPngStorageUrl}'s one line, reproduced exactly.
 * That means the ten skins are fetched from the monolith's resource-pack host and
 * <b>this project owns none of them</b> — a finding rather than a choice, and the only reason to
 * carry the URL instead of dropping it is that a nameless, skinless NPC would not be the NPC anyone
 * recognises.
 *
 * <h2>Threading: main thread, and it is a boot path</h2>
 *
 * <p>{@link #placeAll()} is called from {@code postInit()} and does Bukkit entity work. The
 * right-click callback is a packet handler. Neither is ever reached from the injected
 * {@code executor}.
 */
@Slf4j
public class StructureNpcPlacer {

    /**
     * The monolith's {@code Utils.getPngStorageUrl}: a fixed CDN root plus {@code textures/}, then
     * the path, then {@code .png}. Reproduced byte for byte, including the {@code v2.0.2} segment.
     */
    public static final String SKIN_URL_FORMAT =
            "https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/textures/%s.png";

    /** The monolith's {@code "npc/structure/" + id + "-npc"} path inside the CDN root. */
    public static final String SKIN_PATH_FORMAT = "npc/structure/%s-npc";

    private final StructureService structureService;
    private final StructurePlacements placements;

    /**
     * How a Bukkit player becomes this game's player. The composition root's
     * {@code findPlayer(UUID)} seam, for {@link StructureService}'s reason: nothing on the platform
     * offers a bungee-player lookup that does not go through Bukkit, so the composition root is the
     * only place that knows how.
     */
    private final Function<UUID, BeeSwarmPlayer> findPlayer;

    /**
     * How a {@link SimulatorWorld} id becomes the Bukkit world its points were read from. Also a seam,
     * and for the same reason: {@code SimulatorWorldService.getWorld} is platform state a test cannot
     * build, and the resolution itself is already covered behind
     * {@link StructurePlacements.PointLookup}.
     */
    private final Function<String, World> findWorld;

    public StructureNpcPlacer(StructureService structureService,
                              StructurePlacements placements,
                              Function<UUID, BeeSwarmPlayer> findPlayer,
                              Function<String, World> findWorld) {
        this.structureService = Objects.requireNonNull(structureService, "structureService");
        this.placements = Objects.requireNonNull(placements, "placements");
        this.findPlayer = Objects.requireNonNull(findPlayer, "findPlayer");
        this.findWorld = Objects.requireNonNull(findWorld, "findWorld");
    }

    /**
     * Builds and adds one NPC per structure, and returns how many were added.
     *
     * <p>A structure whose point no world declares is skipped with a debug line —
     * {@link StructurePlacements#resolve} already warned once naming all of them — and a structure
     * whose world cannot be resolved is skipped with a warning, because an NPC needs a
     * {@link Location} and there is no honest way to guess one.
     *
     * <p><b>A missing NPC manager is a warning, not a throw.</b> Wada is registered before this
     * module in {@code BeeSwarmSimulatorPlugin.init()} and {@code registerModule} calls
     * {@code init()} eagerly, so its being absent is a wiring bug — but it is nine absent NPCs, and
     * taking the whole plugin down for it would cost every other subsystem. Same shape as
     * {@link dev.matswuuu.simulator.beeswarm.hive.PollenConversionService}'s missing
     * {@code BeeHiveHandler}: warn, return, lose nothing else.
     */
    public int placeAll() {
        IFlexibleNPCManager npcManager;
        try {
            npcManager = Wada.get().getFlexibleNPCManager();
        } catch (RuntimeException | LinkageError e) {
            log.warn("Wada's NPC manager is unavailable, so no structure NPC will appear: {}",
                    e.toString());
            return 0;
        }
        if (npcManager == null) {
            log.warn("Wada's NPC manager is null, so no structure NPC will appear.");
            return 0;
        }

        Collection<Structure> structures = this.structureService.getStructures();
        List<FlexibleNPC> built = new ArrayList<>(structures.size());
        for (Structure structure : structures) {
            StructurePlacement placement = this.placements.get(structure);
            if (placement == null) {
                continue;
            }
            World world = this.findWorld.apply(placement.worldId());
            if (world == null) {
                log.warn("Structure {} resolved to world '{}', which this server has no Bukkit world "
                                + "for, so its NPC is skipped.",
                        structure, placement.worldId());
                continue;
            }
            Location location = placement.location(world);
            built.add(FlexibleNPC.builder()
                    .location(location)
                    .skinFromUrl(skinUrl(structure.getId()))
                    .onPlayerRightClick((player, npc) -> onRightClick(player, structure))
                    .build());
        }

        if (!built.isEmpty()) {
            npcManager.add(built.toArray(new FlexibleNPC[0]));
        }
        log.info("Placed {} of {} structure NPCs.", built.size(), structures.size());
        return built.size();
    }

    /** The monolith's {@code getPngStorageUrl("npc/structure/" + id + "-npc")}, verbatim. */
    public static String skinUrl(String structureId) {
        return SKIN_URL_FORMAT.formatted(SKIN_PATH_FORMAT.formatted(structureId));
    }

    /**
     * A right-click on {@code structure}'s NPC.
     *
     * <p>{@link StructureService#press} answers {@code COOLDOWN} for an unresolvable player, which
     * is the same logged-out race {@code findPlayer}'s own javadoc records; the outcome is logged at
     * debug because a press with nothing behind it is not worth a warning and a press that did
     * something is already logged by the rule that did it.
     */
    private void onRightClick(Player player, Structure structure) {
        BeeSwarmPlayer gamePlayer = this.findPlayer.apply(player.getUniqueId());
        StructureService.Outcome outcome = this.structureService.press(gamePlayer, structure);
        if (outcome != StructureService.Outcome.ACTIVATED) {
            log.debug("Press of {} by {}: {}", structure, player.getUniqueId(), outcome);
        }
    }

}
