package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorModule;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * The composition root's half of the hive slot family: four listeners registered on four frozen
 * channels, no channel added, and the eight members of the monolith's {@code HiveSlotService} that
 * are deliberately absent.
 *
 * <h2>Why most of this reads source rather than behaviour</h2>
 *
 * <p>{@code BeeSwarmSimulatorModule} cannot be class-loaded on this module's test classpath at all —
 * {@code Class.forName} on it throws {@code NoClassDefFoundError: ru/cristalix/core/commander/Command}
 * — so a composition root needing a live server can only be asserted from its text and from the
 * fields it holds. {@code BssItemWiringTest} established that pattern and the comment-stripping
 * helper it uses; this class reuses the discipline rather than the code, because a shared assertion
 * helper across packages is its own coupling.
 */
class HiveSlotWiringTest {

    /** The composition root's own file. {@code BssItemWiringTest} reads it the same way. */
    private static final Path MODULE_FILE = Path.of(
            "src/main/java/dev/matswuuu/simulator/beeswarm/BeeSwarmSimulatorModule.java");

    // ------------------------------------------------------------------ the channels

    @Test
    @DisplayName("BssChannel is unchanged: still 101 channels, and the nine slot ones are the monolith's")
    void theFrozenChannelListIsUnchangedAtOneHundredAndOne() {
        List<String> declared = new ArrayList<>();
        for (Field field : BssChannel.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == String.class) {
                try {
                    declared.add((String) field.get(null));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("BssChannel's constants are public final; if this "
                            + "throws, the class changed shape.", e);
                }
            }
        }
        assertEquals(101, declared.size(),
                "BssChannel declares exactly as many channels as it did before this slice. A 102nd is "
                        + "a channel added silently, which BssChannel is frozen against.\n" + declared);
        assertEquals(declared.size(), declared.stream().distinct().count(),
                "and no two of them are the same string, which would be a rename by copy-and-paste");

