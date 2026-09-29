package dev.matswuuu.simulator.beeswarm.config;

import dev.matswuuu.config.ConfigKey;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.bukkit.itemstack.ItemStackDeserializer;
import dev.matswuuu.config.bukkit.vector.VectorDeserializer;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.json.StringArrayToStringDeserializer;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.config.wada.color.ColorDeserializer;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectMixin;
import dev.matswuuu.simulator.game.booster.config.BoosterItemDefinition;
import dev.matswuuu.simulator.game.booster.config.BoosterItemDefinitionMixin;
import dev.matswuuu.simulator.jackson.BackingFieldSerializerModifier;
import dev.matswuuu.simulator.lootbox.LootBoxOptionMixin;
import dev.matswuuu.simulator.lootbox.option.LootBoxOption;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatMixin;
import dev.matswuuu.simulator.stat.StatRangeMixin;
import dev.matswuuu.simulator.stat.config.StatDefinition;
import dev.matswuuu.simulator.stat.config.StatDefinitionMixin;
import dev.matswuuu.simulator.stat.range.StatRange;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.VisualObjectDataMixin;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.DisplayMixin;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.world.WorldEntity;
import dev.matswuuu.simulator.world.WorldEntityMixin;
import dev.matswuuu.wada.menu.donate.data.DonateCategoryData;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.NamedType;
import tools.jackson.databind.module.SimpleModule;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigResourcesTest {

    private static final String CONFIGS_ROOT = "configs/";

    /**
     * Prefixes whose config class cannot be instantiated on the {@code :plugin} test classpath
     * because the class itself references a type from a server-only artifact. These are
     * environment limits, not config defects: {@code ru.cristalix.core:bukkit-api} may not go on
     * the test runtime classpath (it bundles a pre-2.12 {@code com.fasterxml.jackson.annotation} and
     * breaks every Jackson test with {@code NoSuchFieldError}), and the Mongo driver is not a
     * dependency of this project at all. Task 4's boot smoke test covers them.
     */
    private static final Set<String> UNRESOLVABLE_ON_TEST_CLASSPATH = Set.of(
            "core.realm",                 // RealmConfig.lobbyFallback -> ru.cristalix.core.realm.RealmId
            "simulator.database.mongo",   // MongoConfig.getClientSettings -> com.mongodb.*
            "simulator.donate",           // DonateProductProperties.category -> ru.cristalix.core.invoice.TransactionCategory
            "simulator.leaderboard"       // LeaderboardDefinition.statisticPeriod -> ru.cristalix.core.statistic.StatisticPeriod
    );

    /**
     * Prefixes the shipped YAML is known not to satisfy yet, for a reason that is not a YAML
     * problem. {@code simulator.event} is the only one: {@code EventProperties} is abstract and
     * carries {@code @JsonTypeInfo(property = "type")} with an empty {@code @JsonSubTypes}, so the
     * platform delegates event subtypes to each game. {@code AlienSimulatorPlugin} registers four of
     * them on its ObjectMapper; Beeswarm has no events, so no subtype is registered and every
     * entry in {@code simulator.event.events} fails to bind with
     * {@code InvalidTypeIdException: Could not resolve type id '...' as a subtype of EventProperties:
     * known type ids = []}. Empty events would satisfy @NotEmpty's shape but not its contract, so
     * no YAML can fix this - it needs a platform change (drop @NotEmpty) or a Java subtype.
     * Task 4's boot smoke test will fail here until one lands.
     */
    private static final Set<String> KNOWN_GAP = Set.of("simulator.event");

    private static Set<String> resources() {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        return new ClasspathConfigProvider("configs", registry)
                .getConfigResources()
                .stream()
                // ConfigResource is a record, so the accessor is source(), not a getter.
                .map(resource -> relativeToConfigsRoot(resource.source()))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    private static String relativeToConfigsRoot(String source) {
        return source.startsWith(CONFIGS_ROOT) ? source.substring(CONFIGS_ROOT.length()) : source;
    }

    @Test
    void providerDiscoversEveryConfigFileFromTheClasspath() {
        Set<String> found = resources();
        assertTrue(found.contains("core.yml"), "core.yml not discovered: " + found);
        assertTrue(found.contains("simulator.yml"), "simulator.yml not discovered: " + found);
    }

    @Test
    void everyShippedFileIsUnderTheConfigsRoot() {
        for (String path : resources()) {
            assertFalse(path.startsWith("/"), "absolute resource path: " + path);
        }
    }

    /**
     * The Wave 0 boot gate. {@code BaseConfigModule.init()} ends in {@code reload()}, which throws
     * on the first registered prefix whose bound instance violates its bean constraints, so a
     * missing or malformed entry anywhere under {@code configs/} stops the server from booting.
     * This runs the real {@code ConfigurationService} over the real classpath resources against the
     * platform's own config classes, one prefix at a time so a failure names the prefix that broke.
     */
    @Test
    void everyRegisteredConfigPrefixValidates() {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        JsonMapper mapper = platformConfigMapper();

        Set<String> unresolvable = new TreeSet<>();
        Set<String> broken = new TreeSet<>();
        Map<String, String> causes = new LinkedHashMap<>();

        for (ConfigKey key : registeredPrefixes(mapper, registry)) {
            ConfigurationService service = new ConfigurationService(mapper, registry);
            service.registerProvider(new ClasspathConfigProvider("configs", registry));
            // BaseConfigModule.init() takes the profile from the PROFILE env var; the test sets it
            // directly so the JVM the tests run in does not have to be launched with it.
            service.setProfiles("dev");
            service.registerConfig(key.configClass(), key.prefix());
            try {
                service.reload();
            } catch (RuntimeException e) {
                if (isUnresolvableType(e)) {
                    unresolvable.add(key.prefix());
                } else {
                    broken.add(key.prefix());
                }
                causes.put(key.prefix(), describe(e));
            }
        }

        assertEquals(new TreeSet<>(UNRESOLVABLE_ON_TEST_CLASSPATH), unresolvable,
                "Prefixes skipped because their config class needs a server-only artifact the\n"
                        + "test classpath does not have. If this set grew, a config class started\n"
                        + "depending on something the test classpath cannot see - check that it is\n"
                        + "not a config mistake. If it shrank, the cause changed and the exclusion\n"
                        + "is now hiding a regression: " + causes);
        assertEquals(new TreeSet<>(KNOWN_GAP), broken,
                "A shipped config file does not satisfy its config class. reload() throws on the\n"
                        + "first such prefix, so the server cannot boot. Fix the YAML - or, if the\n"
                        + "gap is a platform defect like simulator.event, update KNOWN_GAP and say\n"
                        + "why: " + causes);
    }

    /** The {@code (config class, prefix)} pairs {@code BaseConfigModule.init()} registers. */
    @SuppressWarnings("unchecked")
    private static List<ConfigKey> registeredPrefixes(JsonMapper mapper, ConfigFormatRegistry registry) {
        ConfigurationService reference = new ConfigurationService(mapper, registry);
        new BeeSwarmConfigModule(mapper) {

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
     * A mirror of the platform's {@code ObjectMapperModule}, minus the three
     * {@code ru.cristalix.core}-bound (de)serializers it registers - {@code ItemStackSerializer},
     * {@code ItemStackJsonSerializer} and {@code RealmIdDeserializer} - which cannot load without
     * {@code ru.cristalix.core:bukkit-api}. Everything that shapes how a config file is parsed
     * (the polymorphic mixins, the ItemStack/Color/Vector/BigNumber deserializers) is identical, so
     * a config that binds here binds on the server.
     */
    private static JsonMapper platformConfigMapper() {
        SimpleModule module = new SimpleModule();
        module.setSerializerModifier(new BackingFieldSerializerModifier());
        module.addDeserializer(String.class, new StringArrayToStringDeserializer());
        module.addDeserializer(BigNumber.class, new dev.matswuuu.simulator.jackson.BidNumberDeserializer());
        module.addDeserializer(ItemStack.class, new ItemStackDeserializer());
        module.addDeserializer(gg.cristalix.wada.color.Color.class, new ColorDeserializer());
        module.addDeserializer(Vector.class, new VectorDeserializer());

        return JsonMapper.builder()
                .addModule(module)
                .addMixIn(Display.class, DisplayMixin.class)
                .addMixIn(GameObject.class, GameObjectMixin.class)
                .addMixIn(BoosterItemDefinition.class, BoosterItemDefinitionMixin.class)
                .addMixIn(Stat.class, StatMixin.class)
                .addMixIn(StatRange.class, StatRangeMixin.class)
                .addMixIn(StatDefinition.class, StatDefinitionMixin.class)
                .addMixIn(LootBoxOption.class, LootBoxOptionMixin.class)
                .addMixIn(VisualObjectData.class, VisualObjectDataMixin.class)
                .addMixIn(WorldEntity.class, WorldEntityMixin.class)
                .addMixIn(dev.matswuuu.wada.visual.display.Display.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.DisplayMixin.class)
                .addMixIn(ItemAmount.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.ItemAmountMixin.class)
                .addMixIn(ItemPrice.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.ItemPriceMixin.class)
                .addMixIn(DonateItemData.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.DonateItemDataMixin.class)
                .addMixIn(DonateCategoryData.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.DonateCategoryDataMixin.class)
                .addMixIn(DonateSettings.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.DonateSettingsMixin.class)
                .registerSubtypes(new NamedType(BukkitItemDisplay.class, BukkitItemDisplay.TYPE))
                .build();
    }

    private static boolean isUnresolvableType(Throwable throwable) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (current instanceof NoClassDefFoundError || current instanceof ClassNotFoundException) {
                return true;
            }
            if (current.getCause() == current) {
                break;
            }
        }
        return false;
    }

    private static String describe(Throwable throwable) {
        List<String> messages = new ArrayList<>();
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            String message = current.getMessage();
            messages.add(current.getClass().getSimpleName() + (message == null ? "" : ": " + message.strip()));
            if (current.getCause() == current) {
                break;
            }
        }
        return String.join(" -> ", new LinkedHashSet<>(messages));
    }

}
