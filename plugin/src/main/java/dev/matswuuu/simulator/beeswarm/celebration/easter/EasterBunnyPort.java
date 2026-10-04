package dev.matswuuu.simulator.beeswarm.celebration.easter;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.function.Consumer;

/**
 * The three Wada calls the easter celebration makes, behind an interface, because
 * <b>none of them can be reached from a unit test</b>.
 *
 * <p>The monolith's {@code CelebrationEasterManager} went straight through the injected
 * {@code Wada} field, which Spring supplied. This project's composition root hands out no Wada
 * reference to game services and there is nothing to mock: {@code Wada.get()} is a static that
 * reaches the running module, and {@code IFlexibleNPCManager} and {@code IAlertManager} are
 * {@code gg.cristalix.wada} interfaces on a jar that carries the whole Wada runtime.
 *
 * <p>So each method below is one monolith line, in order:
 *
 * <table border="1">
 *   <caption>port to monolith line</caption>
 *   <tr><th>port</th><th>monolith</th></tr>
 *   <tr><td>{@link #spawn}</td>
 *       <td>{@code FlexibleNPC.builder()…build()} → {@code wada.getFlexibleNPCManager().add(npc)}
 *           and {@code bunnies.add(npc.getNpcData().getEntityId())}</td></tr>
 *   <tr><td>{@link #remove}</td><td>{@code npcManager.remove(npcManager.getNpc(id))}</td></tr>
 *   <tr><td>{@link #hotBarMessage}</td>
 *       <td>{@code wada.getAlertManager().sendHotBarMessage(HotBarMessage.builder()
 *           .message(…).build(), player)}</td></tr>
 * </table>
 *
 * <p><b>Every one of these three was verified with {@code javap} against the resolved
 * {@code gg.cristalix:wada:4.18.1} jar</b> rather than assumed, and the two that decided the port:
 * {@code FlexibleNPC$Builder} carries {@code entityType}, {@code entityScaleData},
 * {@code shouldLookAtPlayer}, {@code customName} and {@code onPlayerRightClick}; and
 * {@code FlexibleNPC.getNpcData()} returns
 * {@code gg.cristalix.wada.component.flexiblenpc.common.NpcData}, whose {@code getEntityId()} is an
 * {@code int} — so the monolith's bunny-id bookkeeping ports as-is. {@code Wada.get()} itself is
 * static and {@code getFlexibleNPCManager()}/{@code getAlertManager()} are its instance methods.
 *
 * <h2>Why not a Bukkit listener, as {@code StructureNpcPlacer} also does</h2>
 *
 * <p>Because that class's NPC placement is reached <em>once</em>, from {@code postInit()}, and it
 * needs no NPC handle afterwards — so its untestable half is four lines and the rest is testable.
 * This one is different in a load-bearing way: the easter bunnies are added and removed over the life
 * of a celebration and the manager holds their ids, so the manager itself owns state that the sweep
 * drives. Making the whole manager untestable to keep the Wada calls inline would have cost the
 * reward logic, which is the only part with a bug worth hunting.
 *
 * <p>The production implementation is a lambda-free class in the composition root — see
 * {@code BeeSwarmSimulatorModule}'s {@code wadaEasterBunnies()}. It is not a platform registry
 * reader, so it is built where it is used rather than kept as a module field.
 *
 * @see CelebrationEasterManager
 */
public interface EasterBunnyPort {

    /**
     * Adds one rabbit NPC at {@code location} whose right-click runs {@code onFound}.
     *
     * @param location where it stands. Never null. The manager passes the same {@link Location} it
     *                 keeps, because the callback is the only thing that knows which bunny was
     *                 clicked and {@code Location.toBlockKey()} is how it is identified.
     * @param onFound  run with the clicking player. Never null.
     * @return the new NPC's id, for {@link #remove(int)}. {@code 0} or negative is not rejected here;
     *         {@code NpcData.getEntityId()} is an {@code int} and the monolith stored it in a
     *         {@code Set<Integer>} without a check, so a fake returning one is asserting on the
     *         manager's bookkeeping and not on Wada.
     */
    int spawn(Location location, Consumer<Player> onFound);

    /**
     * Removes the NPC with this id.
     *
     * @return whether an NPC was there to remove. {@code false} means it was already gone, which is
     *         a normal outcome and not an error — see {@link CelebrationEasterManager#removeBunnies()}
     *         for the monolith crash this return value replaces.
     */
    boolean remove(int npcId);

    /**
     * Sends {@code message} to {@code player} in the hotbar slot line.
     *
     * <p>The monolith's two {@code alert} strings. Both are Wada's {@code HotBarMessage}, not chat,
     * and they are the <em>only</em> thing a player sees when they click a bunny — the two
     * {@code notification} strings are vanilla chat and go through a different seam.
     */
    void hotBarMessage(Player player, String message);
}
