package dev.matswuuu.beeswarm.mob.enemy.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import dev.matswuuu.beeswarm.mob.enemy.reward.AmuletReward;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jackson.JsonComponent;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@JsonComponent
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ProbabilityAmuletMapDeserializer extends JsonDeserializer<ProbabilityMap<AmuletReward>> {

    @Override
    public ProbabilityMap<AmuletReward> deserialize(JsonParser jsonParser,
                                                  DeserializationContext context) throws IOException {
        val items = jsonParser.getCodec().readValue(jsonParser, new TypeReference<List<AmuletReward>>(){});
        return new ProbabilityMap<>(items);
    }

}