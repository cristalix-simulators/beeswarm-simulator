package dev.matswuuu.simulator.beeswarm.chat;

import dev.matswuuu.config.ConfigKey;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.DeserializationFeature;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The {@code chat} family measured rather than ported: <b>eight monolith files, six of them already
 * on the platform and live, and the remaining pair blocked on a client this build does not
 * have.</b>
 *
 * <p>This class exists for the one claim the repository gets wrong in four places — in
 * {@code tools/migrate-configs/migrate_configs.py} (three times) and in
 * {@code configs/README.md} (once) it is stated that {@code simulator.chat} "is not a registered
 * prefix at all: nothing in {@code ConfigModule} or {@code BaseConfigModule} binds it". It <b>is</b>
 * registered. {@code dev.matswuuu.simulator.config.ConfigModule.registerConfigs} ends with
 *
 * <pre>{@code registerConfig(dev.matswuuu.simulator.chat.config.ChatConfig.class, "simulator.chat")}</pre>
 *
 * <p>and {@code ConfigResourcesTest} walks precisely those registrations, so the prefix is in the
 * gate it passes today. The distinction is not pedantic, because it inverts the risk: an
 * <em>unregistered</em> prefix is inert and visible to a reviewer, while a prefix that is bound to
 * <em>a class that cannot hold its contents</em> is silently discarded and looks healthy. That is
 * the state {@code configs/chat.yml} is in, and these assertions are what hold it there honestly
 * rather than by accident.
 *
 * <p><b>Nothing here asserts that the inertness is correct.</b> It asserts what is true, so that the
 * next reader is not sent looking for a registration that already exists, and so that a future
 * re-prefix or a platform change to {@code FAIL_ON_UNKNOWN_PROPERTIES} fails a build instead of a
 * boot. The remediation is a separate ruling and belongs to it.
 */
class BssChatFamilyTest {

    /**
     * The monolith's per-realm chat id, {@code d5813b28-4d3b-11ed-843e-9abfc2f17b80}.
     *
     * <p>Pinned here because it was <b>deliberately dropped once and restored by owner order</b>, and
     * because the guard that should have caught a second removal does not: the {@code chat} rule is
     * {@code migrated}, and {@code check_superseded} only fires on {@code status == "dropped"}. A
     * mistyped value is therefore invisible to {@code migrate_configs.py --check}, which was measured
     * and exits 0. This assertion is the only thing in the repository that notices.
     */
    private static final String REALM_CHAT_ID = "d5813b28-4d3b-11ed-843e-9abfc2f17b80";

    /**
     * {@code simulator.chat} is a registered prefix, bound to the platform's own
     * {@code ChatConfig} — the opposite of what the migration tool's comment records.
     *
     * <p>Walked the same way {@code ConfigResourcesTest.registeredPrefixes} walks it, through the real
     * {@link BeeSwarmConfigModule}, because a hand-written key would be a claim rather than a
     * measurement. The assertion is on the <em>pair</em>: a future slice that registers a
     * {@code MultiChatConfiguration} at the same prefix adds a second {@code ConfigKey} rather than
     * replacing this one, and that is worth being forced to notice.
     */
    @Test
    void simulatorChatIsRegisteredAndItIsThePlatformsOwnChatConfig() {
        ConfigKey chat = registeredPrefixes().stream()
                .filter(key -> key.prefix().equals("simulator.chat"))
                .findFirst()
                .orElse(null);

        assertNotNull(chat,
                "simulator.chat is NOT a registered prefix, so configs/chat.yml is inert config "
                        + "nothing binds. Three comments in tools/migrate-configs/migrate_configs.py "
                        + "and one row in configs/README.md say exactly that, and they are wrong: "
                        + "ConfigModule.registerConfigs ends with registerConfig(ChatConfig.class, "
                        + "\"simulator.chat\"). If this ever becomes true, those four places are "
                        + "right again and this assertion needs deleting rather than loosening.");
        assertEquals(dev.matswuuu.simulator.chat.config.ChatConfig.class, chat.configClass(),
                "simulator.chat is registered, but to a class other than the platform's ChatConfig. "
                        + "Whichever class owns this prefix now, the four recorded claims above are "
                        + "still wrong about it being unregistered, so re-read them.");
    }

    /**
     * The platform's {@code ChatConfig} has no property that could hold {@code multi-chat}, so the
     * subtree cannot bind however it is written.
     *
     * <p>Its four properties are {@code joinMessage}, {@code scheduledMessages},
     * {@code randomMessages} and {@code randomMessageInterval} — a scheduled-and-random
     * announcement config, which is a different feature from a chat <em>routing</em> table. This is
     * asserted structurally, by property name, because it is the reason the file is discarded and
     * because it is invisible from the YAML: a reader of {@code chat.yml} sees a plausible file.
     */
    @Test
    void thePlatformsChatConfigCannotHoldTheMultiChatSubtree() {
        Set<String> properties = beanProperties(dev.matswuuu.simulator.chat.config.ChatConfig.class);

        assertAll(
                () -> assertTrue(properties.contains("joinMessage")
                                && properties.contains("scheduledMessages")
                                && properties.contains("randomMessages")
                                && properties.contains("randomMessageInterval"),
                        "ChatConfig's four properties changed, so re-read whether one of them now "
                                + "holds what configs/chat.yml declares. Current: " + properties),
                () -> assertFalse(properties.contains("multiChat")
                                || properties.contains("multi-chat"),
                        "ChatConfig has gained a multi-chat property, which means configs/chat.yml's "
                                + "subtree is no longer silently discarded. The inertness this slice "
                                + "measured is gone — port the routing table to it instead of "
                                + "re-registering the prefix."));
    }