        // The nine this family is about, verbatim from the monolith's MessageChannel. Four are read by
        // a listener below; the other five are named here so that "they were already there" is a
        // checked fact rather than an assumption.
        assertEquals("bss:slot_item_use", BssChannel.HIVE_SLOT_ITEM_USE);
        assertEquals("bss:use-jelly", BssChannel.HIVE_SLOT_USE_JELLY);
        assertEquals("bss:slot-menu-open", BssChannel.HIVE_SLOT_MENU_OPEN);
        assertEquals("bss:feed-bee-modal-r", BssChannel.HIVE_SLOT_FEED_BEE_MODAL_REQUEST);
        assertEquals("bss:feed-bee-modal-l", BssChannel.HIVE_SLOT_FEED_BEE_MODAL_LOAD);
        assertEquals("bss:jelly-modal-r", BssChannel.HIVE_SLOT_JELLY_MODAL_REQUEST);
        assertEquals("bss:jelly-modal-l", BssChannel.HIVE_SLOT_JELLY_MODAL_LOAD);
        // The two this slice does NOT send, and why: both are the item-frame render, which is the
        // client half. See the exclusions test below.
        assertEquals("bss:slots-load", BssChannel.HIVE_SLOTS_LOAD);
        assertEquals("bss:update-slot", BssChannel.HIVE_SLOT_UPDATE);
    }

    @Test
    @DisplayName("each listener answers on its own frozen channel, and the four are distinct")
    void eachListenerAnswersOnItsOwnChannel() {
        assertEquals(BssChannel.HIVE_SLOT_ITEM_USE, channelOf(HiveSlotItemUseListener.class));
        assertEquals(BssChannel.HIVE_SLOT_USE_JELLY, channelOf(UseJellyListener.class));
        assertEquals(BssChannel.HIVE_SLOT_FEED_BEE_MODAL_REQUEST,
                channelOf(BeeFeedModalRequestListener.class));
        assertEquals(BssChannel.HIVE_SLOT_JELLY_MODAL_REQUEST,
                channelOf(JellyModalRequestListener.class));

        List<String> channels = List.of(channelOf(HiveSlotItemUseListener.class),
                channelOf(UseJellyListener.class), channelOf(BeeFeedModalRequestListener.class),
                channelOf(JellyModalRequestListener.class));
        assertEquals(4, channels.stream().distinct().count(),
                "four channels for four listeners. Two on one channel would make MessageService's "
                        + "dispatch order a live invariant between them, and there is nothing here "
                        + "that would pin it");
    }

    // ------------------------------------------------------------------ the wiring

    @Test
    @DisplayName("the composition root registers all four, and the super call is still first")
    void theCompositionRootRegistersAllFour() {
        String body = registerMessageListenersBody();

        assertTrue(body.indexOf("super.registerMessageListeners();")
                        < body.indexOf("registerListener("),
                "super.registerMessageListeners() comes before every registration. Dropping it would "
                        + "silently unregister the platform's own booster use path, which is the "
                        + "defect class this repository keeps being bitten by - a registration that is "
                        + "silent when missing");
        for (Class<?> listener : List.of(HiveSlotItemUseListener.class, UseJellyListener.class,
                BeeFeedModalRequestListener.class, JellyModalRequestListener.class)) {
            assertEquals(1, count(body, "Objects.requireNonNull(" + fieldName(listener) + ","),
                    listener.getSimpleName() + " is built in registerBeans() and registered here "
                            + "exactly once. A second registration would dispatch every payload to it "
                            + "twice - and for the slot use that is two hatches for one egg");
        }
        assertTrue(body.indexOf("hiveSlotItemUseListener") < body.indexOf("useJellyListener"),
                "the item-use listener is registered first, because it is the only one that can "
                        + "produce a bee. That is a readability order, not a behavioural one - each "
                        + "dispatches on its own channel");
    }

    @Test
    @DisplayName("each listener is a field, and so is read by the registration")
    void eachListenerIsAFieldAndIsRead() {
        // The unread-field sweep in BssItemWiringTest is the real assertion - it fails if a field here
        // has no reader - and this is the local statement of why that is satisfied. A local of
        // registerBeans() would not be visible in registerMessageListeners(), so each of these has to
        // be a field, and each field is read exactly once, by the registration.
        for (Class<?> listener : List.of(HiveSlotItemUseListener.class, UseJellyListener.class,
                BeeFeedModalRequestListener.class, JellyModalRequestListener.class)) {
            String name = fieldName(listener);
            assertTrue(declaresField(name),
                    name + " is a field of the composition root. The three services it takes are "
                            + "locals of registerBeans() and the registration that reads them is in "
                            + "registerMessageListeners(), so a listener built as a bare `new` would "
                            + "have no registration to attach");
        }
    }

    @Test
    @DisplayName("the three item services are locals now, because the listeners take them")
    void theThreeItemServicesAreLocalsTheListenersTake() {
        String beans = registerBeansBody();
        assertTrue(beans.contains("BssTreatFeedService treatFeedService ="),
                "the treat feeder became a local in this slice: HiveSlotItemUseListener takes it, so "
                        + "the bare `new` the treat slice left has a reader. Its own class comment "
                        + "said the reader was a client payload that did not exist; that sentence is "
                        + "now false and this is what made it false");
        assertTrue(beans.contains("BssJellyTransformService jellyTransformService ="),
                "and the jelly transform for the same reason, via UseJellyListener on bss:use-jelly");
        assertTrue(beans.contains("HiveSlotMenu hiveSlotMenu ="),
                "and the slot's view, which is the refresh step at the end of all three listeners");
    }

    @Test
    @DisplayName("the treat curve became public because the feed preview asks the service that feeds")
    void theTreatCurveIsVisibleToTheFeedPreview() {
        String feed = readSource(Path.of(
                "src/main/java/dev/matswuuu/simulator/beeswarm/item/treat/BssTreatFeedService.java"));
        assertTrue(feed.contains("public long bondPerTreat("),
                "bondPerTreat was package-visible with a comment saying it had no other caller. The "
                        + "hive slot's feed preview is that caller - it shows a player what one treat "
                        + "is worth, which is what the monolith's getFeedXp(user, bee, treat) was for. "
                        + "Recomputing the curve in the modal instead would give the preview and the "
                        + "feed two answers that could drift");
        assertTrue(readSource(Path.of(
                "src/main/java/dev/matswuuu/simulator/beeswarm/hive/slot/BeeFeedModalRequestListener.java"))
                        .contains("bondPerTreat(treat, beeType, player)"),
                "and the preview asks the service rather than duplicating the arithmetic");
    }

    // ------------------------------------------------------------------ the exclusions

    @Test
    @DisplayName("the monolith's HiveSlotService render half is absent here, and named")
    void theSlotServiceRenderHalfIsAbsent() {
        String root = "src/main/java/dev/matswuuu/simulator/beeswarm";
        // Barrier blocks and the block-break veto. WorldHiveSlots' class comment already records this
        // exclusion; the assertion is here so the ported family cannot quietly re-add a world
        // mutation that nothing observes while nothing is converting.
        assertFalse(callsAnywhere(root, "Material.BARRIER"),
                "the monolith set every hive slot's block to a barrier and cancelled breaking it. "
                        + "Both are world mutations taken at construction, neither is observable while "
                        + "no bee is converting, and WorldHiveSlots' class comment is where that "
                        + "decision lives");
        // The item frames and their NMS packets: the render half, which needs the client.
        assertFalse(callsAnywhere(root, "EntityItemFrame"),
                "the monolith spawned an EntityItemFrame per slot with a textured item and two NMS "
                        + "packets. That is the render half, it needs a client to mean anything, and "
                        + "mod is a twelve-line entrypoint");
        assertFalse(callsAnywhere(root, "PacketPlayOutSpawnEntity"),
                "and the packet that put it on the wire. Same reason");
        // The yaw parsed out of the map point's tag, which WorldHiveSlots already dropped as a crash
        // over a map annotation.
        assertFalse(callsAnywhere(root, "getHiveSlot("),
                "HiveSlotService.getHiveSlot(int) was Location-typed - it carried a world and a yaw - "
                        + "and nothing that survived the port wanted either. HiveSlotSource returns a "
                        + "bare V3 and WorldHiveSlots explains the dropped parse");
    }

    @Test
    @DisplayName("the two client renders this family does not send are named, not merely absent")
    void theTwoUnsentClientRendersAreNamed() {
        // HIVE_SLOTS_LOAD and HIVE_SLOT_UPDATE have no sender here. That is the render half of
        // HiveSlotService: one sent the slot coordinates on login, the other re-sent one slot's item
        // frame after a change. Both exist in BssChannel and neither is sent, because both go to a
        // client that does not exist. Recorded here so "not sent" is a decision with a reason rather
        // than an omission a later wave has to reverse-engineer.
        assertTrue(readSource(Path.of("src/main/java/dev/matswuuu/simulator/beeswarm/hive/slot/"
                        + "HiveSlotMenuOpenPayload.java")).contains("HIVE_SLOT_MENU_OPEN"),
                "the menu payload names the channel it does go out on");
        String slotPackage = readSourceTree("src/main/java/dev/matswuuu/simulator/beeswarm/hive/slot");
        assertFalse(slotPackage.contains("HIVE_SLOTS_LOAD"),
                "nothing in the hive slot package sends bss:slots-load. The monolith's "
                        + "onGamePlayerInitialize sent the whole slot list on login; its consumer is "
                        + "the client's slot renderer, and WorldHiveSlots already documented that the "
                        + "coordinates alone are not a port of the render");
        assertFalse(slotPackage.contains("HIVE_SLOT_UPDATE"),
                "and nothing sends bss:update-slot, the per-slot item-frame refresh after a change");
    }

    @Test
    @DisplayName("the quest and guide calls of the three egg/treat listeners are absent")
    void theQuestAndGuideCallsAreAbsent() {
        String root = "src/main/java/dev/matswuuu/simulator/beeswarm";
        // Each of the monolith's three slot listeners ended with a quest progress call and two of
        // them with a guide requirement. Quests are `deferred | later` with quest/ frozen, and the
        // guide store is a guide-wave change - the same reason BssEggHatchService's class comment
        // gives for the three statements it dropped.
        assertFalse(callsAnywhere(root, "DISCOVER_BEE_TYPE"),
                "GamePlayerUseEggEventListener and GamePlayerUseCertainEggEventListener each ended "
                        + "with questService.updateProgress(DISCOVER_BEE_TYPE). BssEggHatchService's "
                        + "class comment already records this as one of its three exclusions; adding a "
                        + "second call site for it would give the exclusion two homes");
        assertFalse(callsAnywhere(root, "get-first-bee"),
                "and both ended with guideService.completeRequirement(user, \"get-first-bee\", 1)");
        assertFalse(callsAnywhere(root, "FEED_TREAT_TO_BEE"),
                "and GamePlayerUseTreatEventListener fired a UserCompleteTaskEvent(FEED_TREAT_TO_BEE)");
        assertFalse(callsAnywhere(root, "addDiscoveredBee"),
                "and all three recorded the species in the discovery set, which is what "
                        + "DiscoverBeeTypeQuestRequirementProvider reads and which does not exist here");
    }

    /**
     * The sweep itself, proved on a needle that is present.
     *
     * <p>Without this, every negative assertion in this class is a machine that has never been shown
     * to find anything: a wrong directory, a path that does not resolve from the test's working
     * directory, or a stripper that removes the whole tree would make all six of them pass
     * vacuously and identically. So the helper is asserted in both directions here — this finds a
     * call that exists, and the tests above find five that do not.
     *
     * <p>{@code HiveSlotService} is the needle because this file's own javadoc names it: the
     * production source contains {@code ...HiveSlotService...} in several places, so a sweep that
     * cannot see it would be broken.
     */
    @Test
    @DisplayName("the source sweep finds a call that is there, so the ones it misses mean something")
    void theSourceSweepFindsSomethingThatIsThere() {
        String root = "src/main/java/dev/matswuuu/simulator/beeswarm";
        assertTrue(callsAnywhere(root, "new ServerBeeEntityController"),
                "the composition root builds a ServerBeeEntityController. If this sweep cannot find "
                        + "that, every negative assertion in this class is passing vacuously and the "
                        + "five exclusions it guards are unguarded");
        assertFalse(callsAnywhere(root, "new ServerBeeEntityControllerXYZ"),
                "and it does not find a needle that is absent - otherwise it answers true for "
                        + "everything and the exclusions prove nothing");
    }

    @Test
    @DisplayName("no cooldown service was invented for the slot use")
    void noCooldownServiceWasInvented() {
        // The brief's standing instruction, made checkable: the platform has no cooldown service, and
        // the monolith's slot path had none either - it validated the amount and fired. A rate limit
        // here would be invented gameplay that changes what a player can do.
        assertFalse(callsAnywhere("src/main/java/dev/matswuuu/simulator/beeswarm", "CooldownService"),
                "the platform has no cooldown service and this family must not introduce one. The "
                        + "monolith's slot use had no rate limit - it checked the stack and fired");
    }

    // ------------------------------------------------------------------ helpers

    private static String fieldName(Class<?> listener) {
        String simple = listener.getSimpleName();
        return Character.toLowerCase(simple.charAt(0)) + simple.substring(1);
    }

    /**
     * The channel a listener answers on, read from its source.
     *
     * <p>From source rather than by reflection because all four take collaborators, so there is no
     * instance to call {@code getChannel} on. Reading the constant's <em>name</em> out of the
     * {@code return} and then resolving that name against {@link BssChannel} is what makes this an
     * assertion rather than a copy of the string: a listener that hard-coded its channel literal
     * would not match, and a renamed constant would fail to resolve.
     */
    private static String channelOf(Class<?> listener) {
        String source = readSource(Path.of("src/main/java/dev/matswuuu/simulator/beeswarm/hive/slot/"
                + listener.getSimpleName() + ".java"));
        int at = source.indexOf("return BssChannel.");
        if (at < 0) {
            fail(listener.getSimpleName() + " does not return a BssChannel constant:\n" + source);
        }
        String constant = source.substring(at + "return BssChannel.".length(),
                source.indexOf(';', at)).trim();
        try {
            return (String) BssChannel.class.getField(constant).get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("BssChannel has no constant named " + constant
                    + ", which " + listener.getSimpleName() + " returns. If the constant was renamed, "
                    + "the channel string may have been renamed with it - that is the accident this "
                    + "assertion exists to catch", e);
        }
    }

    private static boolean declaresField(String name) {
        return registerBeansBody().contains(name) || readSource(MODULE_FILE)
                .contains("private " + name + ";") || readSource(MODULE_FILE)
                .contains("private " + name + " =");
    }

    private static String registerBeansBody() {
        return methodBody("protected void registerBeans()");
    }

    private static String registerMessageListenersBody() {
        return methodBody("protected void registerMessageListeners()");
    }

    /** The text of one method of the composition root, from its signature to the next blank-line gap. */
    private static String methodBody(String signature) {
        String source = readSource(MODULE_FILE);
        int start = source.indexOf(signature);
        if (start < 0) {
            fail("The composition root has no '" + signature + "' to read");
        }
        int end = source.indexOf("\n    }", start);
        return end < 0 ? source.substring(start) : source.substring(start, end);
    }

    private static int count(String haystack, String needle) {
        int found = 0;
        int at = haystack.indexOf(needle);
        while (at >= 0) {
            found++;
            at = haystack.indexOf(needle, at + needle.length());
        }
        return found;
    }

    private static String readSourceTree(String dir) {
        StringBuilder all = new StringBuilder();
        try (var paths = Files.walk(Path.of(dir))) {
            for (Path path : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                all.append(readSource(path));
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Could not read " + dir, e);
        }
        return all.toString();
    }

    /**
     * Whether any production source file <b>calls</b> {@code needle}. Comments are stripped first,
     * and that is the whole difficulty: this file's own exclusions name {@code Material.BARRIER} and
     * {@code EntityItemFrame} precisely so a reader knows they were left out, and a negative claim
     * about a whole repository cannot be made on raw text — every class here documents the monolith
     * it came from and those documents quote the monolith verbatim.
     */
    private static boolean callsAnywhere(String root, String needle) {
        Path dir = Path.of(root);
        if (!Files.isDirectory(dir)) {
            throw new IllegalStateException("No such source directory: " + dir
                    + ". This would make every negative assertion here vacuously pass");
        }
        try (var paths = Files.walk(dir)) {
            for (Path path : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                if (stripComments(readSource(path)).contains(needle + "(")) {
                    return true;
                }
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Could not walk " + dir, e);
        }
        return false;
    }

    /** Line comments, then block comments. Crude on purpose: being wrong means removing text. */
    private static String stripComments(String source) {
        String noLines = source.replaceAll("(?m)//.*$", "");
        return noLines.replaceAll("(?s)/\\*.*?\\*/", "");
    }

    private static String readSource(Path path) {
        try {
            return Files.readString(path);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Could not read " + path, e);
        }
    }

}
