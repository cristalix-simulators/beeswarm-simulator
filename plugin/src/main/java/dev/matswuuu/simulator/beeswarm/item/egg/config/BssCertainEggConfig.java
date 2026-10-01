package dev.matswuuu.simulator.beeswarm.item.egg.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggDefinition;
import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * The certain eggs: one per bee type, computed rather than declared. This is the monolith's
 * {@code CertainEggConfiguration}, which was an {@code ItemProvider} — a config-time generator whose
 * whole body was
 *
 * <pre>{@code
 * for (var type : beeService.getBeeTypes()) {
 *     var jsonObject = new JsonObject();
 *     var beeName = type.getName();
 *     jsonObject.addProperty("type", "certain-egg");
 *     jsonObject.addProperty("name", CERTAIN_EGG_NAME_PATTERN.formatted(beeName));
 *     jsonObject.addProperty("description", I18n.of(CERTAIN_EGG_DESCRIPTION,
 *             BEE_LOCALIZED_NAME_PATTERN.formatted(beeName)));
 *     jsonObject.addProperty("beeType", beeName);
 *     itemsJson.put(name, Map.entry(jsonObject, CertainEgg.class));
 * }
 * }</pre>
 *
 * <p>There is no {@code ItemProvider} on this platform and no {@code JsonObject} item registry to put
 * things into. What there is, and it fits exactly, is {@link GameObjectConfig}:
 * {@code GameObjectService.registerConfig(ConfigSupplier)} reads {@code getDefinitions()}, and that is
 * an ordinary method this class may compute. So the generator is the same loop with a different
 * return type.
 *
 * <h2>Why it holds a supplier and not a bound config instance</h2>
 *
 * <p>{@code ConfigurationService} rebinds a prefix into a <b>fresh instance</b> on every
 * {@code reload()} — {@code ReloadableConfigSupplier.get()} reads {@code getConfigByKey} every time and
 * {@code bindConfig} runs the mapper again — so a field holding {@code BssBeeTypeConfig} would be
 * pointing at the pre-reload catalogue after {@code /sim reload}, and every certain egg's {@code
 * beeType} would resolve against stale data. Holding the {@link ConfigSupplier} and calling {@code get()}
 * inside {@link #getDefinitions()} makes the derivation read whatever is current, which is also what
 * makes {@code registerConfig}'s own reload hook correct: it calls this method again and re-indexes.
 *
 * <p>The instance itself is stable, so {@link DerivedConfigSupplier} hands the same object to both the
 * "old" and the "new" halves of {@code onReload} — the derivation has no previous state to expose and
 * both halves must see the current catalogue.
 *
 * <h2>What this deliberately does not generate</h2>
 *
 * <p>The one field the monolith set that is not here is the description, an i18n string. The two it
 * set that <em>are</em> here are the name (via {@link BssEggDefinition#certainEggName}) and the
 * {@code beeType}. There is no texture to generate either: the monolith's picture came from the
 * item-name convention, not from a key.
 *
 * <p><b>Thirty-seven entries, not forty.</b> The monolith's {@code I18N} block declares a localized
 * name for forty certain eggs — {@code certain-egg-cobalt}, {@code certain-egg-crimson} and
 * {@code certain-egg-festive} among them — and {@code CertainEggConfiguration} iterated the bee types,
 * so those three were never generated. A generator that emitted forty would be inventing three bees.
 */
public class BssCertainEggConfig implements GameObjectConfig {

    private final ConfigSupplier<BssBeeTypeConfig> beeTypes;

    public BssCertainEggConfig(ConfigSupplier<BssBeeTypeConfig> beeTypes) {
        this.beeTypes = Objects.requireNonNull(beeTypes, "beeTypes");
    }

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        List<BssEggDefinition> generated = new ArrayList<>();
        for (var beeType : this.beeTypes.get().getBeeTypes()) {
            generated.add(BssEggDefinition.certainEgg(beeType));
        }
        return generated;
    }

}