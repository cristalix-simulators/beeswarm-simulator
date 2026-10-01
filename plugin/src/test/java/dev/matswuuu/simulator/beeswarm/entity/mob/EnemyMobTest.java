package dev.matswuuu.simulator.beeswarm.entity.mob;

import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.BssEnemyMobDefinition;
import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.EnemyMob;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The level-to-health curve, the seconds-to-milliseconds conversion and the death clock — the three
 * pieces of arithmetic in {@link EnemyMob} that are not field copies.
 *
 * <p>Every expectation here is a literal rather than a formula derived from
 * {@link EnemyMob#LEVEL_SCALE}, because a test that re-derives its own answer out of the constant it
 * is testing keeps passing when the constant is wrong. That is not hypothetical: an earlier draft of
 * {@link #healthIsTheTruncatedLevelScaledValue()} computed {@code 1800 * 12 * 0.6} and got
 * {@code 12960}, where the monolith's {@code (int)(1800 * (12 * 0.6))} is {@code 12959}.
 */
class EnemyMobTest {

    /**
     * A definition built in code rather than bound, so each test states the inputs the curve reads
     * and nothing else.
     *
     * <p>{@code maxHealth} is a {@link Long} for the reason {@link BssEnemyMobDefinition} says it is,
     * and {@code level} is an {@link Integer} so an absent key is distinguishable from a zero.
     */
    private static BssEnemyMobDefinition definition(String name, int level, long maxHealth) {
        BssEnemyMobDefinition definition = new BssEnemyMobDefinition();
        definition.setName(name);
        definition.setLevel(level);
        definition.setMaxHealth(maxHealth);
        definition.setDamage(10);
        definition.setRespawnCooldown(600);
        return definition;
    }

    private static EnemyMob mobWithCooldown(String name, int level, long maxHealth, int seconds) {
        BssEnemyMobDefinition definition = definition(name, level, maxHealth);
        definition.setRespawnCooldown(seconds);
        return EnemyMob.from(definition);
    }

    // ---------------------------------------------------------------- the health curve

    /**
     * {@code maxHealth = level > 1 ? (int) (basicMaxHealth * (level * 0.6)) : basicMaxHealth}, and
     * {@code health = maxHealth} afterwards.
     *
     * <p><b>Every one of the nine shipped definitions, by number.</b> Five of the products are exact
     * and three of the mobs take the {@code level <= 1} branch, so {@code cavebear} is the only
     * shipped mob whose health is not the number the decimal arithmetic suggests — and it is
     * <em>one</em> health point: {@code 12 * 0.6} is {@code 7.199999999999999}, so
     * {@code (int)(1800 * that)} is {@code 12959}, not {@code 12960}. That is observable exactly once
     * because {@code 4 * 0.6}, {@code 5 * 0.6}, {@code 7 * 0.6} and {@code 10 * 0.6} are all exactly
     * representable and {@code 6 * 0.6} is not — the one that saturates.
     *
     * <p>The two levels worth separating from the shipped set: level 1 skips the multiplication
     * entirely, so a level-1 {@code ladybug} is its own 35 rather than 35 {@code * 0.6} = 21 — and
     * three of the nine are level 1, so that branch carries real content. And level 0 <em>and
     * below</em> take the same branch, which is the monolith's {@code level > 1} rather than
     * {@code level >= 1} and is why a negative level cannot be used to weaken a boss.
     */
    @Test
    void healthIsTheTruncatedLevelScaledValue() {
        // Level 1: the branch, three times, because three of the nine are level 1.
        assertEquals(35, EnemyMob.from(definition("ladybug%1", 1, 35)).getMaxHealth());
        assertEquals(35, EnemyMob.from(definition("rhino_beetle%1", 1, 35)).getMaxHealth());
        assertEquals(35, EnemyMob.from(definition("ladybug%1", 0, 35)).getMaxHealth(),
                "level <= 1 skips the multiplication rather than scaling by a number below 1");
        assertEquals(35, EnemyMob.from(definition("ladybug%1", -3, 35)).getMaxHealth());

        // The five exact products among the shipped definitions.
        assertEquals(144, EnemyMob.from(definition("spider%1", 4, 60)).getMaxHealth());
        assertEquals(396, EnemyMob.from(definition("mantis%1", 4, 165)).getMaxHealth());
        assertEquals(660, EnemyMob.from(definition("scorpion%1", 5, 220)).getMaxHealth());
        assertEquals(630, EnemyMob.from(definition("werewolf%1", 7, 150)).getMaxHealth());
        assertEquals(3600, EnemyMob.from(definition("kingbeetle", 10, 600)).getMaxHealth());

        // The one inexact product, and the reason this test states numbers instead of a formula.
        assertEquals(12959, EnemyMob.from(definition("cavebear", 12, 1800)).getMaxHealth(),
                "12 * 0.6 is 7.199999999999999, so this is 12959 and NOT 12960. If it becomes 12960 "
                        + "the arithmetic is no longer the monolith's");
        assertNotEquals(1800 * 12 * 0.6, EnemyMob.from(definition("cavebear", 12, 1800)).getMaxHealth(),
                "and the decimal-arithmetic answer is explicitly not the one");
    }

    /**
     * The {@code health} a freshly built mob carries is its {@code maxHealth}, because the monolith's
     * builder assigned one from the other. A mob that spawned at half health would need a save or a
     * restore path this slice does not have.
     */
    @Test
    void aNewMobIsAtFullHealth() {
        EnemyMob cavebear = EnemyMob.from(definition("cavebear", 12, 1800));
        assertEquals(12959, cavebear.getMaxHealth(), "(int)(1800 * (12 * 0.6))");
        assertEquals(cavebear.getMaxHealth(), cavebear.getHealth());
    }

    /**
     * The one shipped definition whose scaling is past {@link Integer#MAX_VALUE}, and the two facts
     * about it a reader is most likely to get wrong.
     *
     * <p>{@code stumpsnail} declares {@code maxHealth: 2000000000} at level 6, so the product
     * {@code 2000000000 * (6 * 0.6)} is about {@code 7.2e9}. The narrowing conversion from
     * {@code double} to {@code int} in Java <b>saturates</b>: this is not an {@code int} overflow and
     * does not wrap, so the answer is exactly {@link Integer#MAX_VALUE} and the mob's health bar
     * reads at maximum rather than below zero.
     *
     * <p>That is a claim about a language rule rather than about this port — an earlier draft of this
     * test asserted a negative wrap and failed, which is how the rule got written down. It is also
     * what the monolith got, same cast in the same language, so there is no divergence to reconcile;
     * the assertion exists so that the next reader does not re-derive the wrong answer.
     *
     * <p>The second fact is that {@code 2e9} <em>is</em> inside {@code int}, so
     * {@link EnemyMob#getBasicMaxHealth()} keeps the definition's own number and only the scaled
     * product saturates.
     */
    @Test
    void stumpsnailsScaledHealthSaturatesRatherThanWrapping() {
        EnemyMob snail = EnemyMob.from(definition("stumpsnail", 6, 2_000_000_000L));

        assertEquals(Integer.MAX_VALUE, snail.getMaxHealth(),
                "double->int narrowing saturates in Java; it is not an int overflow and does not "
                        + "wrap. 2000000000 * (6 * 0.6) is about 7.2e9");
        assertEquals(Integer.MAX_VALUE, snail.getHealth(), "and a new mob starts at full health");
        assertEquals(2_000_000_000, snail.getBasicMaxHealth(),
                "2e9 is inside int, so the definition's own number survives unnested");
    }

    /**
     * {@code setLevel} recomputes from {@code basicMaxHealth}, so calling it twice does not compound
     * — which is the difference from the monolith's {@code EnemyMobBuilder.level(int)}, whose branch
     * scaled the already-scaled {@code maxHealth} field.
     */
    @Test
    void setLevelRecomputesFromTheBaseAndDoesNotCompound() {
        EnemyMob mob = EnemyMob.from(definition("spider%1", 4, 60));
        assertEquals(144, mob.getMaxHealth());

        mob.setLevel(4);
        assertEquals(144, mob.getMaxHealth(), "the same level twice is the same number");

        mob.setLevel(2);
        assertEquals(72, mob.getMaxHealth(), "(int)(60 * 2 * 0.6)");
        mob.setLevel(10);
        assertEquals(360, mob.getMaxHealth(), "(int)(60 * 10 * 0.6), and not 72 * 0.6 * 5");
        assertEquals(mob.getMaxHealth(), mob.getHealth(),
                "and it refills the mob, because the monolith's setter did");
    }

    // ---------------------------------------------------------------- the cooldown

    /**
     * The definition holds seconds and the mob holds milliseconds, because the monolith's builder
     * multiplied by 1000 and every comparison it fed is against {@code System.currentTimeMillis()}.
     *
     * <p>Pinned on the three shipped cooldowns that would be catastrophic to get wrong:
     * {@code snail}'s 57600 s is sixteen hours, and 57600 <em>milliseconds</em> would be under a
     * minute.
     */
    @Test
    void theRespawnCooldownIsMilliseconds() {
        assertEquals(600_000L, mobWithCooldown("spider%1", 4, 60, 600).getRespawnCooldown());
        assertEquals(43_200_000L, mobWithCooldown("cavebear", 12, 1800, 43_200).getRespawnCooldown());
        assertEquals(57_600_000L,
                mobWithCooldown("stumpsnail", 6, 2_000_000_000L, 57_600).getRespawnCooldown());
    }

    // ---------------------------------------------------------------- restore and the level gate

    /**
     * {@code restore()} clears the clock, marks the mob not-alive and refills it — unless the mob is
     * a {@code saveHealth} one, which is {@code stumpsnail} and only {@code stumpsnail}.
     *
     * <p>The wounded case is the one that matters: a two-billion-health boss that refilled on respawn
     * would be a fight that could never be finished.
     */
    @Test
    void restoreRefillsUnlessTheMobSavesItsHealth() {
        EnemyMob spider = EnemyMob.from(definition("spider%1", 4, 60));
        spider.setHealth(7);
        spider.setAlive(true);
        spider.setDeathTime(1_700_000_000_000L);

        spider.restore();
        assertEquals(144, spider.getHealth());
        assertFalse(spider.isAlive());
        assertEquals(0L, spider.getDeathTime());

        BssEnemyMobDefinition snailDefinition = definition("stumpsnail", 6, 35);
        snailDefinition.setSaveHealth(true);
        EnemyMob snail = EnemyMob.from(snailDefinition);
        snail.setHealth(11);
        snail.setAlive(true);
        snail.setDeathTime(1_700_000_000_000L);

        snail.restore();
        assertEquals(11, snail.getHealth(), "saveHealth keeps the damage across a respawn");
        assertFalse(snail.isAlive(), "but the mob still leaves the world and clears its clock");
        assertEquals(0L, snail.getDeathTime());
    }

    /**
     * The monolith's {@code if (bee.getLevel() < target.getLevel()) { send 0 damage; return; }}, as a
     * property of the mob rather than of the handler.
     *
     * <p>Both directions, and the boundary: a bee exactly the mob's level lands a hit.
     */
    @Test
    void aBeeBelowTheMobsLevelCannotTouchIt() {
        EnemyMob cavebear = EnemyMob.from(definition("cavebear", 12, 1800));

        assertFalse(cavebear.canBeBeatenBy(11));
        assertTrue(cavebear.canBeBeatenBy(12), "equal levels is allowed");
        assertTrue(cavebear.canBeBeatenBy(13));
    }

    // ---------------------------------------------------------------- identity and names

    /**
     * The stored name keeps its {@code %1} and the display name drops two characters.
     *
     * <p>Both halves matter and for different reasons. {@link EnemyMob#getOriginalName()} is what
     * {@link EnemyMobService} looks a map spawn point up by, and the map point is literally named
     * {@code spider%1}; the display form is what a name tag renders.
     */
    @Test
    void theStoredNameKeepsItsFormatSuffixAndTheDisplayNameDropsIt() {
        EnemyMob spider = EnemyMob.from(definition("spider%1", 4, 60));
        assertEquals("spider%1", spider.getOriginalName());
        assertEquals("spider", spider.getName());

        EnemyMob cavebear = EnemyMob.from(definition("cavebear", 12, 1800));
        assertEquals("cavebear", cavebear.getOriginalName());
        assertEquals("cavebear", cavebear.getName());
    }

    /**
     * The monolith's strip is {@code length() - 2} on the strength of the name containing a
     * {@code %} <em>anywhere</em>, so a one-character name that contains a percent sign throws.
     *
     * <p>Stated as a test rather than left as a comment because it is the one place where faithfully
     * porting a literal produces a crash no shipped definition reaches — and the day a definition
     * named {@code spider%} arrives, this is the assertion that says the port has to decide rather
     * than inherit.
     */
    @Test
    void theStripRemovesTwoCharactersAndWouldThrowOnAOneCharacterName() {
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> EnemyMob.from(definition("%", 1, 1)).getName(),
                "length() - 2 is -1 and String.substring rejects it, so a one-character name "
                        + "containing a percent sign throws where the monolith threw");
        // Two characters: exactly consumed.
        assertEquals("", EnemyMob.from(definition("%1", 1, 10)).getName());
    }

    /**
     * Two mobs from one definition are two mobs, which is what
     * {@code @Builder.Default UUID.randomUUID()} meant.
     */
    @Test
    void eachMobGetsItsOwnIdentity() {
        BssEnemyMobDefinition definition = definition("spider%1", 4, 60);
        EnemyMob first = EnemyMob.from(definition);
        EnemyMob second = EnemyMob.from(definition);

        assertNotEquals(first.getUuid(), second.getUuid());
        assertEquals(first.getName(), second.getName());
        assertEquals(first.getMaxHealth(), second.getMaxHealth());
    }

    /**
     * The three defaults that are not written on the definition, asserted where they are visible.
     *
     * <p>{@code type} is {@link MobType#ENEMY} and not {@link MobType#UNKNOWN} because the monolith's
     * {@code EnemyMobBuilder} constructor wrote it; {@code entityTypeId} is
     * {@link AbstractMob#ARMOR_STAND_ENTITY_TYPE_ID} because six of the nine declare none; and
     * {@code scale} is {@code 1}. A default applied to the wrong class would file every untyped
     * enemy as {@code UNKNOWN}, which is what a non-enemy mob is.
     */
    @Test
    void theThreeInheritedDefaultsAreTheMonoliths() {
        assertEquals(MobType.ENEMY, new BssEnemyMobDefinition().getType());
        assertEquals(MobType.UNKNOWN, AbstractMob.DEFAULT_TYPE,
                "AbstractMob's own default is UNKNOWN; the ENEMY one is EnemyMob's");
        assertEquals(30, AbstractMob.ARMOR_STAND_ENTITY_TYPE_ID);
        assertEquals(30, new BssEnemyMobDefinition().getEntityTypeId());
        assertEquals(1.0, new BssEnemyMobDefinition().getScale());
    }

    /**
     * {@link EnemyMob#from} refuses a definition with a missing required number, and says which.
     *
     * <p>{@link NullPointerException} rather than a named exception because
     * {@code Objects.requireNonNull} is what the platform uses everywhere and the message is the
     * part that matters: without it a missing key would arrive as a level of 1 and a damage of 0,
     * which is a mob that cannot be hurt and silently cannot be fought.
     */
    @Test
    void aDefinitionMissingARequiredNumberIsRejectedByName() {
        BssEnemyMobDefinition noLevel = new BssEnemyMobDefinition();
        noLevel.setName("broken");
        noLevel.setMaxHealth(10L);
        noLevel.setDamage(1);
        noLevel.setRespawnCooldown(1);
        assertTrue(assertThrows(NullPointerException.class, () -> EnemyMob.from(noLevel))
                .getMessage().contains("broken"), "the message names the mob");
    }

    /**
     * The level scale constant, on its own.
     *
     * <p>A one-line assertion, and it is here because {@link #healthIsTheTruncatedLevelScaledValue()}
     * no longer reads the constant for any of its expectations — but a future test that reintroduces
     * a formula would, and this one would not move with it.
     */
    @Test
    void theLevelScaleIsSixTenths() {
        assertEquals(0.6, EnemyMob.LEVEL_SCALE, 0.0);
    }

}
