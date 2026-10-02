package dev.matswuuu.simulator.beeswarm.donate;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge;
import dev.matswuuu.simulator.donate.DonateProcessor;
import dev.matswuuu.simulator.donate.PurchaseData;
import dev.matswuuu.simulator.player.SimulatorPlayer;

import java.util.Map;
import java.util.Objects;

/**
 * Credits a bought honey pack, immediately. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.donate.listener.PlayerSucceedDonateHoneyEventListener}, whose body
 * was one line:
 *
 * <pre>
 *     if (itemProperties.getCategory() != TransactionCategory.GAME_CURRENCY) return;
 *     playerService.addHoney(gamePlayer, event.getAmount());
 * </pre>
 *
 * <p>on {@code PlayerSucceedDonateEvent}. {@code addAmount} being the purchase <em>count</em> is the
 * shape of the product and not an accident: {@code sprukkit/core/donate.yml} sold
 * {@code honey: {10000: 169, 50000: 299, 250000: 999, 500000: 1789}}, so the count is honey and the
 * price is per ten thousand. {@link BssDonateItems} would have made this a "grant an item named
 * honey", which is not what it is.
 *
 * <h2>Both halves, because the monolith's {@code addHoney} had both</h2>
 *
 * <pre>
 *     public Currency addHoney(User user, double honey) {
 *         user.setHoney(user.getHoney() + honey);
 *         if (honey &gt; 0) {
 *             new UserCompleteTaskEvent(user, QuestRequirement.MAKE_HONEY, honey).callEvent();
 *             addLeaderboardData(user, LeaderboardKey.TOTAL_HONEY, honey);
 *         }
 *         return new Currency(LeaderboardKey.HONEY.name(), honey);
 *     }
 * </pre>
 *
 * <p>The balance is the {@code honey} resource — the port collapsed the two honey stores for
 * exactly the reason this matters, so {@link BeeSwarmPlayer#getHoney()} reads the resource and the
 * shop spends it. The counter and the leaderboard are
 * {@link CollectionProgressBridge#recordHoney(SimulatorPlayer, double)}, which credits
 * {@code honey-earned} and writes {@code TOTAL_HONEY}. Crediting only the balance would hand a player
 * real money that no "make ten honey" quest and no total-honey leaderboard ever sees, which is a
 * divergence from the monolith that nothing would log.
 *
 * <h2>Why the product is named rather than filtered by category</h2>
 *
 * <p>The monolith filtered on {@code TransactionCategory.GAME_CURRENCY}, which would be the better
 * rule — any currency product credits its own currency. It is not available here:
 * {@code ru.cristalix.core:bukkit-api} is a <b>provided</b> dependency, absent from this project's
 * test classpath and forbidden there by a standing constraint, so a class naming
 * {@code TransactionCategory} cannot be loaded by a test and its rule could never be verified. See
 * {@link BssItemDonateProcessor}'s javadoc for the same argument at more length.
 *
 * <p>Naming {@link #HONEY} is also <em>narrower in the right direction</em>: the catalogue's second
 * currency product in the monolith was {@code stardust}, and this rule would have credited
 * {@code honey} for a stardust purchase. {@code stardust} is excluded from the shipped catalogue
 * because {@code simulator.resource} declares no such resource — the stardust wave owns it — and
 * when it arrives it needs its own processor here rather than this one picking it up by accident.
 *
 * <h2>The debit half is not here and does not belong here</h2>
 *
 * <p>Spent honey is a shop purchase ({@code BssShopHandler}) or a quest requirement
 * ({@code ResourceRequirementHandler}); a donate purchase only ever adds. The monolith had the same
 * split — {@code takeHoney} lived in the shop listener, not this one.
 */
public class BssHoneyDonateProcessor implements DonateProcessor<BeeSwarmPlayer, Void> {

    /**
     * {@code "honey"} — the id in {@code configs/donate.yml}, and the name
     * {@code simulator.resource} declares for the same resource. It is
     * {@link BeeSwarmPlayer#HONEY_RESOURCE} and it is also this product's id, and the two are one
     * string by the monolith's own accident rather than by design: its product id and its resource
     * key were both {@code "honey"}. Reusing the constant rather than repeating the literal makes
     * that coincidence load-bearing in one place, and a rename breaks a test instead of a balance.
     */
    public static final String HONEY = BeeSwarmPlayer.HONEY_RESOURCE;

    private final BeeSwarmPlayerService playerService;
    private final CollectionProgressBridge collectionProgress;

    public BssHoneyDonateProcessor(BeeSwarmPlayerService playerService,
                                   CollectionProgressBridge collectionProgress) {
        this.playerService = Objects.requireNonNull(playerService, "playerService");
        this.collectionProgress = Objects.requireNonNull(collectionProgress, "collectionProgress");
    }

    /**
     * The monolith's {@code category == GAME_CURRENCY}, narrowed to the one currency this port has.
     *
     * <p>Pure: {@code DonateService} probes every processor with it before billing and again after.
     */
    @Override
    public boolean supports(BeeSwarmPlayer player, PurchaseData<Void> purchaseData) {
        return HONEY.equals(purchaseData.id());
    }

    /**
     * The balance, then the counter and the leaderboard — the monolith's order, and the order is not
     * cosmetic: {@link CollectionProgressBridge#recordHoney} credits {@code honey-earned} and
     * nothing else, so crediting the balance from here rather than from the bridge is what keeps the
     * two from paying twice.
     *
     * <p>{@code playerService.addItems(player, Map.of(HONEY, count))} rather than
     * {@code player.setHoney(player.getHoney() + count)}: {@code addItems} is the platform's own
     * resource write and it resolves to {@code player.addResource(name, doubleValue)}, which is
     * exactly what {@code setHoney} does once the two honey stores were collapsed — and it is the
     * same call {@code RezonitDonateProcessor} makes for the {@code rezonit} resource, so there is
     * one idiom for "a donate purchase credits a resource" on this platform.
     *
     * <p>{@code Map.of} with an {@code int} value widens to {@code Number}, which is the overload's
     * second type parameter; the amount is an {@code int} because
     * {@code PurchaseData.count()} is one, and 500000 is the largest tier {@code donate.yml} sells.
     */
    @Override
    public void process(BeeSwarmPlayer player, PurchaseData<Void> purchaseData) {
        playerService.addItems(player, Map.of(HONEY, purchaseData.count()));
        collectionProgress.recordHoney(player, purchaseData.count());
    }

}
