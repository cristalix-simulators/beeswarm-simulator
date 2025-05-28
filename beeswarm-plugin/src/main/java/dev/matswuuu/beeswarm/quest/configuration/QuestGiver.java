package dev.matswuuu.beeswarm.quest.configuration;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = DefaultQuestGiver.class, name = "default"),
        @JsonSubTypes.Type(value = SequencedQuestGiver.class, name = "sequenced"),
        @JsonSubTypes.Type(value = RandomQuestGiver.class, name = "random")
})
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public abstract class QuestGiver {

    String questKey;

}