    /**
     * The mechanism, and the only reason the discarded subtree does not fail the build:
     * {@code FAIL_ON_UNKNOWN_PROPERTIES} is <b>off</b> on the config mapper.
     *
     * <p>This is the load-bearing assertion of the class. With it off, {@code bindConfig}'s
     * {@code readerForUpdating} drops every key of {@code multi-chat} and binds an all-default
     * {@code ChatConfig}, so {@code ConfigResourcesTest} cannot see the subtree at all — which was
     * measured: rewriting the file to {@code enabled: [1, 2, 3]} and {@code global: "not a list"},
     * a subtree no reasonable class could bind, still passes the gate. With it <b>on</b>, the same
     * file breaks boot, which is the {@code quest.yml} failure mode.
     */
    @Test
    void unknownConfigKeysAreDroppedRatherThanRejected() {
        boolean failOnUnknown = ConfigResourcesTest.platformConfigMapper()
                .isEnabled(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        assertFalse(failOnUnknown,
                "The config mapper now REJECTS unknown keys. That is the right default and it "
                        + "breaks boot on configs/chat.yml, whose whole subtree is unknown to the "
                        + "ChatConfig it binds to. Fix the file or the registration first — this "
                        + "test firing means the boot failure has already been reasoned away once.");
    }

    /**
     * The shipped file still carries the realm chat id, verbatim.
     *
     * <p>Read from the file's own text rather than from a bound bean, because there is no bean to
     * read it from — that is the finding. A test that bound {@code chat.yml} would have to invent
     * the class it binds to, and inventing it here is the mistake this slice exists to document.
     */
    @Test
    void theShippedFileStillCarriesTheRestoredRealmChatId() {
        String yaml = resource();

        assertAll(
                () -> assertTrue(yaml.contains("simulator:"), "chat.yml no longer nests under "
                        + "`simulator`, which is the tree root `ConfigurationService.loadConfig` "
                        + "merges into. Every other file in configs/ has the same root."),
                () -> assertTrue(yaml.contains("multi-chat"),
                        "chat.yml no longer declares `multi-chat`. If the routing table was "
                                + "deliberately retired, delete this class with it — do not leave it "
                                + "asserting a file that is no longer here."),
                () -> assertTrue(yaml.contains(REALM_CHAT_ID),
                        "The per-realm chat id is gone from configs/chat.yml. It was dropped once "
                                + "and RESTORED BY OWNER ORDER, and migrate_configs.py --check will "
                                + "not notice: the chat rule is `migrated` and check_superseded only "
                                + "fires on `dropped`, which was measured with a deliberately "
                                + "mistyped id exiting 0. Put it back rather than reading past this."));
    }

    /** The {@code (class, prefix)} pairs {@code BaseConfigModule.init()} registers, walked for real. */
    @SuppressWarnings("unchecked")
    private static List<ConfigKey> registeredPrefixes() {
        ConfigurationService reference = new ConfigurationService(
                ConfigResourcesTest.platformConfigMapper(),
                ConfigFormatRegistry.defaultRegistry());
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
            throw new IllegalStateException("Cannot read the platform's registered config prefixes", e);
        }
    }

    /**
     * The JavaBean property names of a config class.
     *
     * <p>Read reflectively rather than by calling the four getters, because the point is to notice a
     * property this test has never heard of — a getter call would have to be written down first.
     */
    private static Set<String> beanProperties(Class<?> type) {
        Set<String> properties = new TreeSet<>();
        for (Method method : type.getMethods()) {
            if (method.getParameterCount() != 0 || method.getDeclaringClass() == Object.class) {
                continue;
            }
            String name = method.getName();
            if (name.startsWith("get") && !name.equals("getClass")) {
                properties.add(decapitalise(name.substring(3)));
            } else if (name.startsWith("is")) {
                properties.add(decapitalise(name.substring(2)));
            }
        }
        return properties;
    }

    private static String decapitalise(String name) {
        return name.isEmpty() ? name : Character.toLowerCase(name.charAt(0)) + name.substring(1);
    }

    private static String resource() {
        try (InputStream in = BssChatFamilyTest.class.getResourceAsStream("/configs/chat.yml")) {
            assertNotNull(in, "configs/chat.yml is not on the test classpath");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("cannot read configs/chat.yml", e);
        }
    }
}