package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.message.deserializer.json.JsonMessageDeserializer;
import dev.matswuuu.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeType;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreat;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreatFeedService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;

import java.util.Objects;

/**
 * Answers "what would feeding this treat to this bee do?" — the listener on
 * {@code bss:feed-bee-modal-r}. The monolith's
 * {@code dev.matswuuu.beeswarm.hive.slot.listener.BeeFeedRequestLoadPayloadListener}.
 *
 * <h2>{@code treatBond} is the treat slice's own curve, not a second copy of it</h2>
 *
 * <p>The monolith called {@code beeService.getFeedXp(gamePlayer, bee, treat)} — the three-argument
 * overload, which is {@code treat.bond × favouriteTreatMultiplier if the treat is one of this bee's
 * colour's favourites × BOND_TREATS}, rounded. That arithmetic already exists here as
 * {@link BssTreatFeedService#bondPerTreat}, which the treat slice wrote and made package-visible for
 * exactly this kind of second reader. <b>Recomputing it here would give the preview and the feed two
 * answers that could drift</b>, so the modal asks the service that does the feeding. That is the only
 * reason {@code bondPerTreat} became public.
 *
 * <h2>{@code giftedRequired} is always {@code -1}, and that is the monolith's own answer</h2>
 *
 * <p>The monolith computed it in three branches: {@code 1} for {@code star-treat};
 * {@code beeService.getTreatGiftAmount()} when the treat is a favourite and
 * {@code canBeGiftedWithTreat(beeType.getRarity())}; and <b>{@code -1} otherwise</b> — the sentinel
 * for "this feed cannot gift".
 *
 * <p>On this platform <b>no feed can gift, ever</b>, and that is not a decision this slice makes: it
 * is {@link BssTreatFeedService}'s documented exclusion. {@code BeeSwarmPlayer.BeeEntry} is a frozen
 * document element with no {@code gifted} field for a flag to live in, so
 * {@code treat-giftable} and {@code treat-gift-amount} were never ported to
 * {@code simulator.beeswarm.bee.feed} — there is nothing for them to gate.
 *
 * <p>So the field is carried at the monolith's own sentinel for the closed case. That is not a
 * placeholder: {@code -1} is what the monolith sent for every treat that could not gift, and a client
 * will render it as "cannot gift". Writing anything else — {@code 0}, or a guessed gift amount — would
 * be inventing a mechanic. The wave that adds the flag changes one expression here, and
 * {@code BssTreatFeedService}'s class comment names the three constants it needs.
 *
 * <h2>{@code vip} is a real read, and it was nearly not</h2>
 *
 * <p>The monolith read {@code gamePlayer.isVip()} off its own {@code User}. The platform's
 * {@link dev.matswuuu.simulator.player.SimulatorPlayer} has {@code isVip()} and
 * {@code getVipEndTime()}, so this is a straight read. The near-miss is worth recording:
 * {@code dev.matswuuu.simulator.vip.VipService} — the service the initializer is handed — exposes only
 * {@code initVip(SimulatorPlayer)} and no per-player accessor at all, so reaching for that service
 * would have found nothing.
 *
 * <h2>The two refusals are the monolith's</h2>
 *
 * <p>A null bee and a null treat each logged {@code "Unexpected value. Probably cheater {id}"} and
 * returned. The bee lookup gains a bounds check the monolith did not have — it did
 * {@code getBees().get(beeIndex)} unguarded, and a null entry in the roster is a legal empty slot that
 * the bee chain itself models.
 *
 * <p><b>Threading: main thread.</b> It reads a player's inventory and stat value and sends them a
 * packet.
 */
@Slf4j
public class BeeFeedModalRequestListener implements PayloadListener<BeeFeedModalRequestLoadPayload> {

    /**
     * The monolith's {@code required = -1}, the sentinel its own client read as "this feed cannot
     * gift". See the class comment for why every treat lands on it here.
     */
    static final long NOT_GIFTABLE = -1L;

    private final MessageService messageService;
    private final BssTreatFeedService treatFeedService;
    private final ConfigSupplier<BssBeeTypeConfig> beeTypes;

    /**
     * @param beeTypes the catalogue the preview reads the bee's species out of. A <b>supplier</b>, for
     *                 {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts}'s reason — a captured
     *                 bean would freeze the species at boot — and a supplier rather than a bound
     *                 config as {@link HiveSlotMenu} takes, because that class reads its catalogue once
     *                 per draw while this one resolves it per request and the two are different
     *                 questions about reload visibility
     */
    public BeeFeedModalRequestListener(MessageService messageService,
                                       BssTreatFeedService treatFeedService,
                                       ConfigSupplier<BssBeeTypeConfig> beeTypes) {
        this.messageService = Objects.requireNonNull(messageService, "messageService");
        this.treatFeedService = Objects.requireNonNull(treatFeedService, "treatFeedService");
        this.beeTypes = Objects.requireNonNull(beeTypes, "beeTypes");
    }

    @Override
    public String getChannel() {
        return BssChannel.HIVE_SLOT_FEED_BEE_MODAL_REQUEST;
    }

    @Override
    public Class<? extends dev.matswuuu.message.deserializer.MessageDeserializer>
    getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public void onMessage(Player bukkitPlayer, BeeFeedModalRequestLoadPayload payload) {
        BeeSwarmPlayer player = HiveSlotMenu.playerOf(bukkitPlayer);
        if (player == null) {
            log.warn("Refused a feed modal request for '{}': they are not a Beeswarm player.",
                    bukkitPlayer.getName());
            return;
        }

        int beeIndex = payload.beeIndex();
        if (beeIndex < 0 || beeIndex >= player.getBees().size()
                || player.getBees().get(beeIndex) == null) {
            log.warn("Unexpected value. Probably cheater {}", player.getId());
            return;
        }
        BeeSwarmPlayer.BeeEntry entry = player.getBees().get(beeIndex);

        BssTreat treat = player.getInventory().<BssTreat>getItem(payload.itemName()).orElse(null);
        if (treat == null) {
            log.warn("Unexpected value. Probably cheater {}", player.getId());
            return;
        }

        BssBeeType beeType = this.beeTypes.get().getBeeTypesByName().get(entry.getType());
        if (beeType == null) {
            // The monolith could not reach this state: its Bee carried its own BeeType. Here the entry
            // holds a name, so a species configs/bee.yml has lost produces a bee the chain still moves
            // (ServerBee needs no catalogue) but that nothing can price a treat against.
            log.warn("Cannot price a treat for {} at slot {}: simulator.beeswarm.bee declares no bee "
                    + "type named '{}'.", player.getId(), beeIndex, entry.getType());
            return;
        }

        this.messageService.send(bukkitPlayer, BssChannel.HIVE_SLOT_FEED_BEE_MODAL_LOAD,
                new BeeFeedModalLoadPayload(beeIndex, HiveSlotBeeData.of(entry), player.isVip(),
                        payload.itemName(), treat.getQuantity().toLong(),
                        this.treatFeedService.bondPerTreat(treat, beeType, player), NOT_GIFTABLE),
                JsonMessageSerializer.class);
    }

}
