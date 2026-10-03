package dev.matswuuu.simulator.beeswarm.build;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every credential in {@code gradle.properties} is read by the build.
 *
 * <h2>What this is a guard against</h2>
 *
 * <p>{@code GITLAB_REGISTRY_USERNAME} and {@code GITLAB_REGISTRY_TOKEN} were deleted from
 * {@code gradle.properties} because nothing read them. They had been sitting there since the
 * project was set up, pointing at a container registry this project does not push to: the
 * deployables are uploaded over SSH by {@code deployment.gradle}, and the client bundle is built by
 * {@code :mod:bundle}. A credential in a tracked properties file is a thing every reader of the
 * repository has to wonder about, and an answer nobody can give is worse than no answer.
 *
 * <p>The general rule is the second test, and it is the one that matters: <b>a property nothing
 * reads is a defect whatever its value.</b> The two that were removed were not special - they were
 * simply the only two properties in the file that no build script named, and nobody noticed for as
 * long as the file existed. So the assertion is over the whole file rather than over the two names,
 * and adding a fourth unread credential fails this test rather than waiting to be found again.
 *
 * <h2>Why it is a test at all, when a grep would do</h2>
 *
 * <p>Because a grep is run once and a test is run on every build. The evidence that the check works
 * is a mutation: putting {@code GITLAB_REGISTRY_USERNAME} back into {@code gradle.properties}
 * fails {@link #noGitlabRegistryCredentialsAreDeclared()} with the file named, and adding a
 * property no script names fails {@link #everyDeclaredPropertyIsReadByTheBuild()}.
 *
 * <h2>The rule for adding one back</h2>
 *
 * <p>Do not add a property to {@code gradle.properties} in anticipation. Add it in the same commit
 * as the {@code getValue("KEY")} that reads it. That is the whole mechanism: the two deletions above
 * were safe precisely because {@code deployment.gradle}'s {@code getValue} resolves lazily, inside
 * {@code doLast}, so a build configures with none of these set and the values only matter when an
 * upload actually runs.
 */
class GradlePropertiesTest {

    /**
     * The two deleted keys, named so the failure says what came back.
     *
     * <p>A prefix rather than the two exact keys, because the pair is a unit: a partial restoration
     * - a username with no token - is the state that is easiest to miss and hardest to explain.
     */
    private static final Pattern GITLAB_REGISTRY = Pattern.compile("^GITLAB_REGISTRY_.*");

    /**
     * The files that can read a property. {@code settings.gradle.kts} is included because a
     * dependency-resolution or repository block can legitimately name one there, and excluding it
     * would make this test fail on a correct future change.
     */
    private static final List<String> BUILD_SCRIPTS = List.of(
            "build.gradle.kts", "settings.gradle.kts", "deployment.gradle");

    @Test
    void noGitlabRegistryCredentialsAreDeclared() {
        Set<String> declared = declaredKeys();

        List<String> found = new ArrayList<>();
        for (String key : declared) {
            if (GITLAB_REGISTRY.matcher(key).matches()) {
                found.add(key);
            }
        }
        assertTrue(found.isEmpty(),
                "gradle.properties declares " + found + " again. Nothing reads them: the deployables "
                        + "are uploaded over SSH by deployment.gradle's uploadTo{Dev,Test,Prod} and "
                        + "the client bundle is produced by :mod:bundle - neither pushes to a "
                        + "container registry, and there is no docker push or registry credential "
                        + "block in any build script. A tracked credential that nothing reads is a "
                        + "question every reader of this repository has to ask and nobody can "
                        + "answer.\n\nRestore one only in the same commit as the code that reads it.");
    }

    /**
     * The general rule: nothing in {@code gradle.properties} is unread.
     *
     * <p>Over the whole file rather than over a list of expected keys, deliberately. A hand-written
     * list would have to be updated whenever a credential was added, and updating it is exactly the
     * moment at which nobody is reading carefully enough to notice the value is never used. Reading
     * the build scripts instead means the check is derived from the build, so it cannot drift from
     * it.
     *
     * <p>A property counts as read when a build script names it inside a {@code getValue("KEY")}
     * call. That is the only way either {@code getValue} resolves one: the Kotlin one in
     * {@code build.gradle.kts} does {@code providers.gradleProperty(key)}, and the Groovy one in
     * {@code deployment.gradle} does the same. Both are reached only from a literal key, so the
     * literal is what has to appear.
     *
     * <p>Note what this does <b>not</b> claim. The <em>values</em> are aliases -
     * {@code SSH_HOST=BEESWARM_SIMULATOR_HOST} names an environment variable, not a host - and
     * whether that variable is set is not knowable from here. The alias list's length is load-bearing
     * for configuration (see {@code deployment.gradle}'s single-element fallback and the revert in
     * {@code 35afa35a}), and this test deliberately says nothing about it: widening an alias breaks
     * every Gradle invocation, loudly, which is a different failure from a dead property.
     */
    @Test
    void everyDeclaredPropertyIsReadByTheBuild() {
        Set<String> read = keysReadByTheBuild();
        Set<String> declared = declaredKeys();

        assertFalse(declared.isEmpty(),
                "gradle.properties declared no properties at all, so the test found nothing to "
                        + "check - which would make it pass for the wrong reason. Either the file "
                        + "moved or every credential was deleted; both need this test updated.");

        List<String> unread = new ArrayList<>();
        for (String key : declared) {
            if (!read.contains(key)) {
                unread.add(key);
            }
        }
        assertTrue(unread.isEmpty(),
                "gradle.properties declares " + unread + " and no build script reads "
                        + "getValue(\"" + (unread.isEmpty() ? "" : unread.get(0)) + "\"). Every "
                        + "property here is a credential the build will look for, so an unread one "
                        + "is a secret-shaped line that does nothing. Delete it, or add the "
                        + "getValue that reads it in this same commit.");
    }

    /** The keys {@code gradle.properties} declares, in file order. */
    private static Set<String> declaredKeys() {
        String text = readRepoFile("gradle.properties");
        Properties properties = new Properties();
        try {
            properties.load(new java.io.StringReader(text));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot parse gradle.properties", e);
        }
        Set<String> keys = new LinkedHashSet<>(properties.stringPropertyNames());
        assertTrue(keys.size() > 0 || text.isBlank(),
                "gradle.properties parsed to zero keys while holding " + text.length() + " "
                        + "characters - the format changed and this test is now vacuous:\n" + text);
        return keys;
    }

    /** Every key named as a {@code getValue("KEY")} literal in any build script. */
    private static Set<String> keysReadByTheBuild() {
        Pattern getValue = Pattern.compile("getValue\\(\\s*\"([A-Za-z0-9_]+)\"");
        Set<String> read = new LinkedHashSet<>();
        for (String script : BUILD_SCRIPTS) {
            Matcher matcher = getValue.matcher(readRepoFile(script));
            while (matcher.find()) {
                read.add(matcher.group(1));
            }
        }
        assertFalse(read.isEmpty(),
                "no getValue(\"KEY\") literal was found in " + BUILD_SCRIPTS + ", so every property "
                        + "looks unread. The resolution mechanism this test depends on has changed.");
        return read;
    }

    /**
     * Reads a repository file from whichever of the two roots the test was launched in.
     *
     * <p>Gradle's default test working directory is the module's project directory, but a developer
     * running from the repository root - or an IDE - gets the other one. Same arrangement and same
     * reason as {@code BssBattlePassWiringTest.readSource}.
     */
    private static String readRepoFile(String fileName) {
        for (String root : List.of("", "plugin/", "../")) {
            Path path = Path.of(root, fileName);
            if (Files.isRegularFile(path)) {
                try {
                    return Files.readString(path);
                } catch (IOException e) {
                    throw new IllegalStateException("Cannot read " + path, e);
                }
            }
        }
        throw new IllegalStateException("Cannot find " + fileName + " under "
                + Path.of("").toAbsolutePath() + " (also tried plugin/ and ../). This test reads the "
                + "build's own files because no unit test can evaluate a Gradle script.");
    }

}