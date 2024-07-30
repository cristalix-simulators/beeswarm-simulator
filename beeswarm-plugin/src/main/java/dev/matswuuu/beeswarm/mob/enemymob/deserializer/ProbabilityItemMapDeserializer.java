package dev.matswuuu.beeswarm.mob.enemymob.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import dev.matswuuu.beeswarm.mob.enemymob.reward.ItemReward;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import lombok.val;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class ProbabilityItemMapDeserializer extends JsonDeserializer<ProbabilityMap<ItemReward>> {

    @Override
    public ProbabilityMap<ItemReward> deserialize(JsonParser jsonParser,
                                                  DeserializationContext context) throws IOException {
        val items = jsonParser.getCodec()
                .readValue(jsonParser, new TypeReference<List<ItemReward>>(){});
        return new ProbabilityMap<>(items);
    }

}