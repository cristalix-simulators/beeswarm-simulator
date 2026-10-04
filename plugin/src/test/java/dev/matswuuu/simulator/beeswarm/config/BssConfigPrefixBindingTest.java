package dev.matswuuu.simulator.beeswarm.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.config.ConfigKey;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * <b>Does a shipped config file's content reach a bean at all?</b>
 *
 * <p>{@link ConfigResourcesTest} answers a different question and cannot answer this one. It runs the
 * real {@code ConfigurationService#reload()} over every registered prefix, and
 * {@code reload()} throws only when a bean <em>violates its constraints</em>. A subtree the bean
 * cannot hold is not a constraint violation: {@code FAIL_ON_UNKNOWN_PROPERTIES} is off on the config
 * mapper, so {@code bindConfig}'s {@code readerForUpdating} drops every unrecognised key and binds an
 * all-default instance. The result is a file that is <b>entirely inert and entirely invisible</b> —
 * it is in the registered set, it is in the merged tree, it passes the boot gate, and no bean ever
 * sees a value from it.
 *
 * <p>Two shipped files are in exactly that state today, and both are the same defect:
 *
 * <table>
 *   <caption>The two inert shipped files</caption>
 *   <tr><th>file</th><th>prefix</th><th>declares</th><th>the class holds</th></tr>
 *   <tr><td>{@code chat.yml}</td><td>{@code simulator.chat}</td>
 *       <td>{@code multi-chat}</td><td>{@code joinMessage}, {@code scheduledMessages},
 *           {@code randomMessages}, {@code randomMessageInterval}</td></tr>
 *   <tr><td>{@code permission.yml}</td><td>{@code simulator.permission}</td>
 *       <td>{@code groups}, {@code groupMembers}</td>
 *       <td>{@code permissions}, {@code globalPermissions}</td></tr>
 * </table>
 *
 * <p>Both are <b>100% discarded</b> — not "mostly", not "one key": there is no key in either file
 * that binds. Both are {@code sprukkit.*} framework files that {@code tools/migrate-configs}
 * re-prefixed onto a prefix the platform already owns, and both are {@code migrated} because they
 * were restored verbatim by owner order. {@code BssChatFamilyTest} holds the first of the two;
 * nothing held the second until this class.
 *
 * <p><b>Why this is a guard and not a paragraph.</b> The check is mechanical over all
 * {@value #PREFIX_COUNT} registered prefixes rather than a list of files somebody remembered to look
 * at, so the next {@code sprukkit.*} file re-prefixed onto a platform-owned prefix fails a build
 * instead of passing a boot gate. It is deliberately shallow — it compares the merged tree's
 * <b>top-level</b> keys against the bean at that prefix — because a deep walk cannot tell a real
 * discard from a Jackson artifact: a polymorphic {@code type} discriminator is not a bean property,
 * and a subtype's fields are not on its base. Those two artifact classes are the reason this file
 * looks as small as it does, and {@link #theShallowWalkIsNotVacuous()} is what keeps the shallowness
 * from being a silent coverage hole.
 *
 * <p><b>Nothing here asserts that the inertness is correct.</b> {@code chat.yml} and
 * {@code permission.yml} carry five real player UUIDs, one realm chat id, four permission-group names
 * and a pinned cape URL, and they were restored by owner order against the tool's own
 * recommendation. Whether they should still be shipped is a separate ruling and belongs to it; this
 * class only holds the shape honest so the next reader is not sent looking for a class that does
 * not exist.
 */
class BssConfigPrefixBindingTest {

    /**
     * The number of prefixes {@code BeeSwarmConfigModule} registers: 23 {@code wada.*} (from the
     * Wada config modules {@code BaseConfigModule} constructs), 31 platform
     * ({@code ConfigModule}'s 27 plus {@code BaseConfigModule}'s 4), and 43 game.
     *
     * <p><b>98 -&gt; 94, and four names -&gt; none, when the phenomenon system was removed.</b> The
     * four were the picker plus its three declarations — {@code simulator.beeswarm.phenomenon},
     * {@code .draught}, {@code .rain} and {@code .snow} — and the count is the weaker half of this
     * assertion, which is why {@link #thePhenomenonPrefixesAreNoLongerRegistered()} sits beside it:
     * a count that fell by four is equally well explained by four <em>unrelated</em> prefixes
     * disappearing, and only the named absence says which four. That test is the replacement for
     * the number, not a companion to it.
     *
     * <p><b>94 -&gt; 93, and one name -&gt; none, when the badge system was removed.</b> The one was
     * {@code simulator.beeswarm.badge} - the game's own prefix, registered by
     * {@code BeeSwarmConfigModule} and never by simulator-core, which is why unlike
     * {@code simulator.quest} and {@code simulator.shop} it could be unregistered and its YAML
     * deleted at all. The count is the weaker half of this assertion, which is why
     * {@link #theBadgePrefixIsNoLongerRegistered()} sits beside it: a count that fell by one is
     * equally well explained by one <em>unrelated</em> prefix disappearing, and only the named
     * absence says which one. That test is the replacement for the number, not a companion to it.
     *
     * <p><b>93 -&gt; 92, and one name -&gt; none, when the celebration system was removed.</b> The
     * one was {@link #CELEBRATION_PREFIX}, and it went the badge system's way for the same measured
     * reason: measured against the resolved simulator-core jar, {@code ConfigModule} registers 27
     * prefixes and <b>none of them is {@code celebration}</b> — {@code grep -ril celebration} over
     * every extracted entry of that jar returns <b>zero files</b> — and
     * {@code EasterCelebrationConfiguration} carried only {@code @NotBlank}/{@code @NotNull}, so no
     * simulator-core change was needed to unregister it and delete {@code configs/celebration.yml}.
     * Again the count is the weaker half, and {@link #theCelebrationPrefixIsNoLongerRegistered()} is
     * what says which one.
     *
     * <p>Pinned so the walk below cannot quietly stop covering prefixes. {@link #everyRegisteredPrefixBindsItsTopLevelKeys()}
     * is otherwise satisfied by an empty prefix list, which is the vacuity this project has been
     * bitten by repeatedly.
     */
    private static final int PREFIX_COUNT = 92;

    /**
     * The prefix the phenomenon picker was registered at, and the root of the three declaration
     * prefixes under it. Named because {@link #thePhenomenonPrefixesAreNoLongerRegistered()} asserts
     * against the whole subtree rather than four literals, and a test cannot take a class reference
     * to a deleted one.
     */
    private static final String PHENOMENON_PREFIX = "simulator.beeswarm.phenomenon";

    /**
     * The prefix the badge catalogue was registered at, named for the same reason as
     * {@link #PHENOMENON_PREFIX}: {@link #theBadgePrefixIsNoLongerRegistered()} asserts against the
     * whole subtree rather than one literal, and a test cannot take a class reference to a deleted
     * config class.
     */
    private static final String BADGE_PREFIX = "simulator.beeswarm.badge";

    /**
     * The prefix the easter celebration's window was registered at, and the root of any child a
     * second celebration would have added — the same shape as {@link #BADGE_PREFIX} and
     * {@link #PHENOMENON_PREFIX}, and named for the same reason:
     * {@link #theCelebrationPrefixIsNoLongerRegistered()} asserts against the whole subtree rather
     * than one literal, and a test cannot take a class reference to a deleted config class.
     *
     * <p><b>Note this was a CHILD prefix with no parent</b>, which is the shape
     * {@link #CHILD_PREFIX_KEYS} exists to police elsewhere: there is no
     * {@code simulator.beeswarm.celebration}, because the monolith's tree had {@code celebration} at
     * the top with nothing but {@code easter} under it. So the substring check below is what stops a
     * future slice re-adding a <em>parent</em> instead.
     */
    private static final String CELEBRATION_PREFIX = "simulator.beeswarm.celebration";

    /**
     * Prefixes whose config class cannot be reflected on at all from this test classpath, because
     * the class itself names a type from a server-only artifact.
     *
     * <p>{@code RealmConfig} names {@code ru.cristalix.core.realm.RealmId} and
     * {@code MongoConfig} names {@code com.mongodb.*}. Neither can be loaded here, so the sweep this
     * slice ran <b>cannot say</b> whether {@code core.yml}'s and {@code mongo.yml}'s contents bind, and
     * it does not guess. They are named here as unclassified and the set is pinned, so one of them
     * becoming classifiable is a build failure that asks for a classification rather than a silent
     * demotion to "clean".
     *
     * <p>This is the honest residue of the sweep, and it is what is left for {@code realm}.
     */
    private static final Set<String> UNCLASSIFIABLE = Set.of(
            "core.realm",                 // RealmConfig.lobbyFallback -> ru.cristalix.core.realm.RealmId
            "simulator.database.mongo"    // MongoConfig.getClientSettings -> com.mongodb.*
    );

    /**
     * Prefixes {@code ConfigResourcesTest} never runs {@code reload()} on, because their config class
     * needs a server-only artifact the test runtime classpath does not have.
     *
     * <p>Distinct from {@link #UNCLASSIFIABLE}: these classes <em>reflect</em> but do not
     * <em>bind</em> here, so their shipped contents have never been validated by any test in this
     * repository. Three of the four carry a shipped file — {@code core.yml},
     * {@code donate.yml} (with {@code vip.yml} at the child prefix) and {@code leaderboard.yml} — and
     * {@link #everyRegisteredPrefixBindsItsTopLevelKeys()} deliberately does <b>not</b> claim they are
     * sound. It only reports whether a declared key has a property to land in, which is a weaker
     * statement than "binds", and for these four it is not a statement at all.
     */
    private static final Set<String> NEVER_VALIDATED_BY_THE_GATE = Set.of(
            "core.realm",
            "simulator.database.mongo",
            "simulator.donate",
            "simulator.leaderboard"
    );

    /**
     * Registered prefixes that carry <b>nothing at all</b> in {@code configs/} — the merged tree has
     * no node at them, so there is nothing to compare and the walk correctly skips them.
     *
     * <p>Mostly the 23 {@code wada.*} prefixes, whose configs ship inside the Wada plugin rather than
     * here, plus {@code simulator.inventory} and {@code simulator.visual.worldDisplay}. Pinned for
     * the same reason as {@link #PREFIX_COUNT}: a prefix moving into or out of this set is a change
     * to what the gate covers, and it should be a build failure rather than a silent widening.
     */
    private static final Set<String> CARRIES_NO_TREE = Set.of(
            "simulator.inventory",
            "simulator.visual.worldDisplay",
            "wada.addons.donateMenu",
            "wada.addons.tutorialMenu",
            "wada.banner",
            "wada.battlePass",
            "wada.board",
            "wada.cube",
            "wada.healthBar",
            "wada.healthDisplay",
            "wada.hud",
            "wada.indicator",
            "wada.menu.top",
            "wada.nameTag",
            "wada.npc",
            "wada.phrase",
            "wada.screenDimmer",
            "wada.sphere",
            "wada.structure",
            "wada.talent",
            "wada.tycoonPlate",
            "wada.worldMarker",
            "wada.worldReactiveProgress",
            "wada.worldText",
            "wada.zone"
    );

    /**
     * Top-level keys that the merged tree carries under a parent prefix and that are <b>deliberately
     * not</b> the parent's to bind, because a separate {@code ConfigKey} binds them at their own
     * prefix.
     *
     * <p>All two are one design, applied twice. {@code ConfigurationService.registerConfig} binds one
     * class at one prefix, so a child key needs a child prefix: {@code simulator.donate.vip} beside
     * {@code simulator.donate}, and {@code simulator.beeswarm.bee.feed} beside
     * {@code simulator.beeswarm.bee}. A THIRD case was the phenomenon family
     * ({@code draught}, {@code rain}, {@code snow}) and it is gone: the system was removed, so
     * neither the parent prefix nor any of its three children is registered and
     * {@code configs/phenomenon.yml} is deleted.
     *
     * <p>Asserting the exact set rather than allowing any unbindable key keeps the exemption from
     * becoming a hole: a third child key added without a child prefix, or a child prefix removed
     * while its key stays, both fail here.
     */
    private static final Map<String, Set<String>> CHILD_PREFIX_KEYS = Map.of(
            "simulator.donate", Set.of("vip"),
            "simulator.beeswarm.bee", Set.of("feed")
    );

    /**
     * Top-level keys the merged tree carries that no bean at that prefix can hold.
     *
     * <p><b>This is the finding, and it is the set a guard exists to keep empty.</b> Every entry is a
     * shipped file whose every key lands here.
     */
    private static final Map<String, Set<String>> UNBINDABLE = Map.of(
            "simulator.chat", Set.of("multi-chat"),
            "simulator.permission", Set.of("groups", "groupMembers")
    );

    /**
     * The sweep's whole answer: every {@code sprukkit.*} framework file that
     * {@code tools/migrate-configs} re-prefixed onto a prefix the platform already owns, and what
     * became of it.
     *
     * <p>Four files, and the table is the deliverable. Two are inert, one cannot be classified, and
     * one binds its declared key but has never been validated by the gate.
     *
     * <p>Two more framework sources are <b>not</b> here and the omission is deliberate.
     * {@code sprukkit/resource-pack.yml}, {@code sprukkit/sprukkit-{dev,prod,test}.yml} and
     * {@code mongo.yml} are {@code dropped} and produced no shipped file at all; and the fourteen
     * {@code sprukkit/wada/**} files the tool filed under {@code wada.*} are Wada's own, addressed to
     * prefixes Wada registers, which this repository does not ship.
     *
     * <p>{@code sprukkit/core/donate.yml}, {@code sprukkit/guide.yml} and {@code sprukkit/world.yml}
     * are framework <em>paths</em> holding <em>game content</em> — a donate catalogue, a guide, a
     * world's map groups — and each binds its declared key, so they are shape-compatible and are
     * named in the report rather than here.
     */
    private static final Map<String, String> FRAMEWORK_FILES_ON_PLATFORM_PREFIXES = Map.of(
            // sprukkit/wada/chat.yml -> simulator.chat, ChatConfig
            "simulator.chat", "INERT: declares multi-chat; ChatConfig holds joinMessage, "
                    + "scheduledMessages, randomMessages, randomMessageInterval",
            // sprukkit/core/permission.yml -> simulator.permission, PermissionConfig
            "simulator.permission", "INERT: declares groups and groupMembers; PermissionConfig holds "
                    + "permissions and globalPermissions",
            // sprukkit/core/realm.yml -> core.realm, RealmConfig
            "core.realm", "UNCLASSIFIABLE: RealmConfig names ru.cristalix.core.realm.RealmId, and "
                    + "reload() never runs on this prefix in any test here",
            // sprukkit/wada/board.yml -> simulator.leaderboard, LeaderboardConfig
            "simulator.leaderboard", "UNKNOWN: declares leaderboards, which LeaderboardConfig holds, "
                    + "but reload() never runs on this prefix so nothing below that key is proven"
    );

    /**
     * The two inert ones, pinned as a set so the table above and the guard below cannot disagree.
     */
    private static final Set<String> INERT = Set.of("simulator.chat", "simulator.permission");

    /**
     * The guard. Walks <b>every</b> registered prefix — not a list of files somebody remembered — and
     * fails on a top-level key the bean at that prefix cannot hold, unless the key is a documented
     * child prefix or the class cannot be reflected on at all.
     */
    @Test
    void everyRegisteredPrefixBindsItsTopLevelKeys() {
        Map<String, Set<String>> unbindable = new TreeMap<>();
        Set<String> noTree = new TreeSet<>();
        Set<String> unclassifiable = new TreeSet<>();
        List<String> walk = new ArrayList<>();

        for (ConfigKey key : registeredPrefixes()) {
            JsonObject node = nodeAt(mergedTree(), key.prefix());
            if (node == null) {
                noTree.add(key.prefix());
                continue;
            }
            Set<String> names;
            try {
                names = propertyNames(key.configClass());
            } catch (LinkageError e) {
                unclassifiable.add(key.prefix());
                continue;
            }
            for (String top : node.keySet()) {
                if (normalise(top) == null || hasProperty(names, top)) {
                    continue;
                }
                unbindable.computeIfAbsent(key.prefix(), prefix -> new TreeSet<>()).add(top);
            }
            walk.add(key.prefix());
        }

        assertEquals(new TreeSet<>(CARRIES_NO_TREE), noTree,
                "Prefixes that carry nothing in configs/ changed. One moving into this set means a "
                        + "shipped file stopped reaching a bean; one moving out means the gate just "
                        + "started covering it. Either is worth reading before accepting.");
        assertEquals(new TreeSet<>(UNCLASSIFIABLE), unclassifiable,
                "The set of prefixes whose config class cannot be reflected on this classpath "
                        + "changed. If one grew, a config class started depending on something the "
                        + "test classpath cannot see. If one shrank, the cause changed and the "
                        + "exclusion is now hiding an unclassified prefix.");

        // Strip the documented exemptions — the child prefixes, and the two inert files this class
        // exists to pin — then anything left is a new collision and must not be tolerated.
        Map<String, Set<String>> unexplained = new TreeMap<>();
        unbindable.forEach((prefix, keys) -> {
            Set<String> left = new TreeSet<>(keys);
            left.removeAll(CHILD_PREFIX_KEYS.getOrDefault(prefix, Set.of()));
            left.removeAll(UNBINDABLE.getOrDefault(prefix, Set.of()));
            if (!left.isEmpty()) {
                unexplained.put(prefix, left);
            }
        });
        assertEquals(Map.of(), unexplained,
                "A shipped config file declares a top-level key that the bean at its prefix cannot "
                        + "hold, so the whole subtree is SILENTLY DISCARDED and the file is inert "
                        + "while looking healthy - FAIL_ON_UNKNOWN_PROPERTIES is off, so reload() "
                        + "binds an all-default instance and ConfigResourcesTest cannot see it at all. "
                        + "Either move the file to a prefix whose class holds it, or delete it. If it "
                        + "is one of the restored framework files restored verbatim BY OWNER ORDER, "
                        + "add it to UNBINDABLE with that reason rather than loosening this.\n"
                        + "walked " + walk.size() + " prefixes with a node in configs/");

        assertEquals(PREFIX_COUNT, registeredPrefixes().size(),
                "The registered prefix count changed (" + registeredPrefixes().size() + " != "
                        + PREFIX_COUNT + "). Everything above is a claim about the registered set, so "
                        + "re-read it rather than adjusting the number.");
    }

    /**
     * The phenomenon prefixes are gone, by name — the absence that {@link #PREFIX_COUNT} cannot
     * express.
     *
     * <p><b>Why this is a test and not a line in the report.</b> Four prefixes left the registered
     * set, so {@link #PREFIX_COUNT} fell from 98 to 94, and a number is satisfied by <em>any</em> four
     * prefixes leaving. A future slice that dropped a prefix nobody meant to drop would land on 93
     * and read as "expected, it is going down"; one that dropped three phenomenon prefixes and one
     * unrelated one would land on exactly 94 and pass. This names all four, so neither can.
     *
     * <p><b>And it asserts the parent too, not just the children.</b> Registering
     * {@code simulator.beeswarm.phenomenon.draught} without its parent would leave the three
     * declarations binding against a prefix nothing owns — the shape this class's
     * {@link #CHILD_PREFIX_KEYS} exemption exists to police, and the reason the check is written as
     * "no prefix at or under {@code simulator.beeswarm.phenomenon}" rather than as four literals.
     *
     * <p>The shipped file is checked here too, because a prefix can be unregistered while its YAML
     * stays: that combination is the one that would leave {@code configs/phenomenon.yml} sitting in
     * the tree contributing a subtree no bean ever reads — precisely the inert-file state this class
     * was written to catch, reached from the other direction.
     */
    @Test
    void thePhenomenonPrefixesAreNoLongerRegistered() {
        Set<String> registered = new TreeSet<>();
        for (ConfigKey key : registeredPrefixes()) {
            registered.add(key.prefix());
        }

        List<String> survivors = registered.stream()
                .filter(prefix -> prefix.equals(PHENOMENON_PREFIX) || prefix.startsWith(PHENOMENON_PREFIX))
                .toList();
        assertEquals(List.of(), survivors,
                "A phenomenon prefix is registered again. The system was removed - package, config "
                        + "file, scheduled sweep and all - so a registered prefix here binds a config "
                        + "class nothing can reach, or reintroduces the family through a back door.\n"
                        + survivors);

        assertFalse(shippedConfigs().contains("phenomenon.yml"),
                "configs/phenomenon.yml is shipped again while no prefix reads it. An unregistered "
                        + "prefix with a file behind it is an INERT config: the merged tree carries "
                        + "the subtree, no bean binds it, FAIL_ON_UNKNOWN_PROPERTIES is off, and both "
                        + "this class and ConfigResourcesTest pass over it silently.");
    }

    /**
     * The badge prefix is gone, by name — the absence that {@link #PREFIX_COUNT} cannot express.
     *
     * <p><b>Why this is a test and not a line in the report.</b> One prefix left the registered set,
     * so {@link #PREFIX_COUNT} fell from 94 to 93, and a number is satisfied by <em>any</em> one
     * prefix leaving. A future slice that dropped a prefix nobody meant to drop would land on 93 and
     * read as "expected, it is going down". This names it, so that cannot happen.
     *
     * <p><b>And it checks the file, which is the half that is easy to leave behind.</b> A prefix can
     * be unregistered while its YAML stays, and that combination is the inert-file state this class
     * was written to catch, reached from the other direction: the merged tree would carry the badge
     * subtree, no bean would bind it, {@code FAIL_ON_UNKNOWN_PROPERTIES} is off, and both this class
     * and {@code ConfigResourcesTest} would pass over it silently. {@code configs/badge.yml} was
     * 34 346 bytes and the file is deleted with the prefix.
     *
     * <p>Written against the whole subtree rather than one literal, for the reason
     * {@link #thePhenomenonPrefixesAreNoLongerRegistered()} writes it out: registering a child
     * prefix without its parent binds a config class nothing can reach, which is the shape
     * {@link #CHILD_PREFIX_KEYS} exists to police.
     */
    @Test
    void theBadgePrefixIsNoLongerRegistered() {
        Set<String> registered = new TreeSet<>();
        for (ConfigKey key : registeredPrefixes()) {
            registered.add(key.prefix());
        }

        List<String> survivors = registered.stream()
                .filter(prefix -> prefix.equals(BADGE_PREFIX) || prefix.startsWith(BADGE_PREFIX))
                .toList();
        assertEquals(List.of(), survivors,
                "A badge prefix is registered again. The system was removed - package, config file, "
                        + "persisted per-player badge map and StatProvider - so a registered prefix "
                        + "here binds a config class nothing can reach, or reintroduces the family "
                        + "through a back door.\n" + survivors);

        assertFalse(shippedConfigs().contains("badge.yml"),
                "configs/badge.yml is shipped again while no prefix reads it. An unregistered prefix "
                        + "with a file behind it is an INERT config: the merged tree carries the "
                        + "subtree, no bean binds it, FAIL_ON_UNKNOWN_PROPERTIES is off, and both this "
                        + "class and ConfigResourcesTest pass over it silently.");
    }

    /**
     * The celebration prefix, and its whole subtree, are gone.
     *
     * <p><b>The replacement for {@link #PREFIX_COUNT}'s arithmetic, and for the reason the badge
     * test above gives.</b> A count that fell by one is equally well explained by one
     * <em>unrelated</em> prefix disappearing; only a named absence says which one, so this is the
     * replacement for the number rather than a companion to it.
     *
     * <p>Written against the <b>subtree</b>, not the one literal
     * {@code simulator.beeswarm.celebration.easter}, because the removed prefix was a child with no
     * parent and that shape recurs: a second celebration would have been a second
     * {@code .<name>} child under the same {@code CELEBRATION_PREFIX}. Checking the subtree means
     * this fails for a re-added parent as well as for the exact child, which is the case
     * {@link #CHILD_PREFIX_KEYS} exists to police on the binding side.
     */
    @Test
    void theCelebrationPrefixIsNoLongerRegistered() {
        Set<String> registered = new TreeSet<>();
        for (ConfigKey key : registeredPrefixes()) {
            registered.add(key.prefix());
        }

        List<String> survivors = registered.stream()
                .filter(prefix -> prefix.equals(CELEBRATION_PREFIX)
                        || prefix.startsWith(CELEBRATION_PREFIX))
                .toList();
        assertEquals(List.of(), survivors,
                "A celebration prefix is registered again. The system was removed - package, config "
                        + "file, the composition root's sweep and its Wada seams, and the persisted "
                        + "per-player found-bunny set - so a registered prefix here binds a config "
                        + "class nothing can reach, or reintroduces the family through a back door.\n"
                        + survivors);

        assertFalse(shippedConfigs().contains("celebration.yml"),
                "configs/celebration.yml is shipped again while no prefix reads it. An unregistered "
                        + "prefix with a file behind it is an INERT config: the merged tree carries "
                        + "the subtree, no bean binds it, FAIL_ON_UNKNOWN_PROPERTIES is off, and both "
                        + "this class and ConfigResourcesTest pass over it silently. That is the "
                        + "same shape as the two inert files asserted elsewhere in this class, and "
                        + "it is worse here, because the file's whole content is three values "
                        + "(a name and two dates) of which none can reach a player either way.");
    }

    /** The file names {@code ClasspathConfigProvider} finds under {@code configs/}, verbatim. */
    private static Set<String> shippedConfigs() {
        Set<String> found = new TreeSet<>();
        for (var resource : new ClasspathConfigProvider("configs", ConfigFormatRegistry.defaultRegistry())
                .getConfigResources()) {
            // ConfigResource is a record, so the accessor is source(), not a getter.
            String source = resource.source();
            found.add(source.substring(source.lastIndexOf('/') + 1));
        }
        return found;
    }

    /**
     * The two inert files, asserted structurally rather than by listing their keys twice.
     *
     * <p>What makes each file inert is that it declares <b>no bindable key at all</b>: the merged tree
     * at its prefix carries exactly its unbindable set and nothing else. That is a stronger and more
     * stable claim than "some keys are dropped", and it is the one that matters - a file with one
     * live key is a config; a file with none is a record.
     *
     * <p>Read from the merged tree rather than from the YAML text, because the merge is what the
     * platform sees and the YAML is only one of its inputs.
     */
    @Test
    void theTwoRestoredFrameworkConfigsCarryNothingABeanCanHold() {
        JsonObject tree = mergedTree();
        Map<String, ConfigKey> byPrefix = new TreeMap<>();
        for (ConfigKey key : registeredPrefixes()) {
            byPrefix.put(key.prefix(), key);
        }

        for (Map.Entry<String, Set<String>> entry : UNBINDABLE.entrySet()) {
            String prefix = entry.getKey();
            ConfigKey key = byPrefix.get(prefix);
            assertNotNull(key, prefix + " is not a registered prefix any more, so the two recorded "
                    + "claims that it is inert-because-unregistered need re-reading");

            JsonObject node = nodeAt(tree, prefix);
            assertNotNull(node, prefix + " carries nothing in configs/ any more, so it is inert for a "
                    + "different reason than the one this class documents");
            assertEquals(entry.getValue(), new TreeSet<>(node.keySet()),
                    "The merged tree at " + prefix + " no longer carries exactly the unbindable keys "
                            + "this class pins. If a bindable key appeared the file is partially live "
                            + "and the '100% discarded' claim is no longer true; if a key went away, "
                            + "re-read which of them the class holds.");
        }

        // And the mechanism, once, from the mapper the gate actually uses.
        assertFalse(ConfigResourcesTest.platformConfigMapper()
                        .isEnabled(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES),
                "The config mapper now REJECTS unknown keys. That is the right default, and it turns "
                        + "both inert files into a boot failure - reload() would throw on "
                        + "simulator.chat before it reached simulator.permission. Fix the two files "
                        + "or their registrations first; this assertion firing means the boot failure "
                        + "has already been reasoned away once.");
    }

    /**
     * The sweep's table, asserted rather than asserted-about.
     *
     * <p>Each row names a {@code sprukkit.*} file that {@code tools/migrate-configs} re-prefixed onto
     * a prefix the platform already owns, and the verdict the sweep reached for it. The verdicts are
     * graded, not equal: <b>INERT</b> means a declared key has no property to land in and the file is
     * therefore entirely discarded; <b>UNCLASSIFIABLE</b> means the class cannot be loaded here so no
     * claim is made either way; <b>UNKNOWN</b> means the declared key does have a property but
     * nothing beneath it has ever been bound, because the gate skips the prefix.
     *
     * <p>The count is pinned because the number is the finding. The answer to "how many framework
     * files landed on a platform-owned prefix" is four, and two of the four are inert — so a sweep
     * that found a fifth, or a re-run that found three, changed the answer and this must fail rather
     * than be updated quietly.
     */
    @Test
    void theSweepsFourFrameworkFilesOnPlatformPrefixesAreStillFour() {
        assertEquals(4, FRAMEWORK_FILES_ON_PLATFORM_PREFIXES.size(),
                "The number of sprukkit.* files on a platform-owned prefix changed. Four was the "
                        + "sweep's answer: sprukkit/wada/chat.yml, sprukkit/core/permission.yml, "
                        + "sprukkit/core/realm.yml and sprukkit/wada/board.yml. Re-run the sweep "
                        + "before changing this number.");
        assertEquals(INERT, FRAMEWORK_FILES_ON_PLATFORM_PREFIXES.keySet().stream()
                        .filter(prefix -> FRAMEWORK_FILES_ON_PLATFORM_PREFIXES.get(prefix).startsWith("INERT"))
                        .collect(java.util.stream.Collectors.toSet()),
                "The inert rows and UNBINDABLE disagree. UNBINDABLE is what the walk measures and "
                        + "FRAMEWORK_FILES_ON_PLATFORM_PREFIXES is what it means; if they have "
                        + "drifted apart, one of the two is a lie.");
        assertEquals(new TreeSet<>(UNBINDABLE.keySet()), new TreeSet<>(INERT),
                "UNBINDABLE and INERT have drifted apart. UNBINDABLE is measured by the walk above; "
                        + "INERT is the sweep's summary of it.");
        assertTrue(FRAMEWORK_FILES_ON_PLATFORM_PREFIXES.containsKey("core.realm")
                        && FRAMEWORK_FILES_ON_PLATFORM_PREFIXES.containsKey("simulator.leaderboard"),
                "The two unclassifiable / never-validated rows went missing. Those are what is left "
                        + "for realm, and losing them would turn an open question into a silent one.");
    }

    /**
     * Three shipped files have never been bound by any test in this repository.
     *
     * <p>{@code ConfigResourcesTest} skips four prefixes because their config class needs a
     * server-only artifact, and three of the four carry a shipped file: {@code core.yml},
     * {@code donate.yml} and {@code leaderboard.yml} (with {@code vip.yml} at the child prefix
     * {@code simulator.donate.vip}). A boot failure in any of them would not be caught here, on this
     * host, ever — which is a statement about the environment rather than about the YAML, and is why
     * it is asserted as a pinned set instead of being fixed here.
     *
     * <p>It is asserted because it is the one bucket the sweep could not classify, and a bucket that
     * is not written down is a bucket that gets forgotten. {@code migrate_configs.py --check} does
     * not cover it either: it reads key paths and placeholder names, never a bean.
     */
    @Test
    void threeShippedFilesAreNeverBoundByAnyTestHere() {
        Map<String, String> shippedButNeverBound = Map.of(
                "core.yml", "core.realm",
                "donate.yml", "simulator.donate",
                "leaderboard.yml", "simulator.leaderboard"
        );

        for (Map.Entry<String, String> entry : shippedButNeverBound.entrySet()) {
            assertTrue(NEVER_VALIDATED_BY_THE_GATE.contains(entry.getValue()),
                    entry.getKey() + " is at " + entry.getValue() + ", which this class believes is "
                            + "never validated by the gate. If that set shrank, this file IS now "
                            + "validated and the note about it belongs elsewhere.");
        }
        assertTrue(resource("core.yml").contains("readableName"), "core.yml lost readableName");
        assertTrue(resource("leaderboard.yml").contains("leaderboards"),
                "leaderboard.yml lost its leaderboards list");
        assertTrue(resource("donate.yml").contains("simulator"), "donate.yml lost its root");
    }

    /**
     * The shallowness is bounded, so it cannot become a coverage hole.
     *
     * <p>Two cheap non-vacuity assertions. The walk really does see the tree — it finds both inert
     * files' keys while finding nothing at the other prefixes it inspects. And the merged tree is
     * non-trivial: if the provider stopped loading {@code configs/}, every prefix would fall into
     * {@link #CARRIES_NO_TREE} and {@link #everyRegisteredPrefixBindsItsTopLevelKeys()} would still
     * pass, having compared nothing against nothing.
     */
    @Test
    void theShallowWalkIsNotVacuous() {
        JsonObject tree = mergedTree();
        assertNotNull(tree, "no merged tree: ConfigurationService.loadConfig returned nothing");

        assertTrue(tree.has("simulator"), "the merged tree has no `simulator` root");
        assertTrue(tree.has("core"), "the merged tree has no `core` root, so core.yml is not loaded");

        // The two inert files ARE in the tree. That is the point: present in the tree, absent from
        // every bean. A walk that could not see them would report the same empty map for the right
        // reason, which is the failure this assertion rules out.
        JsonObject chat = nodeAt(tree, "simulator.chat");
        JsonObject permission = nodeAt(tree, "simulator.permission");
        assertNotNull(chat, "simulator.chat is not in the merged tree");
        assertNotNull(permission, "simulator.permission is not in the merged tree");
        assertTrue(chat.has("multi-chat"), "simulator.chat.multi-chat is not in the merged tree");
        assertTrue(permission.has("groupMembers"), "simulator.permission.groupMembers is not in the "
                + "merged tree");

        // And the file the guard is really about: the shipped resource is on the classpath.
        assertTrue(resource("chat.yml").contains("multi-chat"), "configs/chat.yml lost its subtree");
        assertTrue(resource("permission.yml").contains("groupMembers"),
                "configs/permission.yml lost its groupMembers block");
    }

    // ---------------------------------------------------------------- helpers

    /** The merged {@code configs/} tree the platform actually binds, from the real service. */
    private static JsonObject mergedTree() {
        try {
            Method loadConfig = ConfigurationService.class.getDeclaredMethod("loadConfig");
            loadConfig.setAccessible(true);
            return (JsonObject) loadConfig.invoke(serviceFor(registeredPrefixes().size()));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("cannot read the merged config tree", e);
        }
    }

    private static JsonObject nodeAt(JsonObject root, String prefix) {
        JsonObject current = root;
        for (String segment : prefix.split("\\.")) {
            if (current == null) {
                return null;
            }
            JsonElement next = current.get(segment);
            if (next == null || !next.isJsonObject()) {
                return null;
            }
            current = next.getAsJsonObject();
        }
        return current;
    }

    private static boolean hasProperty(Set<String> names, String key) {
        return names.contains(normalise(key));
    }

    /** Jackson's relaxed naming, reduced to what a YAML key can need: dashes and underscores go. */
    private static String normalise(String name) {
        return name.replace("-", "").replace("_", "").toLowerCase();
    }

    /**
     * Every JavaBean property name and declared field name of a config class, normalised.
     *
     * <p>Getters and fields rather than a hand-written list, because the point is to notice a property
     * this class has never heard of. Superclasses included, so an inherited property counts as bound.
     */
    private static Set<String> propertyNames(Class<?> type) {
        Set<String> names = new TreeSet<>();
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getParameterCount() != 0 || Modifier.isStatic(method.getModifiers())) {
                    continue;
                }
                String name = method.getName();
                if (name.startsWith("get") && !name.equals("getClass")) {
                    names.add(normalise(name.substring(3)));
                } else if (name.startsWith("is") && method.getReturnType() != void.class) {
                    names.add(normalise(name.substring(2)));
                }
            }
            for (Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) {
                    names.add(normalise(field.getName()));
                }
            }
        }
        return names;
    }

    @SuppressWarnings("unchecked")
    private static List<ConfigKey> registeredPrefixes() {
        ConfigurationService reference = new ConfigurationService(
                ConfigResourcesTest.platformConfigMapper(), ConfigFormatRegistry.defaultRegistry());
        new BeeSwarmConfigModule(ConfigResourcesTest.platformConfigMapper()) {

            void registerAll(ConfigurationService service) {
                registerConfigs(service);
            }

        }.registerAll(reference);
        try {
            Field configMap = ConfigurationService.class.getDeclaredField("configMap");
            configMap.setAccessible(true);
            return new ArrayList<>(((Map<ConfigKey, ?>) configMap.get(reference)).keySet());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("cannot read the platform's registered config prefixes", e);
        }
    }

    /**
     * A live service carrying every registered prefix and the real classpath provider, so the merged
     * tree is the one the plugin sees rather than one this test assembled.
     */
    private static ConfigurationService serviceFor(int expected) {
        JsonMapper mapper = ConfigResourcesTest.platformConfigMapper();
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        ConfigurationService service = new ConfigurationService(mapper, registry);
        service.registerProvider(new ClasspathConfigProvider("configs", registry));
        service.setProfiles("dev");
        new BeeSwarmConfigModule(mapper) {

            void registerAll(ConfigurationService target) {
                registerConfigs(target);
            }

        }.registerAll(service);
        assertEquals(expected, countRegistered(service),
                "the service did not register the prefixes the reference walk saw");
        return service;
    }

    @SuppressWarnings("unchecked")
    private static int countRegistered(ConfigurationService service) {
        try {
            Field configMap = ConfigurationService.class.getDeclaredField("configMap");
            configMap.setAccessible(true);
            return ((Map<ConfigKey, ?>) configMap.get(service)).size();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("cannot count the registered prefixes", e);
        }
    }

    private static String resource(String name) {
        try (InputStream in = BssConfigPrefixBindingTest.class.getResourceAsStream("/configs/" + name)) {
            assertNotNull(in, "configs/" + name + " is not on the test classpath");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("cannot read configs/" + name, e);
        }
    }
}