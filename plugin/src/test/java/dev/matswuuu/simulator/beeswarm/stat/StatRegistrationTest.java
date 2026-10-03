package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.persistent.StatDocument;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The stat registration guard, and the absence of the class that used to need it.
 *
 * <h2>Why this file exists rather than {@code ProgressiveStatTest}</h2>
 *
 * <p>{@code ProgressiveStat} and {@code ProgressiveStatDefinition} were deleted. They were a
 * {@link Stat} subclass and the {@code StatDefinition} that binds {@code type: progressive} to it,
 * and neither was reachable: {@code Stat.REGISTRY} held no entry for {@code progressive}, and
 * {@code StatDefinitionMixin} hardcodes its own {@code @JsonSubTypes} list of
 * {@code FlatStatDefinition} and {@code PercentStatDefinition} without consulting any registry, so
 * {@code type: progressive} could not have bound from YAML even if it had been registered. A
 * {@code Stat} with no registry entry is worse than absent - {@code StatDocument.from} consults
 * that registry to find a stat class's <em>persisted</em> form and would null-dereference at save
 * time instead of reporting an unknown type.
 *
 * <p>The five tests that file held were four about the curve {@code x / (1 + 1.3x)} and one about
 * registration. The four died with the class, which is the only correct outcome - there is nothing
 * left for them to exercise. The fifth was never about {@code ProgressiveStat} at all: it is a
 * guard over the platform's two registries, and it is preserved here verbatim in its general form,
 * where it covers every registered type rather than the one that was removed.
 */
class StatRegistrationTest {

    /**
     * No stat class may be registered without a persisted form, whatever the class is.
     *
     * <p>{@code Stat.REGISTRY} is not the type-name lookup config binding uses - it is what
     * {@code StatDocument.from(stat)} consults to find a stat class's persisted form, and
     * {@code StatDocument.REGISTRY} holds only {@code flat} and {@code percent}. A type in the
     * first and not the second leaves {@code getConstructor()} running on null, which is a
     * {@code NullPointerException} inside the persistence path where a clear "unknown type"
     * belongs.
     *
     * <p>Kept from {@code ProgressiveStatTest} with its {@code progressive}-specific assertion
     * dropped rather than weakened: that assertion named {@link Stat} {@code progressive} on the
     * grounds that its registration must not land before its document does. With the class gone
     * there is nothing to register, and the loop below covers the whole registry either way - so a
     * future {@code progressive} would be caught by the same assertion that catches any other
     * orphan.
     */
    @Test
    void noStatClassIsRegisteredWithoutAPersistedForm() {
        Set<String> persistable = StatDocument.REGISTRY.getRegistry().keySet();
        for (Map.Entry<String, Class<? extends Stat>> entry : Stat.REGISTRY.getRegistry().entrySet()) {
            assertTrue(persistable.contains(entry.getKey()),
                    "stat type '" + entry.getKey() + "' (" + entry.getValue().getSimpleName()
                            + ") is registered in Stat.REGISTRY with no StatDocument");
        }
    }

    /**
     * The absence itself: neither deleted source file exists, under either module's source root.
     *
     * <p>The point of a removal is that the code cannot come back unnoticed, and a green suite is
     * not that. {@code Stat.REGISTRY} holding no {@code progressive} entry is not a proof either -
     * it was already true before the deletion, so it would keep passing through a full revert.
     * This is the assertion that fails if either file is restored, and it fails on the file rather
     * than on a symptom three layers downstream.
     *
     * <p>Two roots because a test may run from the repository root or from {@code :plugin}; the same
     * arrangement {@code BssBattlePassWiringTest} uses for the same reason.
     */
    @Test
    void theProgressiveStatSourcesAreGone() {
        for (String fileName : new String[]{"ProgressiveStat.java", "ProgressiveStatDefinition.java"}) {
            assertFalse(exists(fileName),
                    fileName + " is back under beeswarm/stat/. ProgressiveStat was deleted because "
                            + "nothing could reach it: Stat.REGISTRY had no entry for `progressive` "
                            + "and StatDefinitionMixin hardcodes @JsonSubTypes without it, so no "
                            + "YAML could ever bind it. If it is being restored deliberately, it "
                            + "needs the registry entry AND a ProgressiveStatDocument in the same "
                            + "commit - and a config that actually declares `type: progressive`, "
                            + "which would otherwise be an unreachable class again.");
        }
    }

    private static boolean exists(String fileName) {
        for (String root : new String[]{"plugin/src/main/java/dev/matswuuu/simulator/beeswarm/",
                "src/main/java/dev/matswuuu/simulator/beeswarm/"}) {
            if (Files.exists(Path.of(root, "stat/", fileName))) {
                return true;
            }
        }
        return false;
    }

}