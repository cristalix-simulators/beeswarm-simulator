package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The plugin serializes with Jackson 3 and the client parses with Gson, so the payload must be
 * plain enough for both: no polymorphic type ids, no constructor tricks, just bean properties.
 */
class BeeSwarmPayloadTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void swarmSurvivesJson() {
        BeeSwarmPayload sent = new BeeSwarmPayload(123_456, List.of(
                new SwarmBeeData(-1_966_252_721, Long.MIN_VALUE, model("bedrock/beeswarm/bee.model", "texture", "fly", 0.8F)),
                new SwarmBeeData(42, 7L, model("bedrock/beeswarm/bee.model", null, null, 1)),
                new SwarmBeeData(Integer.MAX_VALUE, -1L, null)
        ));

        String json = mapper.writeValueAsString(sent);
        BeeSwarmPayload received = mapper.readValue(json, BeeSwarmPayload.class);

        assertEquals(sent, received);
    }

    @Test
    void clockSurvivesJson() {
        BeeClockPayload sent = new BeeClockPayload(2_097_152);

        String json = mapper.writeValueAsString(sent);
        BeeClockPayload received = mapper.readValue(json, BeeClockPayload.class);

        assertEquals(sent, received);
    }

    private static ModelDisplay model(String path, String texturePath, String animation, float scale) {
        ModelDisplay model = new ModelDisplay();
        model.setPath(path);
        model.setTexturePath(texturePath);
        model.setAnimation(animation);
        model.setScale(scale);
        return model;
    }

}
