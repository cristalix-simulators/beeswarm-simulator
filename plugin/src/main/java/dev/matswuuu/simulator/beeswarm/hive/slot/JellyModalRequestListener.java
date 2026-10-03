package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.message.deserializer.json.JsonMessageDeserializer;
import dev.matswuuu.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;

import java.util.LinkedHashMap;
import java.util.Objects;

/**
 * Answers "what would this jelly do to this bee?" — the listener on {@code bss:jelly-modal-r}. The
 * monolith's
 * {@code dev.matswuuu.beeswarm.hive.slot.listener.RequestLoadJellyModalPayloadListener}.
 *
 * <h2>The two numbers are a projection, not a calculation, and that is why this is portable at all</h2>
 *
 * <p>The monolith called two methods on its {@code JellyManager}:
 * {@code getTransformProbability(user, jelly, rarity)}, whose entire body was
 * {@code var baseProbability = jelly.getChances().get(rarity); return baseProbability;} with a
 * {@code // todo: add luck usage} above it, and {@code getGiftedProbability(user, jelly)}, whose
 * entire body was {@code return jelly.getGiftedChance();}. <b>Neither computed anything.</b> Both took
 * a player and ignored it.
 *
 * <p>So this listener reads {@link BssJelly#getChances()} and {@link BssJelly#getGiftedChance()} —
 * the {@code jelly.yml} data the jelly slice already carried, {@code getGiftedChance()} included
 * precisely so this wave would find it — and relays them. The jelly slice did not port the two
 * methods because there was no caller; this is the caller, and what it needs was the data underneath.
 * No luck, no per-player scaling and no stat is read, which is the monolith's behaviour and not a
 * simplification of it.
 *
 * <h2>Two refusals, both the monolith's</h2>
 *
 * <p>A null bee and a null item each logged {@code VIOLATION. Received null … Probably cheater} and
 * returned. The bee lookup gains a bounds check the monolith did not have — it did
 * {@code getBees().get(beeIndex)} unguarded — and the same reasoning as {@link UseJellyListener}'s
 * applies: a per-press path from a client packet should decline, not throw.
 *
 * <h2>Who reads the answer: not the client, and that is Wave 3</h2>
 *
 * <p>{@code mod} is a twelve-line entrypoint, so {@link LoadJellyModalPayload} has no consumer yet.
 * Ported anyway for {@link HiveSlotMenuOpenPayload}'s reason.
 *
 * <p><b>Threading: main thread</b> — it reads a player's inventory and sends them a packet.
 */
@Slf4j
public class JellyModalRequestListener implements PayloadListener<RequestLoadJellyModalPayload> {

    private final MessageService messageService;

    public JellyModalRequestListener(MessageService messageService) {
        this.messageService = Objects.requireNonNull(messageService, "messageService");
    }

    @Override
    public String getChannel() {
        return BssChannel.HIVE_SLOT_JELLY_MODAL_REQUEST;
    }

    @Override
    public Class<? extends dev.matswuuu.message.deserializer.MessageDeserializer>
    getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public void onMessage(Player bukkitPlayer, RequestLoadJellyModalPayload payload) {
        BeeSwarmPlayer player = HiveSlotMenu.playerOf(bukkitPlayer);
        if (player == null) {
            log.warn("Refused a jelly modal request for '{}': they are not a Beeswarm player.",
                    bukkitPlayer.getName());
            return;
        }

        int beeIndex = payload.beeIndex();
        if (beeIndex < 0 || beeIndex >= player.getBees().size()
                || player.getBees().get(beeIndex) == null) {
            log.warn("VIOLATION. Received null bee from player '{}' at index '{}'", player.getId(), beeIndex);
            return;
        }

        BssJelly jelly = player.getInventory().<BssJelly>getItem(payload.itemName()).orElse(null);
        if (jelly == null) {
            log.warn("VIOLATION. Received null item from player '{}' named '{}'", player.getId(),
                    payload.itemName());
            return;
        }

        // The monolith built a HashMap over `item.getChances().keySet()`, so this walks the same key
        // set; LinkedHashMap so the payload's key order is the jelly's own ladder order.
        var probabilities = new LinkedHashMap<BssBeeRarity, Double>();
        for (BssBeeRarity rarity : jelly.getChances().keySet()) {
            probabilities.put(rarity, jelly.getChances().get(rarity));
        }

        this.messageService.send(bukkitPlayer, BssChannel.HIVE_SLOT_JELLY_MODAL_LOAD,
                new LoadJellyModalPayload(beeIndex, payload.itemName(), jelly.getQuantity().toLong(),
                        probabilities, jelly.getGiftedChance()),
                JsonMessageSerializer.class);
    }

}
