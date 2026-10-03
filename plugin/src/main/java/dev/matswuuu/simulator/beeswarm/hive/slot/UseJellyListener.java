package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.message.deserializer.json.JsonMessageDeserializer;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJellyTransformService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;

import java.util.Objects;

/**
 * The jelly use: reroll the bee in a hive slot, and charge the jellies the reroll actually cost. The
 * monolith's {@code dev.matswuuu.beeswarm.hive.slot.listener.UseJellyPayloadListener}.
 *
 * <h2>This is the one slot item path that <b>does</b> spend the item</h2>
 *
 * <p>Its last two lines were {@code playerService.addItem(gamePlayer, item, -usedAmount)} and
 * {@code hiveSlotMenu.open(gamePlayer, beeIndex)}, and that subtraction was real — so this is the
 * channel that charges, where {@link HiveSlotItemUseListener} provably does not. The asymmetry is
 * documented on both classes, because a reader who assumes "slot items are consumed" would be right
 * about one channel and wrong about the other.
 *
 * <p>{@link HiveSlotItemUseListener#charge} is the platform's {@code UseItemHandler.takeItem}
 * protocol, transcribed. It is called with {@code usedAmount} and <b>not</b> with
 * {@code payload.amount()}: the monolith charged only what the transform used, so a transform
 * satisfied by the guaranteed rung costs one jelly out of a budget of fifty.
 *
 * <h2>A refused transform charges nothing, and that is the return value's contract</h2>
 *
 * <p>{@link BssJellyTransformService#transform} answers {@code 0} for a refusal — a jelly with no
 * usable ladder, an index the roster does not have, a non-positive amount — and leaves the bee
 * untouched. {@code charge} returns early on a non-positive amount, so a refusal spends nothing. The
 * monolith got this for free because {@code addItem(gamePlayer, item, -0)} was a no-op.
 *
 * <h2>The three refusals before it are the monolith's, and they are logs rather than throws</h2>
 *
 * <p>Null bee, null item, and not holding enough. The monolith wrote all three as
 * {@code log.warn("VIOLATION. ...")} and returned, which is right: this is a per-press main-thread
 * path reached from a client packet, and a throw would cost more than the log. The bee lookup gains
 * a bounds check the monolith did not have — it did {@code getBees().get(beeIndex)} unguarded, and
 * {@link BssJellyTransformService} would have refused the same index itself a statement later.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>It writes a roster and an inventory from a {@code PayloadListener} body. Nothing here may be
 * reached from the injected {@code executor}.
 */
@Slf4j
public class UseJellyListener implements PayloadListener<UseJellyPayload> {

    private final BssJellyTransformService jellyTransformService;
    private final SimulatorPlayerService<BeeSwarmPlayer> playerService;
    private final HiveSlotMenu menu;

    public UseJellyListener(BssJellyTransformService jellyTransformService,
                            SimulatorPlayerService<BeeSwarmPlayer> playerService,
                            HiveSlotMenu menu) {
        this.jellyTransformService = Objects.requireNonNull(jellyTransformService, "jellyTransformService");
        this.playerService = Objects.requireNonNull(playerService, "playerService");
        this.menu = Objects.requireNonNull(menu, "menu");
    }

    @Override
    public String getChannel() {
        return BssChannel.HIVE_SLOT_USE_JELLY;
    }

    @Override
    public Class<? extends dev.matswuuu.message.deserializer.MessageDeserializer>
    getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public void onMessage(Player bukkitPlayer, UseJellyPayload payload) {
        BeeSwarmPlayer player = HiveSlotMenu.playerOf(bukkitPlayer);
        if (player == null) {
            log.warn("Refused a jelly use for '{}': they are not a Beeswarm player.",
                    bukkitPlayer.getName());
            return;
        }

        int beeIndex = payload.beeIndex();
        if (beeIndex < 0 || beeIndex >= player.getBees().size()
                || player.getBees().get(beeIndex) == null) {
            log.warn("VIOLATION. Player '{}' does not have bee with index '{}'", player.getId(), beeIndex);
            return;
        }

        BssJelly jelly = player.getInventory().<BssJelly>getItem(payload.itemName()).orElse(null);
        if (jelly == null) {
            log.warn("VIOLATION. Player '{}' does not have item '{}'", player.getId(), payload.itemName());
            return;
        }
        if (jelly.getQuantity().toLong() < payload.amount()) {
            log.warn("VIOLATION. Player '{}' has less item '{}'", player.getId(), payload.amount());
            return;
        }

        int charged = this.jellyTransformService.transform(jelly, player, beeIndex, payload.amount(),
                payload.settings().requiredRarity());
        HiveSlotItemUseListener.charge(this.playerService, player, jelly, charged);
        this.menu.open(player, beeIndex);
    }

}
