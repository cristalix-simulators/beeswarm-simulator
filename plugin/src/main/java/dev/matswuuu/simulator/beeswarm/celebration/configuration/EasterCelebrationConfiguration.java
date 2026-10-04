package dev.matswuuu.simulator.beeswarm.celebration.configuration;

import dev.matswuuu.simulator.beeswarm.celebration.Celebration;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * The easter celebration's declaration, on {@code simulator.beeswarm.celebration.easter}. The
 * monolith's {@code dev.matswuuu.beeswarm.celebration.easter.configuration.EasterCelebrationProperties},
 * whole — the same three keys, the same three values, and the same {@link Celebration} supertype.
 *
 * <h2>One re-keying, and it is the prefix only</h2>
 *
 * <p>{@code beeswarm.celebration.easter} → {@code simulator.beeswarm.celebration.easter}, which is
 * the prefix {@code tools/migrate-configs} had <b>already reserved</b> for this file: the tool
 * derives a target from a document's key path, and the monolith's {@code celebration/easter.yml}
 * declared exactly that path. So the file keeps its shape — {@code name}, {@code startDate},
 * {@code endDate}, camelCase in the monolith and camelCase here — and the {@code @Setter}-driven
 * bean becomes a Lombok {@code @Data} one like every other family in this project.
 *
 * <p>The monolith's {@code @DateTimeFormat(iso = ISO.DATE)} annotations are <b>gone</b> and nothing
 * replaces them: this platform binds {@link LocalDate} through Jackson, which reads ISO-8601 dates
 * and nothing else, which is what {@code @DateTimeFormat.ISO.DATE} told Spring to read too. The
 * values are the monolith's, unquoted-safe by being quoted as the monolith quoted them.
 *
 * <h2>What is validated here and was not there</h2>
 *
 * <p>{@code @NotBlank} on {@link #name} and {@code @NotNull} on both dates, so a missing key is a
 * startup failure naming the prefix rather than an NPE inside a once-a-minute sweep. That is the
 * whole of it, and specifically:
 *
 * <p><b>No {@code startDate <= endDate} cross-field check.</b> One would need an {@code @AssertTrue}
 * method, and no validator beyond the Bean Validation annotations already on every config bean in
 * this project is tested anywhere here — the phenomenon declarations' javadoc declined to introduce a
 * {@code @DurationMin} for exactly this reason. A reversed range is also <em>harmless</em> rather
 * than crashing: {@link CelebrationService}'s test is
 * {@code startDate.isBefore(today) && endDate.isAfter(today)}, and a range with its ends swapped can
 * never satisfy both, so the celebration simply never activates. Inert beats rejected here, and
 * saying so is better than a constraint nobody has run against a real file.
 *
 * @see CelebrationService
 */
@Data
public class EasterCelebrationConfiguration implements Celebration {

    /**
     * The celebration's id, and the key {@link dev.matswuuu.simulator.beeswarm.celebration.CelebrationService}
     * holds it under. {@code "easter"} in the shipped file.
     *
     * <p><b>It is also the key the per-player progress is filed under</b> — the monolith's
     * {@code getCelebrationDataMap().computeIfAbsent("easter", ...)} — so renaming it here silently
     * orphans every player's saved bunny set. Nothing validates the two against each other, because
     * the monolith had the same string literal twice and never checked them either;
     * {@link dev.matswuuu.simulator.beeswarm.celebration.easter.CelebrationEasterManager} names it.
     */
    @NotBlank
    private String name = "easter";

    /**
     * The first day the celebration may start, and <b>not the day it does</b>. {@code 2025-04-19} in
     * the shipped file.
     *
     * <p>The sweep tests {@code getStartDate().isBefore(today)}, so the bunnies appear on
     * {@code 2025-04-20} at the earliest. Preserved from the monolith's identical {@code isBefore}.
     */
    @NotNull
    private LocalDate startDate = LocalDate.of(2025, 4, 19);

    /**
     * The last day the celebration runs, <b>inclusive</b>. {@code 2025-05-04} in the shipped file.
     *
     * <p>A started celebration is ended on the first sweep where this date
     * {@link #isBefore(LocalDate) is before} today, so it runs through the whole of this day. The
     * two {@code isBefore} calls are what make start exclusive and end inclusive, and the asymmetry
     * is the monolith's.
     */
    @NotNull
    private LocalDate endDate = LocalDate.of(2025, 5, 4);
}
