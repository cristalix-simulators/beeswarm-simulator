package dev.matswuuu.simulator.beeswarm.donate;

import dev.matswuuu.simulator.donate.config.DonateConfig;
import dev.matswuuu.simulator.donate.config.DonateProductProperties;
import dev.matswuuu.simulator.visual.display.Display;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The donate catalogue as it binds <b>on this repository's test classpath</b>: a field-for-field
 * mirror of the platform's {@link DonateConfig}, with exactly one difference.
 *
 * <h2>Why a mirror at all</h2>
 *
 * <p>{@code simulator.donate} cannot be bound here, and that is not a bug in this file:
 * {@link DonateProductProperties}'s {@code category} is a
 * {@code ru.cristalix.core.invoice.TransactionCategory}, and {@code ru.cristalix.core:bukkit-api} is
 * a <b>provided</b> dependency — on this project's {@code compileClasspath}, absent from
 * {@code runtimeClasspath}, and absent from the test classpath both because it must be (a standing
 * constraint) and because Gradle's provided scope keeps it off. {@code ConfigResourcesTest} lists
 * {@code simulator.donate} in {@code UNRESOLVABLE_ON_TEST_CLASSPATH} for exactly this reason.
 *
 * <p>So there are two honest options and this is the better one: validate the file at the YAML
 * layer with a second parser, or bind it through the platform's <em>own</em> config machinery with
 * one field relaxed. This is the second. A snakeyaml read would prove the file parses; binding it
 * through {@link dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest#platformConfigMapper()}
 * and the same {@code ClasspathConfigProvider} the production {@code ConfigurationService} uses
 * proves the file is under {@code configs/}, is valid YAML, is a shape the config layer accepts, and
 * has field names that match a real config bean's — which is four more claims than a raw parse.
 *
 * <h2>The one relaxed field, and how it is kept honest</h2>
 *
 * <p>{@code category} is a {@link String} here and the platform's enum there. Nothing else differs:
 * the ids, the prices, {@code humanDescription}, {@code limit}, {@code allowBonuses} and the
 * {@link Display} are the platform's own types, so {@code display: {type: texture, path: …}} binds
 * through the same {@code DisplayMixin} the server's mapper applies.
 *
 * <p>The gap that relaxation leaves is real and is stated rather than papered over: <b>nothing here
 * proves the category strings are members of {@code TransactionCategory}</b>. It is checked by hand
 * against {@code javap} on the resolved {@code bukkit-api} jar, whose constants are {@code PET},
 * {@code BATTLE_PASS}, {@code BOOSTER}, {@code P13N}, {@code SKIN}, {@code SUBSCRIPTION},
 * {@code GAME_CURRENCY}, {@code GAME_ITEM}, {@code DONATE_STATUS}, {@code GAME_CLASS}, {@code LOOT_BOX}
 * and {@code OTHER} — and the seven this catalogue uses are all of the monolith's own, which used the
 * same enum. {@link BssDonateWiringTest#everyCategoryIsAMonolithCategory()} keeps the set to those
 * seven, so an invented eighth cannot slip in behind the relaxation.
 *
 * <h2>And the mirror cannot drift from the bean</h2>
 *
 * <p>{@link BssDonateWiringTest#theMirrorHasExactlyTheBeansFields()} compares the two classes field
 * by field, by name and by type, allowing only the one documented difference. So if simulator-core
 * adds a required field to {@code DonateProductProperties}, that test fails here rather than the
 * server failing at boot — which is the entire value of a mirror over a hand-rolled parser.
 */
public final class DonateCatalogue {

    private double globalDiscount;
    private Set<Product> products;
    private Set<Bundle> bundles;

    /**
     * {@code DonateBundle} — declared so the mirror really is field-for-field, and read because
     * {@code BundleDonateProcessor.supports} is {@code donateConfig.getBundles()} containing the id.
     * An empty {@code bundles} is therefore an assertion that one of simulator-core's eleven
     * processors claims nothing at all, and it is the platform's {@code donate-booster-pack} shape
     * ({@code id} plus a {@code products} map of id to count) rather than this repository's.
     */
    public static final class Bundle {

        private String id;
        private Map<String, Integer> products;

        public String getId() {
            return this.id;
        }

        public Map<String, Integer> getProducts() {
            return this.products;
        }
    }

    /** {@code DonateProductProperties}, with {@code category} relaxed to a {@link String}. */
    public static final class Product {

        private String id;
        private Map<Integer, Integer> price;
        private String category;
        private boolean allowBonuses;
        private String humanDescription;
        private int limit;
        private Display display;

        public String getId() {
            return this.id;
        }

        public Map<Integer, Integer> getPrice() {
            return this.price;
        }

        public String getCategory() {
            return this.category;
        }

        public boolean isAllowBonuses() {
            return this.allowBonuses;
        }

        public String getHumanDescription() {
            return this.humanDescription;
        }

        public int getLimit() {
            return this.limit;
        }

        public Display getDisplay() {
            return this.display;
        }
    }

    public double getGlobalDiscount() {
        return this.globalDiscount;
    }

    public Set<Product> getProducts() {
        return this.products;
    }

    public Set<Bundle> getBundles() {
        return this.bundles;
    }

    /** The products keyed by id, in a deterministic order, so a failure names the product. */
    public Map<String, Product> byId() {
        Map<String, Product> byId = new LinkedHashMap<>();
        for (Product product : this.products) {
            byId.put(product.getId(), product);
        }
        return new TreeMap<>(byId);
    }

    /** The ids, sorted — for set comparisons that must not depend on the YAML's order. */
    public Collection<String> ids() {
        return byId().keySet();
    }
}
