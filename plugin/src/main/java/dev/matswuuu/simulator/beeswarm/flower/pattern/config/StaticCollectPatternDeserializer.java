package dev.matswuuu.simulator.beeswarm.flower.pattern.config;

import dev.matswuuu.simulator.beeswarm.flower.pattern.StaticCollectPattern;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Reads a static collect pattern drawn as a rectangle of {@code +} (collected) and {@code -} (skipped)
 * cells, as a tool's {@code digPattern} or a bomb ability's {@code collectPattern}.
 * <pre>
 * digPattern:
 *   type: static
 *   pattern:
 *     - '-+-'
 *     - '+++'
 *     - '-+-'
 * </pre>
 * {@code pattern} may also be a single multi-line string. Columns map to X and rows to Z, and the
 * origin is the center of the rectangle, so an even side yields half-block offsets.
 */
public class StaticCollectPatternDeserializer extends ValueDeserializer<StaticCollectPattern> {

    public static final String PATTERN_PROPERTY = "pattern";
    public static final char INCLUDED = '+';
    public static final char EXCLUDED = '-';

    @Override
    public StaticCollectPattern deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
        JsonNode node = ctxt.readTree(p);
        JsonNode patternNode = node == null ? null : node.get(PATTERN_PROPERTY);

        if (patternNode == null || patternNode.isNull()) {
            return ctxt.reportInputMismatch(StaticCollectPattern.class,
                    "Missing '%s' property", PATTERN_PROPERTY);
        }

        List<String> rows = readRows(ctxt, patternNode);
        return new StaticCollectPattern(parse(ctxt, rows));
    }

    private static List<String> readRows(DeserializationContext ctxt, JsonNode patternNode) {
        List<String> rows = new ArrayList<>();

        if (patternNode.isString()) {
            for (String row : patternNode.asString().split("\\R")) {
                String trimmed = row.trim();
                if (!trimmed.isEmpty()) {
                    rows.add(trimmed);
                }
            }
        } else if (patternNode.isArray()) {
            for (JsonNode rowNode : patternNode) {
                if (!rowNode.isString()) {
                    return ctxt.reportInputMismatch(StaticCollectPattern.class,
                            "Pattern rows must be strings, got %s", rowNode.getNodeType());
                }
                rows.add(rowNode.asString().trim());
            }
        } else {
            return ctxt.reportInputMismatch(StaticCollectPattern.class,
                    "Pattern must be a string or an array of strings, got %s", patternNode.getNodeType());
        }

        if (rows.isEmpty()) {
            return ctxt.reportInputMismatch(StaticCollectPattern.class, "Pattern must not be empty");
        }
        return rows;
    }

    private static Set<double[]> parse(DeserializationContext ctxt, List<String> rows) {
        int width = rows.getFirst().length();
        int height = rows.size();
        double centerX = (width - 1) / 2.0;
        double centerZ = (height - 1) / 2.0;

        Set<double[]> offsets = new LinkedHashSet<>();
        for (int z = 0; z < height; z++) {
            String row = rows.get(z);
            if (row.length() != width) {
                return ctxt.reportInputMismatch(StaticCollectPattern.class,
                        "Pattern must be a rectangle: row %d has %d cells, expected %d", z, row.length(), width);
            }

            for (int x = 0; x < width; x++) {
                char cell = row.charAt(x);
                if (cell == INCLUDED) {
                    offsets.add(new double[]{x - centerX, z - centerZ});
                } else if (cell != EXCLUDED) {
                    return ctxt.reportInputMismatch(StaticCollectPattern.class,
                            "Unexpected '%s' at row %d, column %d: only '%s' and '%s' are allowed",
                            cell, z, x, INCLUDED, EXCLUDED);
                }
            }
        }

        if (offsets.isEmpty()) {
            return ctxt.reportInputMismatch(StaticCollectPattern.class,
                    "Pattern must contain at least one '%s'", INCLUDED);
        }
        return offsets;
    }

}
