package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorPlugin;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.beeswarm.event.PlaceholderEventProperties;
import dev.matswuuu.simulator.beeswarm.item.BssAmulet;
import dev.matswuuu.simulator.beeswarm.item.BssArmor;
import dev.matswuuu.simulator.beeswarm.item.BssTool;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssAmuletDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssArmorDocument;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEgg;
import dev.matswuuu.simulator.beeswarm.item.egg.persistent.BssEggDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.BssSprinkler;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.persistent.BssSprinklerDocument;
import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.item.jelly.persistent.BssJellyDocument;
import dev.matswuuu.simulator.beeswarm.item.other.BssOtherItem;
import dev.matswuuu.simulator.beeswarm.item.other.persistent.BssOtherItemDocument;
import dev.matswuuu.simulator.beeswarm.item.lootbox.BssModifierLootbox;
import dev.matswuuu.simulator.beeswarm.item.lootbox.persistent.BssModifierLootboxDocument;
import dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier;
import dev.matswuuu.simulator.beeswarm.item.modifier.persistent.BssStatItemModifierDocument;
import dev.matswuuu.simulator.beeswarm.item.special.persistent.BssSpecialItemDocument;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreat;
import dev.matswuuu.simulator.beeswarm.item.treat.persistent.BssTreatDocument;
import dev.matswuuu.simulator.beeswarm.stat.StatRegistry;
import dev.matswuuu.simulator.database.MongoModule;
import dev.matswuuu.simulator.jackson.ObjectMapperModule;
import dev.matswuuu.simulator.wada.WadaModule;
import tools.jackson.databind.jsontype.NamedType;

public class BeeSwarmSimulatorPlugin extends SimulatorPlugin {

    /**
     * The order of the nine registrations below is load-bearing: {@link #registerModule} calls
     * {@code init()} eagerly, so each module must be fully initialised before the next one reads
     * it. The object mapper first (the config module binds through it), the config module second
     * ({@code MongoModule} needs its resolved {@code MongoConfig}), wada third, and the
     * composition root last — it consumes all three.
     */
    @Override
    public void init() {
        // The configure(...) call is load-bearing and not decoration. It registers the two
        // polymorphic families the platform delegates to each game, and both fail the same way:
        // silently at boot, loudly on the first player.
        //
        // EventProperties is abstract with an empty @JsonSubTypes, so simulator.event cannot
        // resolve its own type id without this; Beeswarm has no events, so the only subtype
        // registered is the placeholder that satisfies @NotEmpty.
        //
        // GameObjectDocument is the other half of the same problem, one wave later.
        // PlayerInventoryDocument holds Map<String, List<GameObjectDocument<?>>>, and
        // GameObjectDocument carries @JsonTypeInfo(property = "type") itself, so reading a
        // player's inventory back out of Mongo needs a NamedType for every document class a stored
        // item can be, or every stored tool and mask fails with InvalidTypeIdException: "Could not
        // resolve type id 'tool'".
        // GameObjectDocument.REGISTRY - the manual map GameObjectDocument.from() reads - is a
        // *different* registry and is populated in BeeSwarmSimulatorModule.registerBeans(); it
        // covers the write direction, this covers the read direction, and neither implies the
        // other. The type string must be each document's own TYPE so both agree on what "tool",
        // "armor", "amulet", "special", "stat-modifier" and "lootbox-modifier" mean, and there is
        // one NamedType per document class because the documents are siblings rather than subtypes -
        // see BssArmorDocument.
        var mapperModule = registerModule(new ObjectMapperModule())
                .configure(builder -> builder.registerSubtypes(
                        new NamedType(PlaceholderEventProperties.class, PlaceholderEventProperties.TYPE),
                        new NamedType(BssItemDocument.class, BssTool.TYPE),
                        new NamedType(BssArmorDocument.class, BssArmor.TYPE),
                        new NamedType(BssAmuletDocument.class, BssAmulet.TYPE),
                        // The sprinkler document, one id, and the fourth shopItem family. It stores
                        // the name and nothing else - like the tool's and the armour's - and the
                        // transient half (BssSprinkler.getConstructions()) is unreachable across a
                        // login for exactly that reason. Without this NamedType a stored sprinkler
                        // throws InvalidTypeIdException on the next login, not at boot.
                        new NamedType(BssSprinklerDocument.class, BssSprinkler.TYPE),
                        new NamedType(BssSpecialItemDocument.class, BssSpecialItem.TYPE),
                        // One id for all forty-one eggs. The monolith had two TYPE_MAP keys, `egg` and
                        // `certain-egg`, and SimulatorPlayerInventory.getSection answers `other` for
                        // both anyway - so splitting them would have bought two document classes, two
                        // sections and two limits for a distinction nothing reads.
                        new NamedType(BssEggDocument.class, BssEgg.TYPE),
                        // The treats and the jellies, one id each - and both are CountableItem, so
                        // these two documents carry a BigNumberDocument alongside the name for the
                        // same reason BssSpecialItemDocument does. See BssTreat and BssJelly.
                        new NamedType(BssTreatDocument.class, BssTreat.TYPE),
                        new NamedType(BssJellyDocument.class, BssJelly.TYPE),
                        // The `item.base.other` family, one id, and the sixth item document. It
                        // stores the name AND a BigNumberDocument - the third document here to do so,
                        // with BssTreatDocument and BssModifierLootboxDocument - because the stack
                        // count is the only number an ant pass has and nothing else holds it.
                        //
                        // The id is `inventory`, the monolith's TYPE_MAP key for InventoryItem, and
                        // NOT the prefix's `other`: the write direction writes whatever Jackson's
                        // @JsonTypeInfo resolved here, so the read direction has to agree with it or
                        // every stored ant pass throws InvalidTypeIdException on the next login - at
                        // no point during boot, on the first player who logs in holding one. This is
                        // the third of the three registrations a family needs and the only one that
                        // is silent when missing; see BssOtherItemDocument.
                        new NamedType(BssOtherItemDocument.class, BssOtherItem.TYPE),
                        // The modifiers and the modifier crates, one id each, and the two documents
                        // that need a BigNumberDocument for different reasons: the crate stacks, so
                        // BssModifierLootboxDocument stores its quantity like BssTreatDocument's, and
                        // the modifier stores its rolled stats as a List<StatDocument<?>> like
                        // BssAmuletDocument's. Both documents also extend the platform's
                        // IdentifiableGameObjectDocument, which contributes the UUID - see
                        // BssStatItemModifier for why a modifier's is load-bearing.
                        new NamedType(BssStatItemModifierDocument.class, BssStatItemModifier.TYPE),
                        new NamedType(BssModifierLootboxDocument.class, BssModifierLootbox.TYPE)
                ));
        var objectMapper = mapperModule.buildMapper();

        var configModule = registerModule(new BeeSwarmConfigModule(objectMapper));
        // The config module has already reloaded, so simulator.stat is bound. Validate it here,
        // before any module is registered: a name stat.yml does not declare throws from this
        // line, at boot, naming every missing stat at once. Without it the throw comes from
        // SimulatorPlayer.getStatValue instead - on whichever player's action read the stat
        // first, one name at a time.
        StatRegistry.register(configModule.getStatConfig().get());

        var mongoModule = registerModule(
                new MongoModule(this, objectMapper, configModule.getMongoConfig()));
        registerModule(new WadaModule(this, true));
        registerModule(new BeeSwarmSimulatorModule(this, objectMapper, configModule));
    }

}
