package dev.matswuuu.beeswarm.quest.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public abstract class QuestGiver {

    String questKey;

}
