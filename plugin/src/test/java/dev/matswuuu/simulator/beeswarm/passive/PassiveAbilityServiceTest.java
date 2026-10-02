package dev.matswuuu.simulator.beeswarm.passive;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * The client-facing half: what {@link PassiveAbilityService} sends, on which channel, and when it
 * sends nothing at all.
 *
 * <h2>Why this service has no production caller, asserted rather than asserted-about</h2>
 *
 * <p>The monolith's two callers were {@code UserEquipShopItemListener} and
 * {@code BeeSwarmModLoadedPassiveAbilityEventListener}, both client listeners, and this port has no
 * client. So the service is reachable by type and driven from here — the same shape
 * {@code TokenService.removeClientTokens} has shipped since the token slice, and asserted by
 * {@code BssPassiveWiringTest} rather than left to a reader.
 *
 * <h2>The early return is the load-bearing half</h2>
 *
 * <p>{@code updatePassives} returns without sending when the player has no passives, and that is not
 * an optimisation: a client that received an empty full-state update would clear a HUD it had already
 * drawn. {@link #anEmptySetSendsNothingAtAll} pins it, because a version that sent the empty payload
 * would look identical in every other assertion here.
 */
class PassiveAbilityServiceTest {

    private MessageService messageService;
    private Player bukkit;
    private BeeSwarmPlayer player;
    private PassiveAbilityService service;

    @BeforeEach
    void wire() {
        this.messageService = mock(MessageService.class);
        this.bukkit = mock(Player.class);
        this.player = PassiveFixtures.player();
        this.service = new PassiveAbilityService(this.messageService, id -> this.bukkit);
    }

    /** The payload of the single send, captured through Mockito rather than read back off the channel. */
    private PassiveAbilityUpdatePayload onlyPayload() {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(this.messageService).send(eq(this.bukkit), eq(BssChannel.PASSIVE_ABILITY_UPDATE),
                captor.capture(), eq(JsonMessageSerializer.class));
        return (PassiveAbilityUpdatePayload) captor.getValue();
    }

    @Test
    void theChannelIsTheFrozenOneAndNoChannelWasAdded() {
        assertEquals("bss:psv-update", BssChannel.PASSIVE_ABILITY_UPDATE,
                "declared in the frozen commons module before this slice existed, and the monolith's "
                        + "MessageChannel.PASSIVE_ABILITY_UPDATE was the same string. commons/ is "
                        + "byte-for-byte unchanged - see BssPassiveWiringTest for the count.");

        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.FROST_WALK);
        this.service.updatePassives(this.player);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(this.messageService).send(eq(this.bukkit), eq("bss:psv-update"), captor.capture(),
                eq(JsonMessageSerializer.class));
    }

    @Test
    void anEmptySetSendsNothingAtAll() {
        this.service.updatePassives(this.player);

        verifyNoInteractions(this.messageService);
    }

    @Test
    void everyHeldPassiveIsSentAndNothingElseIs() {
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.FROST_WALK);
        PassiveFixtures.equip(this.player, EquipmentSlot.TOOL, "net", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.GOO_FOOTSTEP);

        this.service.updatePassives(this.player);

        var payload = onlyPayload();
        assertEquals(Set.of(PassiveAbility.FROST_WALK, PassiveAbility.GOO_FOOTSTEP),
                payload.addPassives().keySet(),
                "both of the player's passives, and not the four they do not have - including the two "
                        + "that are properties of a BEE rather than of a player");
        assertEquals(Set.of(), payload.removePassives(),
                "and nothing removed. The monolith sent only additions from both its methods, so "
                        + "removePassives was always empty on the wire; it is in the payload because "
                        + "the record is the monolith's, and a client that removes a passive needs the "
                        + "field to exist.");
    }

    @Test
    void updatePassiveSendsOnlyTheOneNamed() {
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.FROST_WALK);
        PassiveFixtures.equip(this.player, EquipmentSlot.TOOL, "net", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.GOO_FOOTSTEP);

        this.service.updatePassive(this.player, PassiveAbility.FROST_WALK);

        assertEquals(Set.of(PassiveAbility.FROST_WALK), onlyPayload().addPassives().keySet());
    }

    @Test
    void updatePassiveForAPassiveThePlayerDoesNotHaveSendsAnEmptyAdditionAndStillSends() {
        this.service.updatePassive(this.player, PassiveAbility.GATHERING_FLAME);

        var payload = onlyPayload();
        assertEquals(Map.of(), payload.addPassives(),
                "the monolith sent Map.of(passiveAbility, getPassiveAbility(passiveAbility)) and its "
                        + "accessor answers null for a passive the player lacks, so the wire carried "
                        + "{GATHERING_FLAME: null}. Sending an empty addition instead is a one-line "
                        + "difference in a payload whose only consumer is UI that is not ported, and "
                        + "it is the direction that cannot produce a client-side NPE. It still SENDS, "
                        + "because bss:psv-update is a full-state channel rather than an incremental "
                        + "one - the monolith sent in both cases.");
    }

    @Test
    void anAbsentBukkitPlayerIsADebugLineAndNotASend() {
        PassiveAbilityService service = new PassiveAbilityService(this.messageService, id -> null);
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.FROST_WALK);

        service.updatePassives(this.player);

        verifyNoInteractions(this.messageService);
        // Not an exception: a quit that has not been processed yet is a normal race, and this
        // repository's rule is that such a race costs a line rather than a caller's tick. The
        // identical decision is TokenService.removeClientTokens'.
    }

    @Test
    void thePayloadSerialisesThroughThePlatformsOwnMapper() {
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.FROST_WALK);
        var payload = new PassiveAbilityUpdatePayload(
                new LinkedHashMap<>(Map.of(PassiveAbility.FROST_WALK, new PassiveAbilityData())));

        // A record with two components and a nested mutable bean: the shape a Jackson payload class
        // has to be. Round-tripped through the mirror ConfigResourcesTest builds, because when a
        // client arrives it will read exactly this and this test is what says the bytes are readable.
        var mapper = ConfigResourcesTest.platformConfigMapper();
        String json = mapper.writeValueAsString(payload);

        assertTrue(json.contains("\"FROST_WALK\""),
                "the enum key is serialised by NAME, which is the spelling configs/modifier.yml and "
                        + "configs/bee.yml use - so a client and a config file agree on one "
                        + "vocabulary: " + json);
        assertTrue(json.contains("\"cooldownStart\""),
                "and PassiveAbilityData's three fields are on the wire, all zero, because nothing in "
                        + "the MONOLITH ever wrote them either - see PassiveAbilityData: " + json);
    }

    @Test
    void thePayloadCopiesBothCollections() {
        var added = new LinkedHashMap<PassiveAbility, PassiveAbilityData>();
        added.put(PassiveAbility.FROST_WALK, new PassiveAbilityData());
        var removed = new java.util.LinkedHashSet<PassiveAbility>();
        removed.add(PassiveAbility.GOO_FOOTSTEP);

        var payload = new PassiveAbilityUpdatePayload(removed, added);

        added.clear();
        removed.clear();

        assertEquals(1, payload.addPassives().size(),
                "a caller mutating its own map after handing it over must not change the payload. The "
                        + "monolith's Lombok @Value held the reference and would have.");
        assertEquals(1, payload.removePassives().size());
        assertNotSame(added, payload.addPassives());
    }

    @Test
    void theOneArgumentConstructorIsTheMonolithsAndItRemovesNothing() {
        var payload = new PassiveAbilityUpdatePayload(
                new LinkedHashMap<>(Map.of(PassiveAbility.FROST_WALK, new PassiveAbilityData())));

        assertEquals(Set.of(), payload.removePassives());
        assertEquals(1, payload.addPassives().size());
    }

    @Test
    void nullsInThePayloadBecomeEmptyRatherThanNull() {
        var payload = new PassiveAbilityUpdatePayload((Map<PassiveAbility, PassiveAbilityData>) null);

        assertEquals(Set.of(), payload.removePassives());
        assertEquals(Map.of(), payload.addPassives(),
                "Jackson will hand a client whatever is on the wire, and a null collection is the one "
                        + "thing a HUD listener iterating it cannot survive");
    }

    @Test
    void twoSendsOfTheSameSetSerialiseIdentically() {
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.FROST_WALK);
        PassiveFixtures.equip(this.player, EquipmentSlot.TOOL, "net", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.GOO_FOOTSTEP);
        var mapper = ConfigResourcesTest.platformConfigMapper();

        String first = mapper.writeValueAsString(
                new PassiveAbilityUpdatePayload(payloadOf(this.player.getPassiveAbilities())));
        String second = mapper.writeValueAsString(
                new PassiveAbilityUpdatePayload(payloadOf(this.player.getPassiveAbilities())));

        assertEquals(first, second,
                "the passive order is the enum's and the payload copies into a LinkedHashMap, so a "
                        + "packet capture of two identical updates diffs to nothing. A HashMap would "
                        + "have made the field order arbitrary between two sends.");
    }

    @Test
    void aServiceWithNoMessageServiceOrNoLookupIsRefusedAtConstruction() {
        org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class,
                () -> new PassiveAbilityService(null, id -> null));
        org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class,
                () -> new PassiveAbilityService(this.messageService, null));
        verify(this.messageService, never()).send(any(Player.class), any(String.class),
                any(Object.class), any());
    }

    @Test
    void theSamePlayerWithTheSameDataGetsTheSamePayloadInstanceValues() {
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.FROST_WALK);

        var first = this.player.getPassiveAbility(PassiveAbility.FROST_WALK);
        var second = this.player.getPassiveAbility(PassiveAbility.FROST_WALK);

        assertNotSame(first, second, "PassiveAbilityData is built fresh per read - see "
                + "PassiveAbilityData, which has the grep showing nothing wrote one in the monolith "
                + "either");
        assertSame(PassiveAbility.FROST_WALK,
                this.player.getPassiveAbilities().iterator().next(),
                "while the KEY is the enum constant itself, which is what makes a wrong id impossible");
    }

    private static Map<PassiveAbility, PassiveAbilityData> payloadOf(Set<PassiveAbility> abilities) {
        Map<PassiveAbility, PassiveAbilityData> map = new LinkedHashMap<>();
        for (PassiveAbility ability : abilities) {
            map.put(ability, new PassiveAbilityData());
        }
        return map;
    }

}