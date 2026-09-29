/**
 * Shared math, time and formatting utilities, ported verbatim from the
 * monolith's {@code dev.matswuuu.beeswarm.util} package.
 *
 * <h2>Never put a type from this package in a channel payload</h2>
 *
 * <p>These classes are bundled into the client mod: {@code mod/build.gradle.kts}
 * declares {@code implementation(project(":commons"))}, makes the bundle task
 * depend on {@code :commons:jar}, and runs the bundler with
 * {@code obfuscate = true}. The only ProGuard keep rules in that file cover
 * field names and synthetic members; <em>no {@code -keep} rule covers
 * {@code dev.matswuuu.simulator.beeswarm.util}</em>.
 *
 * <p>The consequence is that the client and the server hold these same types
 * with <em>different class and member names</em>. The server's copy comes
 * straight out of {@code commons.jar} through the ShadowJar plugin and is not
 * obfuscated at all. Anything crossing the {@code BssChannel} boundary is
 * decoded on both ends, so a payload that names a class from this package
 * resolves on one side and not the other.
 *
 * <p><strong>Mitigation:</strong> never serialize a type from this package.
 * Convert at the boundary — pass primitives, or a DTO declared alongside the
 * channel message class itself — and rebuild the value on the receiving side.
 * This applies to every payload added from Task 7 onward, not just the ones
 * that look vector-shaped.
 *
 * <p>Changing {@code mod}'s dependency on {@code commons} is deliberately out
 * of scope here; the asymmetry above is recorded, not designed around.
 */
package dev.matswuuu.simulator.beeswarm.util;
