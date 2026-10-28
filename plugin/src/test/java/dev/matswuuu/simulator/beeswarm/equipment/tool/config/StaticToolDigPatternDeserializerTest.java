package dev.matswuuu.simulator.beeswarm.equipment.tool.config;

import dev.matswuuu.simulator.beeswarm.equipment.tool.StaticToolDigPattern;
import dev.matswuuu.simulator.beeswarm.equipment.tool.ToolDigPattern;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StaticToolDigPatternDeserializerTest {

    private final JsonMapper mapper = JsonMapper.builder()
            .addModule(new SimpleModule().addDeserializer(StaticToolDigPattern.class, new StaticToolDigPatternDeserializer()))
            .addMixIn(ToolDigPattern.class, ToolDigPatternMixin.class)
            .build();

    @Test
    void readsCenteredOffsetsFromRows() {
        ToolDigPattern pattern = mapper.readValue(
                "{\"type\":\"static\",\"pattern\":[\"-+-\",\"+++\",\"-+-\"]}", ToolDigPattern.class);

        assertInstanceOf(StaticToolDigPattern.class, pattern);
        List<double[]> offsets = List.copyOf(pattern.getBlockOffsets());
        assertEquals(5, offsets.size());
        assertArrayEquals(new double[]{0, -1}, offsets.get(0));
        assertArrayEquals(new double[]{-1, 0}, offsets.get(1));
        assertArrayEquals(new double[]{0, 0}, offsets.get(2));
        assertArrayEquals(new double[]{1, 0}, offsets.get(3));
        assertArrayEquals(new double[]{0, 1}, offsets.get(4));
    }

    @Test
    void readsMultilineStringWithHalfBlockCenter() {
        ToolDigPattern pattern = mapper.readValue(
                "{\"pattern\":\"++\\n-+\",\"type\":\"static\"}", ToolDigPattern.class);

        List<double[]> offsets = List.copyOf(pattern.getBlockOffsets());
        assertEquals(3, offsets.size());
        assertArrayEquals(new double[]{-0.5, -0.5}, offsets.get(0));
        assertArrayEquals(new double[]{0.5, -0.5}, offsets.get(1));
        assertArrayEquals(new double[]{0.5, 0.5}, offsets.get(2));
    }

    @Test
    void rejectsNonRectangle() {
        assertThrows(DatabindException.class, () -> mapper.readValue(
                "{\"type\":\"static\",\"pattern\":[\"++\",\"+\"]}", ToolDigPattern.class));
    }

    @Test
    void rejectsUnknownSymbol() {
        assertThrows(DatabindException.class, () -> mapper.readValue(
                "{\"type\":\"static\",\"pattern\":[\"+x\"]}", ToolDigPattern.class));
    }

    @Test
    void rejectsPatternWithoutIncludedCells() {
        assertThrows(DatabindException.class, () -> mapper.readValue(
                "{\"type\":\"static\",\"pattern\":[\"--\"]}", ToolDigPattern.class));
    }

}
